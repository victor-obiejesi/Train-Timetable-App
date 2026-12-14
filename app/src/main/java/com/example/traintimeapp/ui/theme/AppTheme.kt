package com.example.traintimeapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.example.traintimeapp.data.AppSettings

@Composable
fun AppTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val accent = accentFromHex(settings.accentColour)
    val onAccent = if (accent.luminance() > 0.5f) Color.Black else Color.White

    TrainTimeAppTheme(darkTheme = settings.isDarkMode, dynamicColor = false) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(
                primary = accent,
                onPrimary = onAccent,
                secondaryContainer = accent.copy(alpha = 0.3f)
            ),
            content = content
        )
    }
}

fun accentFromHue(hue: Float): Color =
    Color(android.graphics.Color.HSVToColor(floatArrayOf(hue.coerceIn(0f, 360f), 0.8f, 0.8f)))

fun hueOf(color: Color): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    return hsv[0]
}

fun accentToHex(color: Color): String = "#%06X".format(color.toArgb() and 0xFFFFFF)

fun accentFromHex(hex: String): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: IllegalArgumentException) {
        Color(0xFF3F51B5)
    }