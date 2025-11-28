package com.warehousepicker.ui.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

private val wearColorPalette: Colors = Colors(
    primary = androidx.compose.ui.graphics.Color(0xFF32B8C6),
    primaryVariant = androidx.compose.ui.graphics.Color(0xFF1D7480),
    secondary = androidx.compose.ui.graphics.Color(0xFFFF5459),
    secondaryVariant = androidx.compose.ui.graphics.Color(0xFFC0152F),
    background = androidx.compose.ui.graphics.Color(0xFF000000),
    surface = androidx.compose.ui.graphics.Color(0xFF1A1A1A),
    error = androidx.compose.ui.graphics.Color(0xFFFF5459),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onBackground = androidx.compose.ui.graphics.Color.White,
    onSurface = androidx.compose.ui.graphics.Color.White,
    onError = androidx.compose.ui.graphics.Color.White
)

@Composable
fun WearAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = wearColorPalette,
        content = content
    )
}