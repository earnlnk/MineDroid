/*
 * MineDroid
 * Copyright (C) 2026 MineDroid contributors
 *
 * Based on Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.earnlnk.minedroid.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Design tokens for MineDroid's iOS-inspired Liquid Glass aesthetic on AMOLED black.
 */
object LiquidGlassTokens {
    /** Primary neon emerald accent: rgb(0, 255, 137). */
    val EmeraldAccent = Color(0xFF00FF89)

    /** High-contrast dark ink used on filled #00FF89 buttons and active pills. */
    val OnEmeraldInk = Color(0xFF001A0E)

    /** Secondary muted mint container tint. */
    val EmeraldContainerDark = Color(0xFF003B21)
    val OnEmeraldContainerDark = Color(0xFF7DFFC2)

    /** Pure AMOLED black base surface. */
    val AmoledBlack = Color(0xFF000000)

    /** Deep tinted obsidian glass surfaces. */
    val GlassObsidianLow = Color(0xFF070C09)
    val GlassObsidian = Color(0xFF0C1410)
    val GlassObsidianHigh = Color(0xFF121E18)
    val GlassObsidianHighest = Color(0xFF192820)

    /** Translucent overlays for real-blur and fallback glass panels. */
    val GlassSurfaceFillDark = Color(0x9E0A120E)
    val GlassSurfaceFillSimplifiedDark = Color(0xEB0A110D)
    val GlassSurfaceFillLight = Color(0xA8F4FBF7)
    val GlassSurfaceFillSimplifiedLight = Color(0xECF3FAF6)

    /** Specular hairline border stroke width. */
    val HairlineWidth = 0.8.dp

    /** Default Liquid Glass backdrop blur radius (dp) on Android 12+ (API 31+). */
    val DefaultBlurRadius = 18.dp

    /**
     * Specular diagonal hairline gradient evoking refracted light along a glass bevel.
     */
    fun specularBorderBrush(darkTheme: Boolean = true): Brush {
        return if (darkTheme) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.30f),
                    EmeraldAccent.copy(alpha = 0.24f),
                    Color.White.copy(alpha = 0.06f),
                    EmeraldAccent.copy(alpha = 0.14f),
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f),
                    Color(0xFF00B862).copy(alpha = 0.26f),
                    Color.Black.copy(alpha = 0.08f),
                )
            )
        }
    }

    /**
     * Subtle hairline border for cards, pills, and floating navigation containers.
     */
    fun hairlineBorder(darkTheme: Boolean = true, simplified: Boolean = false): BorderStroke {
        if (simplified) {
            val solid = if (darkTheme) {
                Color.White.copy(alpha = 0.12f)
            } else {
                Color.Black.copy(alpha = 0.12f)
            }
            return BorderStroke(HairlineWidth, solid)
        }
        return BorderStroke(HairlineWidth, specularBorderBrush(darkTheme))
    }

    /**
     * Active emerald glow hairline border for selected pills or primary glass cards.
     */
    fun accentHairlineBorder(): BorderStroke = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                EmeraldAccent.copy(alpha = 0.85f),
                Color.White.copy(alpha = 0.45f),
                EmeraldAccent.copy(alpha = 0.40f),
            )
        )
    )
}

/**
 * Spring physics presets matching fluid Liquid Glass motion.
 */
object LiquidGlassSpring {
    val SnappyFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
    val BouncyFloat = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = Spring.StiffnessMediumLow
    )
    val GentleFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
    )
}

/**
 * When true, GPU backdrop blur and specular multi-pass highlights are replaced by lightweight
 * translucent fills and solid hairline borders for low-end devices.
 */
val LocalSimplifyGlass = compositionLocalOf { false }

/**
 * AMOLED dark color scheme anchored on #00FF89 with #001A0E ink on filled accent controls.
 */
val LiquidEmeraldDarkColorScheme: ColorScheme = darkColorScheme(
    primary = LiquidGlassTokens.EmeraldAccent,
    onPrimary = LiquidGlassTokens.OnEmeraldInk,
    primaryContainer = LiquidGlassTokens.EmeraldContainerDark,
    onPrimaryContainer = LiquidGlassTokens.OnEmeraldContainerDark,
    secondary = Color(0xFF8BE5B8),
    onSecondary = Color(0xFF002112),
    secondaryContainer = Color(0xFF163325),
    onSecondaryContainer = Color(0xFFBCEFD5),
    tertiary = Color(0xFF66F0DF),
    onTertiary = Color(0xFF00201C),
    tertiaryContainer = Color(0xFF003833),
    onTertiaryContainer = Color(0xFFA0FFF3),
    error = Color(0xFFFF6E73),
    onError = Color(0xFF2B0004),
    errorContainer = Color(0xFF520A12),
    onErrorContainer = Color(0xFFFFDAD9),
    background = LiquidGlassTokens.AmoledBlack,
    onBackground = Color(0xFFEAF7F0),
    surface = LiquidGlassTokens.AmoledBlack,
    onSurface = Color(0xFFEAF7F0),
    surfaceVariant = Color(0xFF121C16),
    onSurfaceVariant = Color(0xFFA3B8AD),
    outline = Color(0xFF2F4539),
    outlineVariant = Color(0xFF1A2820),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFEAF7F0),
    inverseOnSurface = Color(0xFF07110C),
    inversePrimary = Color(0xFF007A41),
    surfaceDim = LiquidGlassTokens.AmoledBlack,
    surfaceBright = Color(0xFF1E2D25),
    surfaceContainerLowest = LiquidGlassTokens.AmoledBlack,
    surfaceContainerLow = LiquidGlassTokens.GlassObsidianLow,
    surfaceContainer = LiquidGlassTokens.GlassObsidian,
    surfaceContainerHigh = LiquidGlassTokens.GlassObsidianHigh,
    surfaceContainerHighest = LiquidGlassTokens.GlassObsidianHighest,
)

/**
 * Complementary crisp light scheme keeping high contrast on emerald-accented controls.
 */
val LiquidEmeraldLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF007A42),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = LiquidGlassTokens.EmeraldAccent,
    onPrimaryContainer = LiquidGlassTokens.OnEmeraldInk,
    secondary = Color(0xFF2E6B4E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC5F2DB),
    onSecondaryContainer = LiquidGlassTokens.OnEmeraldInk,
    tertiary = Color(0xFF006B61),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB3F7EE),
    onTertiaryContainer = Color(0xFF00201C),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF4FBF7),
    onBackground = Color(0xFF09150F),
    surface = Color(0xFFF4FBF7),
    onSurface = Color(0xFF09150F),
    surfaceVariant = Color(0xFFDCEBE2),
    onSurfaceVariant = Color(0xFF3E5247),
    outline = Color(0xFF6B8175),
    outlineVariant = Color(0xFFBED2C6),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF18241E),
    inverseOnSurface = Color(0xFFEAF7F0),
    inversePrimary = LiquidGlassTokens.EmeraldAccent,
    surfaceDim = Color(0xFFD2E2D9),
    surfaceBright = Color(0xFFF8FEFA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF7F2),
    surfaceContainer = Color(0xFFE6F1EB),
    surfaceContainerHigh = Color(0xFFDEEBE4),
    surfaceContainerHighest = Color(0xFFD6E5DD),
)
