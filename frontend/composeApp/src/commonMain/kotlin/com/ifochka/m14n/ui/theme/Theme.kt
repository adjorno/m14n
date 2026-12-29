package com.ifochka.m14n.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Every color a component uses is set, because the defaults of Material are violet.
private val M14nDarkColorScheme = with(DesignColors) {
    darkColorScheme(
        primary = Main,
        onPrimary = OnMain,
        primaryContainer = Line,
        onPrimaryContainer = Main,
        inversePrimary = Background,
        secondary = Main,
        onSecondary = OnMain,
        secondaryContainer = Line,
        onSecondaryContainer = Text,
        tertiary = Teal,
        onTertiary = OnMain,
        tertiaryContainer = Line,
        onTertiaryContainer = Teal,
        background = Background,
        onBackground = Text,
        surface = Background,
        onSurface = Text,
        surfaceVariant = Surface,
        onSurfaceVariant = TextDim,
        surfaceTint = Main,
        inverseSurface = Text,
        inverseOnSurface = Background,
        error = Red,
        onError = OnMain,
        errorContainer = Surface,
        onErrorContainer = Red,
        outline = TextDim,
        outlineVariant = Line,
        surfaceBright = Line,
        surfaceDim = Background,
        surfaceContainer = Surface,
        surfaceContainerHigh = Surface,
        surfaceContainerHighest = Surface,
        surfaceContainerLow = Surface,
        surfaceContainerLowest = Background,
    )
}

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
fun M14nTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = M14nDarkColorScheme,
        shapes = M14nShapes,
        content = content,
    )
}
