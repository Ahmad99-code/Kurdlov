package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KurdLovDarkColorScheme =
  darkColorScheme(
    primary = KurdCrimsonBright,
    onPrimary = Color.White,
    primaryContainer = KurdCrimsonDeep,
    onPrimaryContainer = KurdCrimsonSoft,
    secondary = KurdGold,
    onSecondary = KurdGoldDeep,
    secondaryContainer = Color(0xFF472A05),
    onSecondaryContainer = KurdGoldSoft,
    background = KurdNightBg,
    onBackground = KurdNightText,
    surface = KurdNightSurface,
    onSurface = KurdNightText,
    surfaceVariant = KurdNightSurfaceContainer,
    onSurfaceVariant = KurdNightTextMuted,
    surfaceContainerLowest = KurdNightBg,
    surfaceContainerLow = KurdNightSurface,
    surfaceContainer = KurdNightSurfaceContainer,
    surfaceContainerHigh = KurdNightSurfaceContainerHigh,
    outline = KurdOutlineDark,
    outlineVariant = KurdOutlineDark,
  )

private val KurdLovLightColorScheme =
  lightColorScheme(
    primary = KurdCrimson,
    onPrimary = Color.White,
    primaryContainer = KurdCrimsonSoft,
    onPrimaryContainer = KurdCrimsonDeep,
    secondary = KurdGold,
    onSecondary = Color.White,
    secondaryContainer = KurdGoldSoft,
    onSecondaryContainer = KurdGoldDeep,
    background = KurdRoseSurface,
    onBackground = KurdInk,
    surface = KurdRoseSurface,
    onSurface = KurdInk,
    surfaceVariant = KurdRoseSurfaceContainer,
    onSurfaceVariant = KurdInkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = KurdRoseSurface,
    surfaceContainer = KurdRoseSurfaceContainer,
    surfaceContainerHigh = KurdRoseSurfaceContainerHigh,
    outline = KurdOutlineLight,
    outlineVariant = KurdOutlineLight,
  )

private val KurdLovShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun KurdLovTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) KurdLovDarkColorScheme else KurdLovLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = KurdLovTypography,
    shapes = KurdLovShapes,
    content = content,
  )
}
