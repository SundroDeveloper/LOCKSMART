package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioColorScheme = darkColorScheme(
  primary = ElectricViolet,
  onPrimary = TextPrimary,
  primaryContainer = ElectricVioletContainer,
  onPrimaryContainer = TextPrimary,
  secondary = CyberCyan,
  onSecondary = StudioObsidian,
  secondaryContainer = CyberCyanContainer,
  onSecondaryContainer = TextPrimary,
  tertiary = CoralPink,
  onTertiary = TextPrimary,
  background = StudioObsidian,
  onBackground = TextPrimary,
  surface = StudioSurface,
  onSurface = TextPrimary,
  surfaceVariant = StudioSurfaceElevated,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = StudioObsidian,
  surfaceContainerLow = StudioSurface,
  surfaceContainer = StudioSurfaceElevated,
  surfaceContainerHigh = StudioSurfaceHigh,
  outline = StudioOutline,
  outlineVariant = StudioOutlineBright
)

val StudioShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LockCraftTheme(
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = StudioColorScheme,
    typography = StudioTypography,
    shapes = StudioShapes,
    content = content
  )
}
