//! CALISTIR crypto core. No allocator tricks, no global state: every function
//! takes and returns owned bytes so the JNI layer stays a thin shim.

use argon2::{Algorithm, Argon2, Params, Version};
use chacha20poly1305::aead::{Aead, KeyInit, Payload};
use chacha20poly1305::{XChaCha20Poly1305, XNonce};
use zeroize::Zeroize;

pub const KDF_MEMORY_KIB: u32 = 256 * 1024;
pub const KDF_ITERATIONS: u32 = 4;
pub const KDF_PARALLELISM: u32 = 4;
pub const KEY_LEN: usize = 32;
pub const NONCE_LEN: usize = 24;
pub const TAG_LEN: usize = 16;

#[derive(Debug, PartialEq, Eq)]
pub enum CryptoError {
    BadParams,
    BadKey,
    BadNonce,
    Encrypt,
    Decrypt,
}

/// Argon2id with the production envelope: m=256 MiB, t=4, p=4, 32-byte out.
pub fn derive_key(passphrase: &[u8], salt: &[u8]) -> Result<[u8; KEY_LEN], CryptoError> {
    derive_key_with(passphrase, salt, KDF_MEMORY_KIB, KDF_ITERATIONS, KDF_PARALLELISM)
}

pub fn derive_key_with(
    passphrase: &[u8],
    salt: &[u8],
    memory_kib: u32,
    iterations: u32,
    parallelism: u32,
) -> Result<[u8; KEY_LEN], CryptoError> {
    if salt.len() < 8 {
        return Err(CryptoError::BadParams);
    }
    let params = Params::new(memory_kib, iterations, parallelism, Some(KEY_LEN))
        .map_err(|_| CryptoError::BadParams)?;
    let argon = Argon2::new(Algorithm::Argon2id, Version::V0x13, params);
    let mut out = [0u8; KEY_LEN];
    argon
        .hash_password_into(passphrase, salt, &mut out)
        .map_err(|_| CryptoError::BadParams)?;
    Ok(out)
}

/// XChaCha20-Poly1305 seal: nonce is prepended to the ciphertext.
/// `aad` binds the record header (id, length, version).
pub fn seal(key: &[u8], aad: &[u8], plaintext: &[u8]) -> Result<Vec<u8>, CryptoError> {
    if key.len() != KEY_LEN {
        return Err(CryptoError::BadKey);
    }
    let cipher = XChaCha20Poly1305::new_from_slice(key).map_err(|_| CryptoError::BadKey)?;
    let mut nonce = [0u8; NONCE_LEN];
    getrandom::fill(&mut nonce).map_err(|_| CryptoError::BadParams)?;
    seal_with_nonce(&cipher, &nonce, aad, plaintext)
}

fn seal_with_nonce(
    cipher: &XChaCha20Poly1305,
    nonce: &[u8; NONCE_LEN],
    aad: &[u8],
    plaintext: &[u8],
) -> Result<Vec<u8>, CryptoError> {
    let mut out = cipher
        .encrypt(XNonce::from_slice(nonce), Payload { msg: plaintext, aad })
        .map_err(|_| CryptoError::Encrypt)?;
    let mut envelope = Vec::with_capacity(NONCE_LEN + out.len());
    envelope.extend_from_slice(nonce);
    envelope.append(&mut out);
    Ok(envelope)
}

/// Open a sealed envelope. The envelope must be nonce||ciphertext||tag.
pub fn open(key: &[u8], aad: &[u8], envelope: &[u8]) -> Result<Vec<u8>, CryptoError> {
    if key.len() != KEY_LEN {
        return Err(CryptoError::BadKey);
    }
    if envelope.len() <= NONCE_LEN + TAG_LEN {
        return Err(CryptoError::BadNonce);
    }
    let (nonce, body) = envelope.split_at(NONCE_LEN);
    let cipher = XChaCha20Poly1305::new_from_slice(key).map_err(|_| CryptoError::BadKey)?;
    cipher
        .decrypt(XNonce::from_slice(nonce), Payload { msg: body, aad })
        .map_err(|_| CryptoError::Decrypt)
}

/// Wipe a heap buffer in place.
pub fn wipe(buf: &mut Vec<u8>) {
    buf.as_mut_slice().zeroize();
    buf.clear();
}

#[cfg(test)]
mod tests {
    use super::*;

    fn fast_key(pass: &[u8], salt: &[u8]) -> [u8; KEY_LEN] {
        derive_key_with(pass, salt, 8 * 1024, 1, 1).expect("kdf")
    }

    #[test]
    fn kdf_is_deterministic_and_salt_sensitive() {
        let a = fast_key(b"pin-1234", b"0123456789abcdef");
        let b = fast_key(b"pin-1234", b"0123456789abcdef");
        let c = fast_key(b"pin-1234", b"fedcba9876543210");
        assert_eq!(a, b);
        assert_ne!(a, c);
    }

    #[test]
    fn seal_roundtrips_and_hides_plaintext() {
        let key = fast_key(b"pin", b"saltsaltsalt");
        let message = b"2 blues and a g of clear";
        let sealed = seal(&key, b"rec-1|v1", message).expect("seal");
        assert_ne!(&sealed[NONCE_LEN..NONCE_LEN + message.len()], message.as_slice());
        assert_eq!(sealed.len(), NONCE_LEN + TAG_LEN + message.len());
        assert_eq!(open(&key, b"rec-1|v1", &sealed).expect("open"), message);
    }

    #[test]
    fn aad_and_tag_are_authenticated() {
        let key = fast_key(b"pin", b"saltsaltsalt");
        let sealed = seal(&key, b"rec-1|v1", b"payload").expect("seal");
        assert_eq!(open(&key, b"rec-2|v1", &sealed), Err(CryptoError::Decrypt));
        let mut tampered = sealed.clone();
        let last = tampered.len() - 1;
        tampered[last] ^= 0x01;
        assert_eq!(open(&key, b"rec-1|v1", &tampered), Err(CryptoError::Decrypt));
    }

    #[test]
    fn nonces_never_repeat() {
        let key = fast_key(b"pin", b"saltsaltsalt");
        let one = seal(&key, b"", b"same").expect("seal");
        let two = seal(&key, b"", b"same").expect("seal");
        assert_ne!(one[..NONCE_LEN], two[..NONCE_LEN]);
    }

    #[test]
    fn short_inputs_are_rejected() {
        assert_eq!(open(&[0u8; 8], b"", &[0u8; 40]), Err(CryptoError::BadKey));
        assert_eq!(open(&[0u8; 32], b"", &[0u8; 8]), Err(CryptoError::BadNonce));
        assert_eq!(derive_key(b"x", b"short"), Err(CryptoError::BadParams));
    }
}
