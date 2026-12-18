package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = MosqueGreen,
    onPrimary = PureWhite,
    primaryContainer = SoftGreenMist,
    onPrimaryContainer = DeepGreenInk,
    secondary = IslamicBlue,
    onSecondary = PureWhite,
    secondaryContainer = SkyBlueMist,
    onSecondaryContainer = DeepBlueInk,
    tertiary = DeepTealBlue,
    onTertiary = PureWhite,
    tertiaryContainer = TealMist,
    onTertiaryContainer = DeepTealInk,
    background = CoolMistWhite,
    onBackground = ObsidianBlack,
    surface = PureWhite,
    onSurface = ObsidianBlack,
    surfaceVariant = SoftIceSurface,
    onSurfaceVariant = SlateCharcoal,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = CoolMistWhite,
    surfaceContainer = SoftIceSurface,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = SurfaceHighest,
    outline = HairlineOutline,
    outlineVariant = SoftBorderGray,
    error = AlertCrimson,
    onError = PureWhite,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = OnAlertCrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = BrightMosqueGreen,
    onPrimary = DarkGreenInk,
    primaryContainer = DarkGreenContainer,
    onPrimaryContainer = MintText,
    secondary = BrightIslamicBlue,
    onSecondary = DarkBlueInk,
    secondaryContainer = DarkBlueContainer,
    onSecondaryContainer = SkyText,
    tertiary = BrightTeal,
    onTertiary = DarkTealInk,
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = SoftCyanText,
    background = TrueBlackBg,
    onBackground = CrispWhiteText,
    surface = TrueBlackBg,
    onSurface = CrispWhiteText,
    surfaceVariant = DarkSurfaceVar,
    onSurfaceVariant = DarkOnSurfaceVar,
    surfaceContainerLowest = DarkLowest,
    surfaceContainerLow = DarkLow,
    surfaceContainer = DarkMid,
    surfaceContainerHigh = DarkHigh,
    surfaceContainerHighest = DarkHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVar,
    error = AlertCrimson,
    onError = PureWhite,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = OnAlertCrimsonContainer
)

val MasjidShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MasjidUmarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MasjidTypography,
        shapes = MasjidShapes,
        content = content
    )
}
