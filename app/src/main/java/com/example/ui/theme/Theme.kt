package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AnitistDarkColorScheme = darkColorScheme(
    primary = ToriiVermilion,
    onPrimary = PureWhite,
    primaryContainer = DeepLacquer,
    onPrimaryContainer = WashiWhite,
    secondary = WashiWhite,
    onSecondary = SumiObsidian,
    secondaryContainer = ElevatedInk,
    onSecondaryContainer = WashiWhite,
    tertiary = CrimsonBright,
    onTertiary = PureWhite,
    tertiaryContainer = CrimsonSubtle,
    onTertiaryContainer = WashiWhite,
    background = SumiObsidian,
    onBackground = WashiWhite,
    surface = CharcoalPlate,
    onSurface = WashiWhite,
    surfaceVariant = ElevatedInk,
    onSurfaceVariant = StoneAsh,
    outline = HairlineBorder,
    outlineVariant = MutedGraphite,
    error = CrimsonBright,
    onError = PureWhite,
    surfaceContainerLowest = SumiObsidian,
    surfaceContainerLow = SubtleSurface,
    surfaceContainer = CharcoalPlate,
    surfaceContainerHigh = ElevatedInk,
    surfaceContainerHighest = HairlineBorder
)

val AnitistShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun AnitistTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AnitistDarkColorScheme,
        typography = Typography,
        shapes = AnitistShapes,
        content = content
    )
}
