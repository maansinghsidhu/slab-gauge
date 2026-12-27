package com.northfield.slabgauge.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.slabgauge.R

val SwissLightBackground = Color(0xFFF8FAFC)
val SwissLightSurface = Color(0xFFF8FAFC)
val SwissLightSurfaceContainer = Color(0xFFEFF4F9)
val SwissLightSurfaceContainerHigh = Color(0xFFE2E8F0)
val SwissLightOnSurface = Color(0xFF0F172A)
val SwissLightOnSurfaceVariant = Color(0xFF475569)
val SwissLightPrimary = Color(0xFF2563EB)
val SwissLightPrimaryContainer = Color(0xFFDBEAFE)
val SwissLightOnPrimaryContainer = Color(0xFF1E3A8A)
val SwissLightSecondary = Color(0xFFBE123C)
val SwissLightSecondaryContainer = Color(0xFFFFE4E6)
val SwissLightOnSecondaryContainer = Color(0xFF881337)
val SwissLightTertiary = Color(0xFF047857)
val SwissLightTertiaryContainer = Color(0xFFD1FAE5)
val SwissLightOnTertiaryContainer = Color(0xFF064E3B)
val SwissLightOutline = Color(0xFFCBD5E1)
val SwissLightOutlineVariant = Color(0xFF94A3B8)

val SwissDarkBackground = Color(0xFF0E1117)
val SwissDarkSurface = Color(0xFF0E1117)
val SwissDarkSurfaceContainer = Color(0xFF161B22)
val SwissDarkSurfaceContainerHigh = Color(0xFF21262D)
val SwissDarkOnSurface = Color(0xFFF1F5F9)
val SwissDarkOnSurfaceVariant = Color(0xFF94A3B8)
val SwissDarkPrimary = Color(0xFF60A5FA)
val SwissDarkOnPrimary = Color(0xFF0B1120)
val SwissDarkPrimaryContainer = Color(0xFF1E3A8A)
val SwissDarkOnPrimaryContainer = Color(0xFFDBEAFE)
val SwissDarkSecondary = Color(0xFFFB7185)
val SwissDarkOnSecondary = Color(0xFF2D0611)
val SwissDarkSecondaryContainer = Color(0xFF881337)
val SwissDarkOnSecondaryContainer = Color(0xFFFFE4E6)
val SwissDarkTertiary = Color(0xFF34D399)
val SwissDarkOnTertiary = Color(0xFF022C22)
val SwissDarkTertiaryContainer = Color(0xFF064E3B)
val SwissDarkOnTertiaryContainer = Color(0xFFA7F3D0)
val SwissDarkOutline = Color(0xFF30363D)
val SwissDarkOutlineVariant = Color(0xFF484F58)

private val LightColors = lightColorScheme(
    primary = SwissLightPrimary,
    onPrimary = Color.White,
    primaryContainer = SwissLightPrimaryContainer,
    onPrimaryContainer = SwissLightOnPrimaryContainer,
    secondary = SwissLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = SwissLightSecondaryContainer,
    onSecondaryContainer = SwissLightOnSecondaryContainer,
    tertiary = SwissLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SwissLightTertiaryContainer,
    onTertiaryContainer = SwissLightOnTertiaryContainer,
    background = SwissLightBackground,
    onBackground = SwissLightOnSurface,
    surface = SwissLightSurface,
    onSurface = SwissLightOnSurface,
    surfaceVariant = SwissLightSurfaceContainer,
    onSurfaceVariant = SwissLightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SwissLightSurface,
    surfaceContainer = SwissLightSurfaceContainer,
    surfaceContainerHigh = SwissLightSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFD5DEE8),
    outline = SwissLightOutline,
    outlineVariant = SwissLightOutlineVariant,
    error = Color(0xFFB91C1C),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = SwissDarkPrimary,
    onPrimary = SwissDarkOnPrimary,
    primaryContainer = SwissDarkPrimaryContainer,
    onPrimaryContainer = SwissDarkOnPrimaryContainer,
    secondary = SwissDarkSecondary,
    onSecondary = SwissDarkOnSecondary,
    secondaryContainer = SwissDarkSecondaryContainer,
    onSecondaryContainer = SwissDarkOnSecondaryContainer,
    tertiary = SwissDarkTertiary,
    onTertiary = SwissDarkOnTertiary,
    tertiaryContainer = SwissDarkTertiaryContainer,
    onTertiaryContainer = SwissDarkOnTertiaryContainer,
    background = SwissDarkBackground,
    onBackground = SwissDarkOnSurface,
    surface = SwissDarkSurface,
    onSurface = SwissDarkOnSurface,
    surfaceVariant = SwissDarkSurfaceContainer,
    onSurfaceVariant = SwissDarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF090C10),
    surfaceContainerLow = SwissDarkSurface,
    surfaceContainer = SwissDarkSurfaceContainer,
    surfaceContainerHigh = SwissDarkSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFF2D333B),
    outline = SwissDarkOutline,
    outlineVariant = SwissDarkOutlineVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF2D0606),
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk_regular, FontWeight.Normal),
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold),
)

val SlabGaugeTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontFeatureSettings = "tnum",
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum",
    ),
)

val SlabGaugeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun SlabGaugeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SlabGaugeTypography,
        shapes = SlabGaugeShapes,
        content = content,
    )
}
