package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Targets, click semantics and press handling for every action component. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class A11yTest {
    @get:Rule
    val compose = createComposeRule()

    private var clicked = 0

    private fun mount(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent { CalistirTheme(Theme.Wire) { Column { content() } } }
        compose.waitForIdle()
    }

    private fun check(label: String) {
        compose.onNodeWithText(label)
            .assertHeightIsAtLeast(48.dp)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
            .performClick()
    }

    @Test
    fun `actions meet the 48 dp target and fire`() {
        mount {
            PrimaryAction("GO", onClick = { clicked++ })
            SecondaryAction("COUNTER", onClick = { clicked++ })
            GhostAction("SKIP", onClick = { clicked++ })
            DangerAction("BURN", onClick = { clicked++ })
            IconAction("X", "CLOSE", onClick = { clicked++ })
        }
        listOf("GO", "COUNTER", "SKIP", "BURN").forEach(::check)
        compose.onNodeWithContentDescription("CLOSE", useUnmergedTree = true)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assert(clicked == 5)
    }

    @Test
    fun `disabled actions still keep the target`() {
        mount { PrimaryAction("HELD", state = ControlState.Disabled) }
        compose.onNodeWithText("HELD").assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun `text components expose no fake click`() {
        mount { BodyText("body") }
        compose.onNodeWithText("body").assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnClick))
    }

    private fun assert(value: Boolean) = kotlin.test.assertTrue(value)
}
