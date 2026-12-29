package com.ifochka.m14n.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

// Every color a component uses is set, because the defaults of Material are violet.
private fun DesignColors.applyTo(scheme: ColorScheme) =
    scheme.copy(
        primary = main,
        onPrimary = onMain,
        primaryContainer = line,
        onPrimaryContainer = main,
        inversePrimary = background,
        secondary = main,
        onSecondary = onMain,
        secondaryContainer = line,
        onSecondaryContainer = text,
        tertiary = teal,
        onTertiary = onMain,
        tertiaryContainer = line,
        onTertiaryContainer = teal,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        surfaceVariant = surface,
        onSurfaceVariant = textDim,
        surfaceTint = main,
        inverseSurface = text,
        inverseOnSurface = background,
        error = red,
        onError = onMain,
        errorContainer = surface,
        onErrorContainer = red,
        outline = textDim,
        outlineVariant = line,
        surfaceBright = line,
        surfaceDim = background,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface,
        surfaceContainerLow = surface,
        surfaceContainerLowest = background,
    )

private val DarkScheme = DarkDesignColors.applyTo(darkColorScheme())
private val LightScheme = LightDesignColors.applyTo(lightColorScheme())

private val SmallCorner = RoundedCornerShape(4.dp)
private val CardCorner = RoundedCornerShape(8.dp)

private val M14nShapes = Shapes(
    extraSmall = SmallCorner,
    small = SmallCorner,
    medium = CardCorner,
    large = CardCorner,
    extraLarge = CardCorner,
)

@Composable
fun M14nTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDesignColors provides if (isDark) DarkDesignColors else LightDesignColors) {
        MaterialTheme(
            colorScheme = if (isDark) DarkScheme else LightScheme,
            shapes = M14nShapes,
            content = content,
        )
    }
}
