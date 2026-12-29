package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PERSIAN }

private val StudioLightColorScheme = lightColorScheme(
    primary = StudioBlue,
    onPrimary = PureWhite,
    primaryContainer = StudioIce,
    onPrimaryContainer = StudioBlueDeep,
    secondary = StudioBlueBright,
    onSecondary = PureWhite,
    secondaryContainer = StudioSurfaceHigh,
    onSecondaryContainer = InkPrimary,
    tertiary = StudioCyan,
    onTertiary = PureWhite,
    background = StudioCanvas,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = StudioSurfaceContainer,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = StudioCanvas,
    surfaceContainer = StudioSurfaceContainer,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioIceBorder,
    outline = HairlineBorder,
    outlineVariant = Color(0xFFEEF2F7),
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorRed,
)

private val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun StudioTheme(
    language: AppLanguage = AppLanguage.PERSIAN,
    content: @Composable () -> Unit,
) {
    val direction = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalAppLanguage provides language,
    ) {
        MaterialTheme(
            colorScheme = StudioLightColorScheme,
            typography = studioTypography(isPersian = language == AppLanguage.PERSIAN),
            shapes = StudioShapes,
            content = content,
        )
    }
}
