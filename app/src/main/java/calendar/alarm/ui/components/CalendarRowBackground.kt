package calendar.alarm.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Width of the opaque calendar colour bar on the left of event, alarm and calendar rows. */
val CALENDAR_BAR_WIDTH: Dp = 12.dp

/** How far calendar rows (bar and fill) are indented under their account row, on the left. */
val CALENDAR_INDENT: Dp = 16.dp

/** How far calendar rows' fill stops before the right edge (their checkbox is inset by this). */
val CALENDAR_END_INDENT: Dp = 24.dp

/** Opacity of the calendar colour fill for active rows. */
const val CALENDAR_ROW_FILL_ALPHA = 0.6f

/** Darkness of the normal top/bottom edge shading of rows. */
const val ROW_SHADE = 0.15f

/** Stronger edge shading where account groups meet (above an account, below its last row). */
const val GROUP_SHADE = 0.3f

/**
 * Translucent black darkening the top and bottom edges (0 for none), giving rows some volume.
 */
private fun shadeBrush(top: Float, bottom: Float): Brush {
    val volumeProportion = 0.1f
    return Brush.verticalGradient(
        0.00f to Color.Black.copy(alpha = top),
        volumeProportion to Color.Transparent,
        1.00f - volumeProportion to Color.Transparent,
        1.00f to Color.Black.copy(alpha = bottom)
    )
}

/**
 * Row background for calendar items: a translucent fill of the calendar colour and an
 * opaque bar on the left, with the volume shading on top.
 * With an [inset] (and [endInset]), the fill, bar and shading start that far from the left
 * (and stop that far from the right) edge, leaving the indents plain (e.g. to show nesting).
 * With [shadeIndentsAtBottom], the indents also get the bottom shading (e.g. on the last row
 * of a group, so the group's closing shade runs the full width).
 * Content should be padded by at least [inset] + [CALENDAR_BAR_WIDTH] on the start side.
 */
fun Modifier.calendarRowBackground(
    color: Color,
    fillAlpha: Float,
    barAlpha: Float = 1f,
    inset: Dp = 0.dp,
    endInset: Dp = 0.dp,
    bottomShade: Float = ROW_SHADE,
    shadeIndentsAtBottom: Boolean = false,
): Modifier = drawBehind {
    val left = inset.toPx()
    val right = endInset.toPx()
    val area = Size(size.width - left - right, size.height)
    val topLeft = Offset(left, 0f)
    drawRect(color.copy(alpha = fillAlpha), topLeft = topLeft, size = area)
    drawRect(
        color.copy(alpha = barAlpha),
        topLeft = topLeft,
        size = Size(CALENDAR_BAR_WIDTH.toPx(), size.height),
    )
    drawRect(shadeBrush(top = ROW_SHADE, bottom = bottomShade), topLeft = topLeft, size = area)
    if (shadeIndentsAtBottom) {
        val indentShade = shadeBrush(top = 0f, bottom = bottomShade)
        drawRect(indentShade, size = Size(left, size.height))
        drawRect(indentShade, topLeft = Offset(size.width - right, 0f), size = Size(right, size.height))
    }
}

/**
 * Only the colour bar on the left, for rows that keep their own background (account rows).
 * Several colours (e.g. one per calendar of an account) are stacked top to bottom as equal
 * solid steps, in the given order.
 * [topShade] and [bottomShade] should match the row's own shading.
 * Content should be padded by at least [width] on the start side.
 */
fun Modifier.calendarBar(
    colors: List<Color>,
    width: Dp = CALENDAR_BAR_WIDTH,
    topShade: Float = ROW_SHADE,
    bottomShade: Float = ROW_SHADE,
): Modifier = drawBehind {
    if (colors.isEmpty()) return@drawBehind
    val barSize = Size(width.toPx(), size.height)
    val stepHeight = size.height / colors.size
    colors.forEachIndexed { index, color ->
        drawRect(
            color,
            topLeft = Offset(0f, index * stepHeight),
            size = Size(barSize.width, stepHeight),
        )
    }
    drawRect(shadeBrush(topShade, bottomShade), size = barSize)
}
