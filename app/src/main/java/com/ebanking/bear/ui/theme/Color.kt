// File: app/src/main/java/com/ebanking/bear/ui/theme/Color.kt
package com.ebanking.bear.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Palette — Espresso Brown, Honey Amber, Warm Cream
val BearEspressoPrimaryLight = Color(0xFF5A321F)
val BearOnPrimaryLight = Color(0xFFFFFFFF)
val BearPrimaryContainerLight = Color(0xFFF6D9C6)
val BearOnPrimaryContainerLight = Color(0xFF2B1308)

val BearHoneySecondaryLight = Color(0xFFB57211)
val BearOnSecondaryLight = Color(0xFFFFFFFF)
val BearSecondaryContainerLight = Color(0xFFFFE1B3)
val BearOnSecondaryContainerLight = Color(0xFF331D00)

val BearCaramelTertiaryLight = Color(0xFF6B5B3E)
val BearOnTertiaryLight = Color(0xFFFFFFFF)
val BearTertiaryContainerLight = Color(0xFFF4DFB9)
val BearOnTertiaryContainerLight = Color(0xFF241A04)

val BearErrorLight = Color(0xFFB3261E)
val BearOnErrorLight = Color(0xFFFFFFFF)
val BearErrorContainerLight = Color(0xFFF9DEDC)
val BearOnErrorContainerLight = Color(0xFF410E0B)

val BearBackgroundLight = Color(0xFFFFF9F2)
val BearOnBackgroundLight = Color(0xFF221A15)
val BearSurfaceLight = Color(0xFFFFF9F2)
val BearOnSurfaceLight = Color(0xFF221A15)
val BearSurfaceVariantLight = Color(0xFFF1E3D6)
val BearOnSurfaceVariantLight = Color(0xFF52443B)
val BearOutlineLight = Color(0xFF847469)
val BearOutlineVariantLight = Color(0xFFD8C6B7)

val BearSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val BearSurfaceContainerLowLight = Color(0xFFFBF2E8)
val BearSurfaceContainerLight = Color(0xFFF5EADF)
val BearSurfaceContainerHighLight = Color(0xFFEEE0D2)
val BearSurfaceContainerHighestLight = Color(0xFFE7D7C7)

// Dark Palette — Deep Cocoa, Warm Honey Gold, Caramel Sand
val BearEspressoPrimaryDark = Color(0xFFF2BE97)
val BearOnPrimaryDark = Color(0xFF462110)
val BearPrimaryContainerDark = Color(0xFF623823)
val BearOnPrimaryContainerDark = Color(0xFFFFDFC8)

val BearHoneySecondaryDark = Color(0xFFF6BE64)
val BearOnSecondaryDark = Color(0xFF432900)
val BearSecondaryContainerDark = Color(0xFF623E00)
val BearOnSecondaryContainerDark = Color(0xFFFFE1B3)

val BearCaramelTertiaryDark = Color(0xFFD7C39F)
val BearOnTertiaryDark = Color(0xFF3A2F15)
val BearTertiaryContainerDark = Color(0xFF524429)
val BearOnTertiaryContainerDark = Color(0xFFF4DFB9)

val BearErrorDark = Color(0xFFFFB4AB)
val BearOnErrorDark = Color(0xFF690005)
val BearErrorContainerDark = Color(0xFF93000A)
val BearOnErrorContainerDark = Color(0xFFFFDAD6)

val BearBackgroundDark = Color(0xFF18110E)
val BearOnBackgroundDark = Color(0xFFF3E6DC)
val BearSurfaceDark = Color(0xFF18110E)
val BearOnSurfaceDark = Color(0xFFF3E6DC)
val BearSurfaceVariantDark = Color(0xFF3E3028)
val BearOnSurfaceVariantDark = Color(0xFFD4C2B5)
val BearOutlineDark = Color(0xFF9E8D81)
val BearOutlineVariantDark = Color(0xFF51433A)

val BearSurfaceContainerLowestDark = Color(0xFF120C09)
val BearSurfaceContainerLowDark = Color(0xFF211814)
val BearSurfaceContainerDark = Color(0xFF291E19)
val BearSurfaceContainerHighDark = Color(0xFF332620)
val BearSurfaceContainerHighestDark = Color(0xFF3F3029)

@Immutable
data class BearExtendedColors(
    val incomingAmount: Color,
    val incomingContainer: Color,
    val outgoingAmount: Color,
    val outgoingContainer: Color,
    val debitCardStart: Color,
    val debitCardEnd: Color,
    val debitCardGold: Color,
    val debitCardTextPrimary: Color,
    val debitCardTextSecondary: Color,
    val verifiedBadge: Color,
    val verifiedContainer: Color
)

val LightBearExtendedColors = BearExtendedColors(
    incomingAmount = Color(0xFF187A48),
    incomingContainer = Color(0xFFD9F5E5),
    outgoingAmount = Color(0xFFB3261E),
    outgoingContainer = Color(0xFFFCE4E2),
    debitCardStart = Color(0xFF3C2217),
    debitCardEnd = Color(0xFF1F110C),
    debitCardGold = Color(0xFFF3B753),
    debitCardTextPrimary = Color(0xFFFFF6EB),
    debitCardTextSecondary = Color(0xFFE0C8B5),
    verifiedBadge = Color(0xFF187A48),
    verifiedContainer = Color(0xFFDCF6E7)
)

val DarkBearExtendedColors = BearExtendedColors(
    incomingAmount = Color(0xFF6FE0A4),
    incomingContainer = Color(0xFF143C27),
    outgoingAmount = Color(0xFFFF8F85),
    outgoingContainer = Color(0xFF4B1815),
    debitCardStart = Color(0xFF45271A),
    debitCardEnd = Color(0xFF22130D),
    debitCardGold = Color(0xFFF7C369),
    debitCardTextPrimary = Color(0xFFFFF6EB),
    debitCardTextSecondary = Color(0xFFDDC3AE),
    verifiedBadge = Color(0xFF6FE0A4),
    verifiedContainer = Color(0xFF173D29)
)

val LocalBearExtendedColors = staticCompositionLocalOf { LightBearExtendedColors }
