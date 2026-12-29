package com.ifochka.m14n.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The colors of `design/tokens.json`, with the same names. */
data class DesignColors(
    val background: Color,
    val surface: Color,
    val line: Color,
    val text: Color,
    val textDim: Color,
    val main: Color,
    val onMain: Color,
    val teal: Color,
    val red: Color,
    val rankUp: Color,
    val rankDown: Color,
)

val DarkDesignColors = DesignColors(
    background = Color(0xFF15100A),
    surface = Color(0xFF211A11),
    line = Color(0xFF3A2E1C),
    text = Color(0xFFFFF3DC),
    textDim = Color(0xFFCDBFA6),
    main = Color(0xFFFFB000),
    onMain = Color(0xFF15100A),
    teal = Color(0xFF23C7D9),
    red = Color(0xFFFF4B33),
    rankUp = Color(0xFF00C853),
    rankDown = Color(0xFFFF4B33),
)

val LightDesignColors = DesignColors(
    background = Color(0xFFF4EAD5),
    surface = Color(0xFFFFFBF0),
    line = Color(0xFFD9CBAE),
    text = Color(0xFF1D1A16),
    textDim = Color(0xFF5E5546),
    main = Color(0xFFBF3318),
    onMain = Color(0xFFFFFBF0),
    teal = Color(0xFF0B727B),
    red = Color(0xFFBF3318),
    rankUp = Color(0xFF19733A),
    rankDown = Color(0xFFBF3318),
)

val LocalDesignColors = staticCompositionLocalOf { DarkDesignColors }
