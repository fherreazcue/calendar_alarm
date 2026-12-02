package calendar.alarm.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Width of the opaque calendar colour bar on the left of event and alarm rows. */
val CALENDAR_BAR_WIDTH: Dp = 12.dp

/** Opacity of the calendar colour fill for active rows. */
const val CALENDAR_ROW_FILL_ALPHA = 0.6f

/** Vertical gradient that darkens the top and bottom edges, giving the row some volume. */
private fun volumeBrush(color: Color): Brush {
    val volumeProportion = 0.1f
    val darkerColor = lerp(color, Color.Black, 0.15f)
    return Brush.verticalGradient(
        0.00f to darkerColor,
        volumeProportion to color,
        1.00f - volumeProportion to color,
        1.00f to darkerColor
    )
}

/**
 * Row background for calendar items: a translucent fill of the calendar colour and an
 * opaque bar on the left, both with the volume gradient.
 * Content should be padded by at least [CALENDAR_BAR_WIDTH] on the start side.
 */
fun Modifier.calendarRowBackground(
    color: Color,
    fillAlpha: Float,
    barAlpha: Float = 1f,
): Modifier = drawBehind {
    drawRect(volumeBrush(color.copy(alpha = fillAlpha)))
    drawRect(
        volumeBrush(color.copy(alpha = barAlpha)),
        size = Size(CALENDAR_BAR_WIDTH.toPx(), size.height),
    )
}
