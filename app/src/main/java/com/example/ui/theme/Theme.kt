package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class NexusColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val glassBorder: Color,
    val subtleFill: Color,
    val subtleBorder: Color,
    val dockFill: Color,
    val sheetContainer: Color,
    val accentViolet: Color,
    val accentCyan: Color,
    val accentMint: Color,
    val accentAmber: Color,
    val accentCoral: Color,
    val accentPink: Color,
    val violetMuted: Color,
    val cyanMuted: Color,
    val mintMuted: Color,
    val amberMuted: Color,
    val coralMuted: Color,
    val pinkMuted: Color,
    val codeBg: Color,
    val codeHeaderBg: Color,
    val codeText: Color,
    val codeBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color
)

private val DarkNexusColors = NexusColors(
    isDark = true,
    bgTop = Color(0xFF0A081D),
    bgMid = Color(0xFF151133),
    bgBottom = Color(0xFF0C0A1E),
    glassSurface = Color(0xB8181336),
    glassElevated = Color(0xCC221A48),
    glassBorder = Color(0x30FFFFFF),
    subtleFill = Color(0x22FFFFFF),
    subtleBorder = Color(0x24FFFFFF),
    dockFill = Color(0xDF181238),
    sheetContainer = Color(0xFF14102E),
    accentViolet = Color(0xFF9F7AEA),
    accentCyan = Color(0xFF38BDF8),
    accentMint = Color(0xFF34D399),
    accentAmber = Color(0xFFFBBF24),
    accentCoral = Color(0xFFFB7185),
    accentPink = Color(0xFFF472B6),
    violetMuted = Color(0x338B5CF6),
    cyanMuted = Color(0x2E38BDF8),
    mintMuted = Color(0x2B34D399),
    amberMuted = Color(0x2EF59E0B),
    coralMuted = Color(0x33F43F5E),
    pinkMuted = Color(0x2EEC4899),
    codeBg = Color(0xFF090D16),
    codeHeaderBg = Color(0xFF101727),
    codeText = Color(0xFFE2E8F0),
    codeBorder = Color(0x2EFFFFFF),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFFB4C0DA),
    textTertiary = Color(0xFF7B8AA8)
)

private val LightNexusColors = NexusColors(
    isDark = false,
    bgTop = Color(0xFFF4F6FC),
    bgMid = Color(0xFFECEFFA),
    bgBottom = Color(0xFFF6F8FC),
    glassSurface = Color(0xEBFFFFFF),
    glassElevated = Color(0xFFF8FAFF),
    glassBorder = Color(0xFFD5DCEB),
    subtleFill = Color(0xFFECF0F8),
    subtleBorder = Color(0xFFD6DEED),
    dockFill = Color(0xF5FFFFFF),
    sheetContainer = Color(0xFFFFFFFF),
    accentViolet = Color(0xFF6344D4),
    accentCyan = Color(0xFF0369A1),
    accentMint = Color(0xFF047857),
    accentAmber = Color(0xFFB45309),
    accentCoral = Color(0xFFBE123C),
    accentPink = Color(0xFFBE185D),
    violetMuted = Color(0xFFEDE9FE),
    cyanMuted = Color(0xFFE0F2FE),
    mintMuted = Color(0xFFD1FAE5),
    amberMuted = Color(0xFFFEF3C7),
    coralMuted = Color(0xFFFFE4E6),
    pinkMuted = Color(0xFFFCE7F3),
    codeBg = Color(0xFF111827),
    codeHeaderBg = Color(0xFF1F2937),
    codeText = Color(0xFFE5E7EB),
    codeBorder = Color(0xFFCBD5E1),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textTertiary = Color(0xFF64748B)
)

val LocalNexusColors = staticCompositionLocalOf { DarkNexusColors }

object NexusTheme {
    val colors: NexusColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNexusColors.current
}

private val NexusDarkColorScheme = darkColorScheme(
    primary = NexusPrimary,
    onPrimary = NexusOnPrimary,
    primaryContainer = NexusPrimaryMuted,
    onPrimaryContainer = Color(0xFFDCE1FF),
    secondary = NexusMint,
    onSecondary = Color(0xFF04261B),
    secondaryContainer = NexusMintMuted,
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = NexusCyan,
    onTertiary = Color(0xFF062130),
    tertiaryContainer = Color(0xFF102A3C),
    onTertiaryContainer = Color(0xFFBAE6FD),
    error = NexusRose,
    onError = Color.White,
    errorContainer = NexusRoseMuted,
    onErrorContainer = Color(0xFFFECDD3),
    background = Color(0xFF0A081D),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF14102E),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1F1942),
    onSurfaceVariant = Color(0xFFB4C0DA),
    surfaceContainerLowest = Color(0xFF08061A),
    surfaceContainerLow = Color(0xFF0F0C26),
    surfaceContainer = Color(0xFF14102E),
    surfaceContainerHigh = Color(0xFF1C163B),
    surfaceContainerHighest = Color(0xFF261E4D),
    outline = Color(0xFF3E356B),
    outlineVariant = Color(0xFF2B244E)
)

private val NexusLightColorScheme = lightColorScheme(
    primary = Color(0xFF543FD3),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7E3FF),
    onPrimaryContainer = Color(0xFF1F1461),
    secondary = Color(0xFF047857),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFF0369A1),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    error = Color(0xFFBE123C),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = Color(0xFFF4F6FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEAEFF8),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFF),
    surfaceContainer = Color(0xFFF1F4FB),
    surfaceContainerHigh = Color(0xFFE8EDF7),
    surfaceContainerHighest = Color(0xFFDDE4F2),
    outline = Color(0xFFB8C4DA),
    outlineVariant = Color(0xFFD6DEED)
)

val NexusShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NexusLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NexusDarkColorScheme else NexusLightColorScheme
    val nexusColors = if (darkTheme) DarkNexusColors else LightNexusColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalNexusColors provides nexusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexusTypography,
            shapes = NexusShapes,
            content = content
        )
    }
}
