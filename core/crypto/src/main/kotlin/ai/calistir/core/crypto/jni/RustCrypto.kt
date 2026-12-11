package ai.calistir.core.crypto.jni

/** Raw JNI surface. No validation here; [ai.calistir.core.crypto.CryptoEngine] validates. */
internal object RustCrypto {
    external fun version(): Int
    external fun deriveKey(
        passphrase: ByteArray,
        salt: ByteArray,
        memoryKib: Int,
        iterations: Int,
        parallelism: Int,
    ): ByteArray?

    external fun seal(key: ByteArray, aad: ByteArray, plaintext: ByteArray): ByteArray?
    external fun open(key: ByteArray, aad: ByteArray, envelope: ByteArray): ByteArray?
}

/**
 * Loads the native core. Android takes the packaged JNI lib; JVM/Robolectric
 * tests take the host build passed by Gradle.
 */
internal object NativeCrypto {
    const val VERSION = 1
    private var loaded = false

    @Synchronized
    fun ensureLoaded() {
        if (loaded) return
        try {
            System.loadLibrary("calistir_crypto")
        } catch (missing: UnsatisfiedLinkError) {
            val dir = System.getProperty("calistir.crypto.hostLibDir")
                ?: throw IllegalStateException("native crypto unavailable", missing)
            // Copy to a unique file: a shared .so path cannot be loaded twice
            // in one JVM when Gradle reuses a worker across classloaders.
            val source = java.io.File(dir, System.mapLibraryName("calistir_crypto"))
            val copy = java.io.File.createTempFile("calistir_crypto", ".so")
            copy.deleteOnExit()
            java.nio.file.Files.copy(source.toPath(), copy.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING)
            System.load(copy.absolutePath)
        }
        val version = RustCrypto.version()
        check(version == VERSION) { "native crypto version $version, expected $VERSION" }
        loaded = true
    }
}
