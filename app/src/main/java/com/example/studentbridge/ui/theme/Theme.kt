package com.example.studentbridge.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun StudentBridgeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary          = PrimaryBlue,
            onPrimary        = Color.White,
            secondary        = DarkBlue,
            background       = BackgroundGray,
            surface          = CardWhite,
            onBackground     = TextDark,
            onSurface        = TextDark,
        ),
        content = content
    )
}