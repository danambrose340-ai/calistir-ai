package ai.calistir.design.tokens

import ai.calistir.core.model.Theme
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import androidx.compose.ui.graphics.toArgb

/**
 * The JSON files are the colour law. Any drift between a file and its Kotlin
 * token object fails here, so hand-editing either side is safe.
 */
class TokenParityTest {

    private fun json(theme: Theme): JsonObject {
        val file = File("tokens/${theme.tokenKey}.json")
        check(file.exists()) { "missing token file ${file.path}" }
        return Json.parseToJsonElement(file.readText()) as JsonObject
    }

    private fun hex(value: String): Long = value.removePrefix("#").toLong(16) or 0xFF000000L

    private fun assertColours(theme: Theme) {
        val tokens = tokensFor(theme)
        val source = json(theme)
        fun key(name: String, actual: androidx.compose.ui.graphics.Color) {
            val expected = hex(source.getValue(name).jsonPrimitive.content)
            assertEquals(expected.toInt(), actual.toArgb(), "$theme/$name")
        }
        key("bg", tokens.colors.bg)
        key("surface", tokens.colors.surface)
        key("text", tokens.colors.text)
        key("textDim", tokens.colors.textDim)
        key("textMuted", tokens.colors.textMuted)
        key("action", tokens.colors.action)
        key("alarm", tokens.colors.alarm)
        key("motion", tokens.colors.motion)
        key("bracket", tokens.colors.bracket)
        key("bloom", tokens.colors.bloom)
        key("hud", tokens.colors.hud)
        key("sunken", tokens.colors.sunken)
        key("raised", tokens.colors.raised)
        key("overlay", tokens.colors.overlay)
    }

    @Test
    fun `wire matches its file`() = assertColours(Theme.Wire)

    @Test
    fun `atlas matches its file`() = assertColours(Theme.Atlas)

    @Test
    fun `high contrast matches its file`() = assertColours(Theme.HighContrast)

    @Test
    fun `dim matches its file`() = assertColours(Theme.Dim)

    @Test
    fun `miami matches its file`() = assertColours(Theme.Miami)

    @Test
    fun `mono matches its file`() = assertColours(Theme.Mono)

    @Test
    fun `radius and body come from the files and agree`() {
        TokenThemes.all.forEach { theme ->
            val source = json(theme)
            assertEquals(2, source.getValue("radiusPx").jsonPrimitive.content.toInt())
            assertEquals(16, source.getValue("bodySp").jsonPrimitive.content.toInt())
            assertEquals(2f, tokensFor(theme).metrics.radius.value)
            assertEquals(16, tokensFor(theme).metrics.type.body)
        }
    }

    @Test
    fun `scanline alpha and step come from the files`() {
        TokenThemes.all.forEach { theme ->
            val source = json(theme)
            assertEquals(
                0.07f,
                source.getValue("scanlineAlpha").jsonPrimitive.content.toFloat(),
                "$theme/scanlineAlpha",
            )
            assertEquals(
                3f,
                source.getValue("scanlineStepPx").jsonPrimitive.content.toFloat(),
                "$theme/scanlineStepPx",
            )
            assertEquals(0.07f, tokensFor(theme).metrics.scanlineAlpha, "$theme token alpha")
            assertEquals(3f, tokensFor(theme).metrics.scanlineStep.value, "$theme token step")
        }
    }

    @Test
    fun `every theme resolves and flags are total`() {
        assertEquals(6, ThemeCatalog.all().size)
        TokenThemes.all.forEach { assertColours(it) }
    }
}
