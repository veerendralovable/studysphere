package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val StudySphereDarkColorScheme = darkColorScheme(
    primary = IndigoPrimary,
    secondary = CalmEmerald,
    tertiary = AmberPeak,
    background = DarkBg,
    surface = GlassSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextWhite,
    onSurface = TextWhite,
    surfaceVariant = LightGlassSurface,
    onSurfaceVariant = TextMuted,
    outline = BorderGlass
)

private val StudySphereLightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = CalmEmerald,
    tertiary = AmberPeak,
    background = Color(0xFFF3F4F6),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF111827),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE5E7EB),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFD1D5DB)
)

@Composable
fun StudySphereTheme(
    darkTheme: Boolean = true, // Force dark focus mode theme by default for deep work!
    dynamicColor: Boolean = false, // Use customized Obsidian colors to avoid boring system slop
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> StudySphereDarkColorScheme
        else -> StudySphereLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
