package ai.calistir.feature.settings.hardening

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream

/** Re-encodes without metadata; the only tagged surface is the JPEG itself. */
object ExifStripper {
    fun strip(bitmap: Bitmap, quality: Int = 90): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
    }

    fun strippedOf(bitmap: Bitmap): Boolean {
        val bytes = strip(bitmap)
        // JPEG APP1 marker "Exif" lives in the first bytes when present.
        val head = bytes.take(20).toByteArray().toString(Charsets.ISO_8859_1)
        return !head.contains("Exif")
    }
}
