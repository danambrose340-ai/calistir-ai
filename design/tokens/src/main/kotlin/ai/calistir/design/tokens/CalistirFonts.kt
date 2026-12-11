package ai.calistir.design.tokens

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * Bundled IBM Plex font families (OFL). Indirection so token objects
 * reference CalistirFonts instead of system FontFamily fallbacks.
 */
object CalistirFonts {
    /** Display family: IBM Plex Mono Medium + SemiBold + Bold (125% weight pairing). */
    val display: FontFamily = FontFamily(
        Font(ai.design.tokens.R.font.ibm_plex_mono_medium, FontWeight.Medium),
        Font(ai.design.tokens.R.font.ibm_plex_mono_semibold, FontWeight.SemiBold),
        Font(ai.design.tokens.R.font.ibm_plex_mono_bold, FontWeight.Bold),
    )

    /** Body family: IBM Plex Sans Regular + Medium + SemiBold. */
    val body: FontFamily = FontFamily(
        Font(ai.design.tokens.R.font.ibm_plex_sans_regular, FontWeight.Normal),
        Font(ai.design.tokens.R.font.ibm_plex_sans_medium, FontWeight.Medium),
        Font(ai.design.tokens.R.font.ibm_plex_sans_semibold, FontWeight.SemiBold),
    )
}
