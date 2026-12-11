package ai.calistir.design.components

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The inventory is law: exactly 34 components, each with states + previews. */
class ComponentInventoryTest {

    private val expected = setOf(
        "ActionBar", "Badge", "BodyText", "BracketFrame", "Chip", "ChromeRail", "DangerAction",
        "DialogFrame", "DisplayValue", "EmptyState", "ErrorState", "FieldText", "GhostAction",
        "IconAction", "KeyCell", "KeypadGrid", "KeyValueRow", "ListRow", "LoadingState",
        "MetaText", "MicroLabel", "NumeralText", "OfflineState", "Panel", "PermissionState",
        "PrimaryAction", "SecondaryAction", "SectionRule", "SegmentedControl",
        "SegmentedCountdown", "SeverityTag", "SheetFrame", "SliderRow", "ToggleRow", "OfflineBanner", "MapField", "MeterBar",
        "MapField", "MeterBar",
    )

    private val sources = File("src/main/kotlin/ai/calistir/design/components").listFiles()
        .orEmpty().map { it.name.removeSuffix(".kt") }.toSet()

    @Test
    fun `exactly thirty-seven components exist`() {
        assertEquals(37, expected.size)
        val previewOnly = setOf(
            "BloomPreviews", "BracketsPreviews", "CountdownPreviews", "PreviewFrame",
            "PreviewScaffold", "ScanlinesPreviews", "ShadowPreviews", "Modifiers", "ControlModifiers",
            "ControlFrame", "ControlState", "DpExt", "ScanlineLayer", "TypeSpecimenPreviews", "ComponentGallery", "SoundFx",
        )
        val real = sources - previewOnly
        assertTrue(real.containsAll(expected), "missing: ${expected - real}")
        assertEquals(expected, real, "inventory drift")
    }

    @Test
    fun `every component file has six theme previews`() {
        expected.forEach { name ->
            val source = if (name == "SegmentedCountdown") "CountdownPreviews" else name
            val text = File("src/main/kotlin/ai/calistir/design/components/$source.kt").readText()
            assertEquals(6, Regex("@Preview").findAll(text).count(), "$name previews")
        }
    }
}
