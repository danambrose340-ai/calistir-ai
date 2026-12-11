package ai.calistir.app

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SurfaceManifestTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val manifest: String by lazy {
        listOf("src/main/AndroidManifest.xml", "app/src/main/AndroidManifest.xml")
            .map(::File).first { it.exists() }.readText()
    }

    @Test
    fun `backup is off for cloud and adb`() {
        assertTrue(manifest.contains("android:allowBackup=\"false\""))
        assertTrue(manifest.contains("android:fullBackupContent=\"false\""))
        assertFalse(context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP != 0)
    }

    @Test
    fun `data extraction rules exclude the vault domains`() {
        assertTrue(manifest.contains("android:dataExtractionRules=\"@xml/data_extraction_rules\""))
        val rules = File("src/main/res/xml/data_extraction_rules.xml").readText()
        listOf("database", "sharedpref", "file", "root").forEach { domain ->
            assertTrue(rules.contains("domain=\"$domain\""), "missing $domain exclusion")
        }
    }

    @Test
    fun `native libs are not extracted and autofill is off`() {
        assertTrue(manifest.contains("android:extractNativeLibs=\"false\""))
        assertTrue(manifest.contains("android:importantForAutofill=\"noExcludeDescendants\""))
    }

    @Test
    fun `no widget provider and no assistant index`() {
        assertFalse(manifest.contains("appwidget"))
        assertFalse(manifest.contains("android.app.searchable"))
        assertEquals(1, Regex("android:name=\"\\.MainActivity\"").findAll(manifest).count())
    }
}
