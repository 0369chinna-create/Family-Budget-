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
    primary = MinimalBlueDark,
    onPrimary = MinimalCharcoal,
    primaryContainer = MinimalBlueContainerDark,
    onPrimaryContainer = MinimalOnBlueContainerDark,
    secondary = MinimalSlateDark,
    tertiary = MinimalOrange,
    background = MinimalBgDark,
    surface = MinimalSurfaceDark,
    surfaceVariant = MinimalSurfaceVariantDark,
    onBackground = MinimalCharcoalDark,
    onSurface = MinimalCharcoalDark,
    outline = MinimalSlateDark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = MinimalBlue,
    onPrimary = Color.White,
    primaryContainer = MinimalBlueContainer,
    onPrimaryContainer = MinimalOnBlueContainer,
    secondary = MinimalSlate,
    tertiary = MinimalOrange,
    background = MinimalBg,
    surface = MinimalSurface,
    surfaceVariant = MinimalSurfaceVariant,
    onBackground = MinimalCharcoal,
    onSurface = MinimalCharcoal,
    outline = MinimalBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is false by default to ensure our custom theme is perfectly visible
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
