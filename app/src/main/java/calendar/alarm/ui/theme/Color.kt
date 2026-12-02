package calendar.alarm.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

/**
 * Colour for secondary ("grey") text. A translucent version of the normal text colour,
 * so it reads as grey on top of any calendar colour, in light and dark mode.
 */
@androidx.compose.runtime.Composable
fun secondaryTextColor(): Color =
    androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
