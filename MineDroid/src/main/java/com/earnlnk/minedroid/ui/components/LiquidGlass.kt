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

package com.earnlnk.minedroid.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.earnlnk.minedroid.setting.LauncherSettings
import com.earnlnk.minedroid.setting.enums.isLauncherInDarkTheme
import com.earnlnk.minedroid.ui.screens.content.elements.backgroundGlass
import com.earnlnk.minedroid.ui.theme.LiquidGlassSpring
import com.earnlnk.minedroid.ui.theme.LiquidGlassTokens
import com.earnlnk.minedroid.ui.theme.LocalSimplifyGlass

/**
 * Applies an iOS-inspired Liquid Glass surface treatment:
 * - Android 12+ (API 31+): Real GPU backdrop blur (via [backgroundGlass] / Compose [BlurEffect])
 *   plus translucent tinted fill, top specular sheen, and diagonal hairline border.
 * - Android 8.0–11 (API 26–30) or when [LauncherSettings.simplifyGlass] is enabled:
 *   Smooth translucent obsidian fallback with crisp solid hairline border and zero GPU blur cost.
 */
@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(22.dp),
    darkTheme: Boolean = isLauncherInDarkTheme(),
    blurDp: Dp = LiquidGlassTokens.DefaultBlurRadius,
    tint: Color? = null,
    border: BorderStroke? = null,
): Modifier {
    val simplified = LocalSimplifyGlass.current || LauncherSettings.simplifyGlass.state
    val fill = tint ?: when {
        simplified && darkTheme -> LiquidGlassTokens.GlassSurfaceFillSimplifiedDark
        simplified -> LiquidGlassTokens.GlassSurfaceFillSimplifiedLight
        darkTheme -> LiquidGlassTokens.GlassSurfaceFillDark
        else -> LiquidGlassTokens.GlassSurfaceFillLight
    }
    val stroke = border ?: LiquidGlassTokens.hairlineBorder(darkTheme = darkTheme, simplified = simplified)
    val effectiveBlur = if (simplified) 0 else blurDp.value.toInt()

    val base = this
        .clip(shape)
        .background(color = fill, shape = shape)
        .let { mod ->
            if (!simplified && effectiveBlur > 0) {
                mod.backgroundGlass(blur = effectiveBlur, color = fill, enabled = true)
            } else {
                mod
            }
        }
        .let { mod ->
            if (!simplified) {
                mod.drawWithContent {
                    drawContent()
                    // Subtle top specular inner sheen evoking curved glass refraction.
                    val sheenHeight = size.height * 0.48f
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (darkTheme) 0.08f else 0.35f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = sheenHeight.coerceAtLeast(1f)
                        ),
                        blendMode = BlendMode.SrcOver
                    )
                }
            } else {
                mod
            }
        }
        .border(border = stroke, shape = shape)

    return base
}

/**
 * Wraps a decorative backdrop layer with real GPU [BlurEffect] / RenderEffect on Android 12+
 * (API 31+), degrading cleanly to an unblurred layer when simplified glass mode is active or on
 * older Android versions.
 */
@Composable
fun Modifier.liquidGlassBackdropBlur(
    radius: Dp = LiquidGlassTokens.DefaultBlurRadius,
    enabled: Boolean = true,
): Modifier {
    val simplified = LocalSimplifyGlass.current || LauncherSettings.simplifyGlass.state
    if (!enabled || simplified || radius <= 0.dp || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this
    }
    val radiusPx = with(LocalDensity.current) { radius.toPx() }
    return this.graphicsLayer {
        renderEffect = BlurEffect(radiusPx, radiusPx, TileMode.Clamp)
    }
}

/**
 * Spring-animated primary pill button filled with #00FF89 and crisp #001A0E dark ink.
 */
@Composable
fun LiquidGlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentFilled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = LiquidGlassSpring.BouncyFloat,
        label = "liquid_pill_scale"
    )
    val darkTheme = isLauncherInDarkTheme()
    val containerColor = when {
        !enabled && accentFilled -> LiquidGlassTokens.EmeraldAccent.copy(alpha = 0.35f)
        accentFilled -> LiquidGlassTokens.EmeraldAccent
        darkTheme -> LiquidGlassTokens.GlassSurfaceFillDark
        else -> LiquidGlassTokens.GlassSurfaceFillLight
    }
    val contentColor = when {
        accentFilled -> LiquidGlassTokens.OnEmeraldInk
        darkTheme -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurface
    }
    val border = if (accentFilled) {
        BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f))
    } else {
        LiquidGlassTokens.hairlineBorder(darkTheme, LocalSimplifyGlass.current)
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Floating capsule item used inside [LiquidGlassFloatingPillBar] with spring-animated #00FF89
 * active pill highlight and #001A0E dark foreground contrast.
 */
@Composable
fun LiquidGlassNavPillItem(
    selected: Boolean,
    icon: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else if (selected) 1.03f else 1f,
        animationSpec = LiquidGlassSpring.BouncyFloat,
        label = "nav_pill_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) LiquidGlassTokens.EmeraldAccent else Color.Transparent,
        animationSpec = springColorSpec(),
        label = "nav_pill_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) {
            LiquidGlassTokens.OnEmeraldInk
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
        },
        animationSpec = springColorSpec(),
        label = "nav_pill_fg"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = if (label != null) 12.dp else 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = icon,
                contentDescription = contentDescription,
                tint = fgColor
            )
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fgColor
                )
            }
        }
    }
}

private fun springColorSpec() = androidx.compose.animation.core.spring<Color>(
    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
    stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
)

/**
 * Prominent open-source GPL-3.0 §7 unofficial modification notice banner.
 */
@Composable
fun UnofficialForkNoticeCard(
    modifier: Modifier = Modifier,
    onOpenUpstream: (() -> Unit)? = null,
    onOpenPojav: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                border = LiquidGlassTokens.accentHairlineBorder(),
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(LiquidGlassTokens.EmeraldAccent)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "UNOFFICIAL • GPL-3.0",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LiquidGlassTokens.OnEmeraldInk
                )
            }
            Text(
                text = "MineDroid Modification Notice",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = "MineDroid is an independent, unofficial open-source fork based on ZalithLauncher2 and PojavLauncher. " +
                "It is not affiliated with, endorsed by, or sponsored by Mojang AB, Microsoft Corporation, ZalithLauncher, or PojavLauncher. " +
                "Modified and redistributed under GNU GPL-3.0 §7 with upstream copyright notices preserved.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (onOpenUpstream != null || onOpenPojav != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onOpenUpstream != null) {
                    LiquidGlassPillButton(
                        onClick = onOpenUpstream,
                        accentFilled = false,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ZalithLauncher2",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                if (onOpenPojav != null) {
                    LiquidGlassPillButton(
                        onClick = onOpenPojav,
                        accentFilled = false,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "PojavLauncher",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}
