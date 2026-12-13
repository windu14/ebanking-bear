// File: app/src/main/java/com/ebanking/bear/ui/theme/Theme.kt
@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext

private val BearLightColorScheme = lightColorScheme(
    primary = BearEspressoPrimaryLight,
    onPrimary = BearOnPrimaryLight,
    primaryContainer = BearPrimaryContainerLight,
    onPrimaryContainer = BearOnPrimaryContainerLight,
    secondary = BearHoneySecondaryLight,
    onSecondary = BearOnSecondaryLight,
    secondaryContainer = BearSecondaryContainerLight,
    onSecondaryContainer = BearOnSecondaryContainerLight,
    tertiary = BearCaramelTertiaryLight,
    onTertiary = BearOnTertiaryLight,
    tertiaryContainer = BearTertiaryContainerLight,
    onTertiaryContainer = BearOnTertiaryContainerLight,
    error = BearErrorLight,
    onError = BearOnErrorLight,
    errorContainer = BearErrorContainerLight,
    onErrorContainer = BearOnErrorContainerLight,
    background = BearBackgroundLight,
    onBackground = BearOnBackgroundLight,
    surface = BearSurfaceLight,
    onSurface = BearOnSurfaceLight,
    surfaceVariant = BearSurfaceVariantLight,
    onSurfaceVariant = BearOnSurfaceVariantLight,
    outline = BearOutlineLight,
    outlineVariant = BearOutlineVariantLight,
    surfaceContainerLowest = BearSurfaceContainerLowestLight,
    surfaceContainerLow = BearSurfaceContainerLowLight,
    surfaceContainer = BearSurfaceContainerLight,
    surfaceContainerHigh = BearSurfaceContainerHighLight,
    surfaceContainerHighest = BearSurfaceContainerHighestLight
)

private val BearDarkColorScheme = darkColorScheme(
    primary = BearEspressoPrimaryDark,
    onPrimary = BearOnPrimaryDark,
    primaryContainer = BearPrimaryContainerDark,
    onPrimaryContainer = BearOnPrimaryContainerDark,
    secondary = BearHoneySecondaryDark,
    onSecondary = BearOnSecondaryDark,
    secondaryContainer = BearSecondaryContainerDark,
    onSecondaryContainer = BearOnSecondaryContainerDark,
    tertiary = BearCaramelTertiaryDark,
    onTertiary = BearOnTertiaryDark,
    tertiaryContainer = BearTertiaryContainerDark,
    onTertiaryContainer = BearOnTertiaryContainerDark,
    error = BearErrorDark,
    onError = BearOnErrorDark,
    errorContainer = BearErrorContainerDark,
    onErrorContainer = BearOnErrorContainerDark,
    background = BearBackgroundDark,
    onBackground = BearOnBackgroundDark,
    surface = BearSurfaceDark,
    onSurface = BearOnSurfaceDark,
    surfaceVariant = BearSurfaceVariantDark,
    onSurfaceVariant = BearOnSurfaceVariantDark,
    outline = BearOutlineDark,
    outlineVariant = BearOutlineVariantDark,
    surfaceContainerLowest = BearSurfaceContainerLowestDark,
    surfaceContainerLow = BearSurfaceContainerLowDark,
    surfaceContainer = BearSurfaceContainerDark,
    surfaceContainerHigh = BearSurfaceContainerHighDark,
    surfaceContainerHighest = BearSurfaceContainerHighestDark
)

object BearTheme {
    val extendedColors: BearExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBearExtendedColors.current
}

@Composable
fun EBankingBearTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> BearDarkColorScheme
        else -> BearLightColorScheme
    }
    val extendedColors = if (darkTheme) DarkBearExtendedColors else LightBearExtendedColors

    CompositionLocalProvider(LocalBearExtendedColors provides extendedColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = BearShapes,
            typography = BearTypography,
            content = content
        )
    }
}
