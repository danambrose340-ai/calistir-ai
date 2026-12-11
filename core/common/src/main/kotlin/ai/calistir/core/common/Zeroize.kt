package ai.calistir.core.common

import java.nio.ByteBuffer

/**
 * Overwrites the backing array with zeros. Safe to call repeatedly.
 * Arrays handed to the Rust core are always zeroed here afterwards, never
 * relied on to be cleared by the GC.
 */
fun ByteArray.zeroize() {
    java.util.Arrays.fill(this, 0)
}

/** Zeroes the remaining bytes of a heap buffer and rewinds it. */
fun ByteBuffer.zeroize() {
    val backing = array()
    if (backing != null) {
        java.util.Arrays.fill(backing, arrayOffset() + position(), arrayOffset() + limit(), 0.toByte())
    }
    rewind()
}

/** Copies [size] bytes and zeroes the source if [consume] is set. */
fun ByteArray.takeBytes(size: Int, consume: Boolean = false): ByteArray {
    require(size in 0..this.size) { "size $size outside 0..${this.size}" }
    val copy = copyOfRange(0, size)
    if (consume) zeroize()
    return copy
}
