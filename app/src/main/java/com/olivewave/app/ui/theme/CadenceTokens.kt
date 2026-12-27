package com.olivewave.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Cadence design tokens, from the Stitch design system
 * (cadence_design_system.md) with the accent swapped to OliveWave's brand
 * lime/olive. Surfaces are iOS tonal neutrals; the OliveWave accent is
 * reserved for active playback, primary actions and links.
 *
 * These live beside the Material scheme instead of replacing it: the M3
 * ColorScheme is built from these values in Md3SchemeBuilder, so every screen
 * that reads MaterialTheme gets Cadence for free.
 */
object CadenceColors {

    // Dark (primary listening environment)
    val DarkBackground = Color(0xFF0A0A0C)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkSurfaceElevated = Color(0xFF2C2C2E)
    val DarkOnBackground = Color(0xFFF5F5F7)
    val DarkOnSurface = Color(0xFFF5F5F7)
    val DarkOnSurfaceSecondary = Color(0xFFAEAEB2)
    val DarkOnSurfaceMuted = Color(0xFF8E8E93)
    val DarkPrimary = Color(0xFFC9FB00)
    val DarkOnPrimary = Color(0xFF012226)
    val DarkPrimaryContainer = Color(0xFF2E3B00)
    val DarkOnPrimaryContainer = Color(0xFFD6FF38)
    val DarkDivider = Color(0xFF38383A)
    val DarkDisabled = Color(0xFF48484A)
    val DarkOnDisabled = Color(0xFFB6B6B9)
    val DarkSuccess = Color(0xFF30D158)
    val DarkOnSuccess = Color(0xFF002109)
    val DarkWarning = Color(0xFFFFD60A)
    val DarkOnWarning = Color(0xFF241D00)
    val DarkError = Color(0xFFFF453A)
    val DarkOnError = Color(0xFF3D0002)

    // Light
    val LightBackground = Color(0xFFFFFFFF)
    val LightSurface = Color(0xFFF2F2F7)
    val LightSurfaceElevated = Color(0xFFE5E5EA)
    val LightOnBackground = Color(0xFF1C1C1E)
    val LightOnSurface = Color(0xFF1C1C1E)
    val LightOnSurfaceSecondary = Color(0xFF636366)
    val LightOnSurfaceMuted = Color(0xFF6E6E73)
    val LightPrimary = Color(0xFF486300)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFE0FE5B)
    val LightOnPrimaryContainer = Color(0xFF012226)
    val LightDivider = Color(0xFFD1D1D6)
    val LightDisabled = Color(0xFFC7C7CC)
    val LightOnDisabled = Color(0xFF48484A)
    val LightSuccess = Color(0xFF248A3D)
    val LightOnSuccess = Color(0xFF0A0A0A)
    val LightWarning = Color(0xFFB25000)
    val LightOnWarning = Color(0xFFFFFFFF)
    val LightError = Color(0xFFD70015)
    val LightOnError = Color(0xFFFFFFFF)
}

/** 4 dp base grid: 4, 8, 12, 16, 20, 24, 32, 40, 48. */
object CadenceSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Base = 16.dp
    val Lg = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp
    val Xxxl = 40.dp
    val Xxxxl = 48.dp
}

/** Restrained radii: artwork 8/12, buttons & inputs 12, sheets 24, pills full. */
object CadenceRadii {
    val Sm = RoundedCornerShape(8.dp)
    val Default = RoundedCornerShape(12.dp)
    val Lg = RoundedCornerShape(16.dp)
    val Xl = RoundedCornerShape(20.dp)
    val Xxl = RoundedCornerShape(24.dp)
    val Full = RoundedCornerShape(percent = 50)
}

/** Type sizes straight from the Cadence scale, for places that need one off-scale style. */
object CadenceType {
    val DisplayLgMobile = 28.sp
    val HeadingLgMobile = 22.sp
    val HeadingMd = 20.sp
    val SubheadingMd = 16.sp
    val BodyLg = 16.sp
    val BodyMd = 14.sp
    val BodySm = 13.sp
    val CaptionSm = 12.sp
    val MetadataSm = 12.sp
    val LabelLg = 14.sp
    val LabelMd = 12.sp
    val LabelSm = 12.sp
}

/** Motion tokens: crisp feedback, softer surfaces. */
object CadenceMotion {
    const val StateChangeMs = 100
    const val SurfaceEnterMs = 250
    const val SurfaceExitMs = 150
    const val ArtworkCrossfadeMs = 300
}
