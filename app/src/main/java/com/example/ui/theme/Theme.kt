package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFFd1e4ff),
    onPrimary = Color(0xFF00315a),
    primaryContainer = Color(0xFF00487d),
    onPrimaryContainer = Color(0xFFd1e4ff),
    secondary = Color(0xFFb8c8df),
    onSecondary = Color(0xFF223244),
    secondaryContainer = Color(0xFF39495c),
    onSecondaryContainer = Color(0xFFd4e4fc),
    background = Color(0xFF1a1c1e),
    onBackground = Color(0xFFe1e2e5),
    surface = Color(0xFF1a1c1e),
    onSurface = Color(0xFFe1e2e5),
    outline = Color(0xFF8e9199),
    outlineVariant = Color(0xFF44474e)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = Color(0xFF0061a4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFd1e4ff),
    onPrimaryContainer = Color(0xFF001d36),
    secondary = Color(0xFF535f70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFf0f4f8),
    onSecondaryContainer = Color(0xFF1a1c1e),
    background = Color(0xFFf7f9fc),
    onBackground = Color(0xFF1a1c1e),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1a1c1e),
    outline = Color(0xFFe1e2e5),
    outlineVariant = Color(0xFFe1e2e5)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Override dynamic colors to default to false so user-specified themes shine completely
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
