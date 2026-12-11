package ai.calistir.design.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Grid token as Dp. */
val Int.dp: Dp get() = this.toFloat().dp

/** Type token as sp. */
val Int.sp: TextUnit get() = this.toFloat().sp

/** Tracking as em. */
fun Float.em(): TextUnit = TextUnit(this, TextUnitType.Em)
