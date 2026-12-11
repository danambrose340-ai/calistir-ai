package ai.calistir.design.components

import android.content.Context
import android.media.AudioManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** System key effects, mapped to the platform audition. */
enum class SoundFx(val effect: Int) {
    PRESS(AudioManager.FX_KEY_CLICK),
    LONG_PRESS(AudioManager.FX_KEYPRESS_STANDARD),
}

/**
 * Plays system key effects. A missing audio service, a muted device or a
 * rejected call all stay silent: sound is confirmation, never the feedback.
 */
class SoundFxPlayer internal constructor(private val audio: AudioManager?) {

    fun play(sound: SoundFx) {
        val manager = audio ?: return
        try {
            manager.playSoundEffect(sound.effect)
        } catch (_: RuntimeException) {
            // No audio backend (headless, muted profile): the press still paints.
        }
    }
}

/** The shell's press audition, remembered across recomposition. */
@Composable
fun rememberSoundFx(): SoundFxPlayer {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        SoundFxPlayer(context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)
    }
}
