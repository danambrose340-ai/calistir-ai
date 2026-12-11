//! JNI shim. Java side: `ai.calistir.core.crypto.jni.RustCrypto`.
//! Every entry point converts, calls the core, and zeroes the JVM copy.

use calistir_crypto_core as core_crypto;
use jni::objects::{JByteArray, JClass};
use jni::sys::{jbyteArray, jint};
use jni::JNIEnv;

const VERSION: jint = 1;

fn to_vec(env: &mut JNIEnv<'_>, array: &JByteArray) -> Result<Vec<u8>, String> {
    env.convert_byte_array(array).map_err(|e| e.to_string())
}

fn back(env: &mut JNIEnv<'_>, bytes: Vec<u8>) -> Result<jbyteArray, String> {
    let array = env
        .byte_array_from_slice(&bytes)
        .map_err(|e| e.to_string())?;
    Ok(array.into_raw())
}

#[no_mangle]
pub extern "system" fn Java_ai_calistir_core_crypto_jni_RustCrypto_version(
    _env: JNIEnv<'_>,
    _class: JClass<'_>,
) -> jint {
    VERSION
}

#[no_mangle]
pub extern "system" fn Java_ai_calistir_core_crypto_jni_RustCrypto_deriveKey(
    mut env: JNIEnv<'_>,
    _class: JClass<'_>,
    passphrase: JByteArray,
    salt: JByteArray,
    memory_kib: jint,
    iterations: jint,
    parallelism: jint,
) -> jbyteArray {
    let result = (|| -> Result<Vec<u8>, String> {
        let mut pass = to_vec(&mut env, &passphrase)?;
        let salt = to_vec(&mut env, &salt)?;
        let out = core_crypto::derive_key_with(
            &pass,
            &salt,
            memory_kib.max(8) as u32,
            iterations.max(1) as u32,
            parallelism.max(1) as u32,
        )
        .map_err(|e| format!("{e:?}"))?;
        core_crypto::wipe(&mut pass);
        Ok(out.to_vec())
    })();
    result.map(|b| back(&mut env, b).unwrap_or(std::ptr::null_mut())).unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_ai_calistir_core_crypto_jni_RustCrypto_seal(
    mut env: JNIEnv<'_>,
    _class: JClass<'_>,
    key: JByteArray,
    aad: JByteArray,
    plaintext: JByteArray,
) -> jbyteArray {
    let result = (|| -> Result<Vec<u8>, String> {
        let key = to_vec(&mut env, &key)?;
        let aad = to_vec(&mut env, &aad)?;
        let msg = to_vec(&mut env, &plaintext)?;
        core_crypto::seal(&key, &aad, &msg).map_err(|e| format!("{e:?}"))
    })();
    result.map(|b| back(&mut env, b).unwrap_or(std::ptr::null_mut())).unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_ai_calistir_core_crypto_jni_RustCrypto_open(
    mut env: JNIEnv<'_>,
    _class: JClass<'_>,
    key: JByteArray,
    aad: JByteArray,
    envelope: JByteArray,
) -> jbyteArray {
    let result = (|| -> Result<Vec<u8>, String> {
        let key = to_vec(&mut env, &key)?;
        let aad = to_vec(&mut env, &aad)?;
        let env_bytes = to_vec(&mut env, &envelope)?;
        core_crypto::open(&key, &aad, &env_bytes).map_err(|e| format!("{e:?}"))
    })();
    result.map(|b| back(&mut env, b).unwrap_or(std::ptr::null_mut())).unwrap_or(std::ptr::null_mut())
}
