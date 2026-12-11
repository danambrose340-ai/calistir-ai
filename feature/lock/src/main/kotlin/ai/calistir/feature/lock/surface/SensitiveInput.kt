package ai.calistir.feature.lock.surface

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions

/**
 * Text fields that must not feed the keyboard dictionary: no autocorrect, no
 * personalised suggestions, no learned words. Used for amounts, plates and
 * free text.
 */
object SensitiveInput {
    val options = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        autoCorrectEnabled = false,
    )
}
