package ai.calistir.design.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The 8 dp grid token as a Dp. */
internal val Int.dp: Dp get() = this.toFloat().dp
