package com.example.itantra.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val ITantraDarkColorScheme = darkColorScheme(

    primary = ITantraOrange,

    onPrimary = Color.Black,

    secondary = ITantraBlue,

    onSecondary = Color.White,

    tertiary = ITantraGreen,

    background = ITantraBackground,

    onBackground = ITantraText,

    surface = ITantraSurface,

    onSurface = ITantraText,

    surfaceVariant = ITantraSurfaceDark,

    onSurfaceVariant = ITantraTextSecondary,

    outline = ITantraBorder,

    error = ITantraRed,

    onError = Color.White
)

@Composable
fun ITantraTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    val colorScheme = ITantraDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}