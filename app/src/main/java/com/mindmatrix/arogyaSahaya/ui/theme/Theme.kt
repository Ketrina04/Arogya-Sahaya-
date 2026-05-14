package com.mindmatrix.arogyaSahaya.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// High-contrast palette for elderly accessibility
val BluePrimary    = Color(0xFF0A3D8F)
val BlueLight      = Color(0xFF1565C0)
val BlueDark       = Color(0xFF062060)
val OrangeAccent   = Color(0xFFE65100)
val OrangeLight    = Color(0xFFFF6D00)
val RedSOS         = Color(0xFFB71C1C)
val RedSOSLight    = Color(0xFFE53935)
val GreenVital     = Color(0xFF1B5E20)
val BackgroundMain = Color(0xFFF5F7FF)
val SurfaceCard    = Color(0xFFFFFFFF)
val TextPrimary    = Color(0xFF0D0D0D)
val TextSecondary  = Color(0xFF37474F)
val TextHint       = Color(0xFF78909C)
val BorderColor    = Color(0xFFCFD8DC)
val SuccessGreen   = Color(0xFF2E7D32)
val WarningAmber   = Color(0xFFF57F17)

private val ColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4FF),
    secondary = OrangeAccent,
    onSecondary = Color.White,
    background = BackgroundMain,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    error = RedSOS,
)

@Composable
fun ArogyaSahayaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, content = content)
}
