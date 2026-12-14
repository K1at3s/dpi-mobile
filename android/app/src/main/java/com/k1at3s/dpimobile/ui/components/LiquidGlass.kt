package com.k1at3s.dpimobile.ui.components

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.DpOffset
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.util.PerfTier
import com.k1at3s.dpimobile.ui.theme.DpiMobileThemeTokens

val LocalBottomChromePadding = compositionLocalOf { 100.dp }
val LocalTopOverlayPadding = compositionLocalOf { 0.dp }
val LocalGlassBackdropLayer = compositionLocalOf<LayerBackdrop?> { null }
val LocalCanvasGlassBackdropLayer = compositionLocalOf<LayerBackdrop?> { null }
val LocalGlassLightAngle = compositionLocalOf<State<Float>> { mutableFloatStateOf(45f) }
val LocalReduceTransparency = compositionLocalOf { false }
val LocalIncreaseContrast = compositionLocalOf { false }
val LocalReduceMotion = compositionLocalOf { false }
val LocalGlassMode = compositionLocalOf { GlassMode.SOFT }

/**
 * Device rendering-cost tier (see DevicePerformance). LOW/MID devices render
 * cheaper glass variants instead of the full backdrop-blur + lens stack.
 */
val LocalPerfTier = compositionLocalOf { PerfTier.HIGH }

/**
 * The two Liquid Glass variants defined by the Apple HIG. `regular` blurs the backdrop and
 * adjusts its luminosity for legibility; `clear` stays highly translucent for media-rich
 * backgrounds and only takes a dimming layer when the content behind it is bright.
 */
private enum class GlassVariant { REGULAR, CLEAR }

private fun GlassMode.glassVariant(): GlassVariant =
    if (this == GlassMode.LIQUID) GlassVariant.CLEAR else GlassVariant.REGULAR

object DpiMobileMotion {
    val tabLensSpring = spring<Dp>(dampingRatio = 0.78f, stiffness = 360f)
    val pressSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 800f)
    val toggleSpring = spring<Float>(dampingRatio = 0.78f, stiffness = 620f)
    val popupSpring = spring<IntOffset>(dampingRatio = 0.82f, stiffness = 340f)
}

/*
 * Backdrop blur + lens refraction are rendered by the vendored Kyant
 * Backdrop library (com.kyant.backdrop, Apache-2.0, see
 * com/kyant/backdrop/LICENSE.txt): Modifier.liquidGlass feeds it a shared
 * LayerBackdrop plus blur / saturation / lens effects, replacing the
 * previous hand-rolled RenderEffect + AGSL lens passes.
 */

fun Modifier.springPress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f,
): Modifier = composed {
    if (LocalReduceMotion.current) return@composed this
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = DpiMobileMotion.pressSpring,
        label = "springPressScale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Liquid Glass material strictly for the floating functional chrome layer:
 * floating tab bar, floating live-tunnel accessory pill, top reconnect banner,
 * floating circular toolbar buttons, and floating snackbars.
 *
 * Never apply to content cards, backgrounds, or list rows.
 */
fun Modifier.liquidGlass(
    shape: Shape = CircleShape,
    elevated: Boolean = true,
    rimTint: Color? = null,
    fillTint: Color? = null,
    preferRegularVariant: Boolean = false,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    exportedBackdrop: LayerBackdrop? = null,
): Modifier = composed {
    val palette = DpiMobileThemeTokens.palette
    val reduceTransparency = LocalReduceTransparency.current
    val increaseContrast = LocalIncreaseContrast.current
    val glassMode = LocalGlassMode.current

    if (reduceTransparency) {
        val solidFill = if (palette.isDark) Color(0xEB1C1C1E) else Color(0xF2FFFFFF)
        val borderColor = if (increaseContrast) palette.borderStrong else palette.border
        return@composed this
            .then(if (layerBlock != null) Modifier.graphicsLayer(layerBlock) else Modifier)
            .clip(shape)
            .background(solidFill)
            .border(width = 1.dp, color = borderColor, shape = shape)
    }

    val backdrop = LocalGlassBackdropLayer.current ?: LocalCanvasGlassBackdropLayer.current
    val lightAngleState = LocalGlassLightAngle.current
    val density = LocalDensity.current
    val perfTier = LocalPerfTier.current
    // LOW tier never pays for backdrop capture/blur: the translucent fill below
    // replaces it at near-zero GPU cost. Rendering uses the vendored Kyant
    // Backdrop library (com.kyant.backdrop, Apache-2.0): shared LayerBackdrop
    // capture plus vibrancy / blur / SDF lens refraction with chromatic
    // dispersion, directional specular bevel highlight, and unclipped floating
    // shadow.
    val useRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        backdrop != null &&
        perfTier != PerfTier.LOW
    val variant = if (preferRegularVariant) GlassVariant.REGULAR else glassMode.glassVariant()
    val isFrosted = variant == GlassVariant.REGULAR && glassMode == GlassMode.FROSTED
    val isClearLiquid = variant == GlassVariant.CLEAR

    // Crisp iOS 26 Liquid Glass keeps blur light (2.5dp Clear / 5dp Regular) so
    // the refracted edges of cards, text, and icons stay visibly bent instead
    // of smeared into opaque fog. FROSTED preserves the classic frosted acrylic.
    val baseBlurDp = when {
        isFrosted -> 16.dp
        isClearLiquid -> 2.5.dp
        else -> 5.dp
    }
    val blurDp = baseBlurDp * when (perfTier) {
        PerfTier.HIGH -> 1f
        PerfTier.MID -> 0.65f
        PerfTier.LOW -> 0f
    }
    val blurRadiusPx = remember(density, blurDp) {
        with(density) { blurDp.toPx() }
    }
    // Lens refraction is HIGH tier only (and gated on API 33+ inside Lens.kt).
    // Tighter bevel band (14dp) with stronger optical displacement (26-34dp) +
    // depthEffect + subtle corner/edge chromatic dispersion produces the
    // unmistakable curved crystal rim of iOS 26 / Kyant Backdrop / QWEA0.
    val useLens = perfTier == PerfTier.HIGH && shape is CornerBasedShape && !isFrosted

    if (useRealBlur && backdrop != null) {
        val isDark = palette.isDark
        val refractionHeightPx = remember(density) { with(density) { 14.dp.toPx() } }
        val refractionAmountPx = remember(density, isClearLiquid) {
            with(density) { (if (isClearLiquid) 34.dp else 26.dp).toPx() }
        }
        val dispersionIntensity = if (isClearLiquid) 0.85f else 0.45f

        val surfaceBaseColor = when {
            isDark && isFrosted -> Color(0xFF1A1A20).copy(alpha = 0.46f)
            isDark && isClearLiquid -> Color(0xFF101014).copy(alpha = 0.16f)
            isDark -> Color(0xFF141418).copy(alpha = 0.28f)
            isFrosted -> Color(0xFFFAFAFC).copy(alpha = 0.60f)
            isClearLiquid -> Color.White.copy(alpha = 0.22f)
            else -> Color(0xFFFAFAFC).copy(alpha = 0.38f)
        }
        val surfaceSheenBrush = remember(isDark, isFrosted, isClearLiquid) {
            if (isFrosted) {
                Brush.verticalGradient(
                    0.00f to Color.White.copy(alpha = if (isDark) 0.05f else 0.14f),
                    0.35f to Color.Transparent,
                    1.00f to Color.Transparent,
                )
            } else if (isDark) {
                Brush.verticalGradient(
                    0.00f to Color.White.copy(alpha = if (isClearLiquid) 0.09f else 0.07f),
                    0.28f to Color.Transparent,
                    0.82f to Color.Transparent,
                    1.00f to Color.White.copy(alpha = if (isClearLiquid) 0.035f else 0.025f),
                )
            } else {
                Brush.verticalGradient(
                    0.00f to Color.White.copy(alpha = if (isClearLiquid) 0.26f else 0.20f),
                    0.34f to Color.Transparent,
                    0.86f to Color.Transparent,
                    1.00f to Color(0xFF1E293B).copy(alpha = 0.03f),
                )
            }
        }

        val dropShadow = remember(isDark, elevated) {
            if (!elevated) {
                null
            } else if (isDark) {
                Shadow(
                    radius = 22.dp,
                    offset = DpOffset(0.dp, 6.dp),
                    color = Color.Black.copy(alpha = 0.44f),
                )
            } else {
                Shadow(
                    radius = 20.dp,
                    offset = DpOffset(0.dp, 5.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.14f),
                )
            }
        }
        val innerRimShadow = remember(isDark, isFrosted, isClearLiquid) {
            if (isFrosted) {
                null
            } else if (isDark) {
                InnerShadow(
                    radius = 4.dp,
                    offset = DpOffset(0.dp, 1.dp),
                    color = Color.White.copy(alpha = if (isClearLiquid) 0.14f else 0.10f),
                    blendMode = BlendMode.Plus,
                )
            } else {
                InnerShadow(
                    radius = 3.5.dp,
                    offset = DpOffset(0.dp, 1.dp),
                    color = Color.White.copy(alpha = if (isClearLiquid) 0.52f else 0.44f),
                )
            }
        }

        val contrastModifier = if (increaseContrast) {
            Modifier.border(width = 1.dp, color = palette.borderStrong, shape = shape)
        } else {
            Modifier
        }

        // Do NOT apply .clip(shape) before drawBackdrop: DrawBackdropNode
        // clips its own backdrop & surface to shape, while ShadowElement draws
        // the floating drop shadow outside the shape bounds.
        return@composed this
            .then(
                Modifier.drawBackdrop(
                    backdrop = backdrop,
                    shape = { shape },
                    effects = {
                        if (isFrosted) {
                            vibrancy()
                        } else {
                            colorControls(
                                brightness = if (isDark) {
                                    if (isClearLiquid) 0.03f else 0.02f
                                } else {
                                    if (isClearLiquid) 0.01f else 0.0f
                                },
                                contrast = if (isClearLiquid) 1.07f else 1.04f,
                                saturation = if (isClearLiquid) 1.68f else 1.55f,
                            )
                        }
                        blur(blurRadiusPx)
                        if (useLens) {
                            lens(
                                refractionHeight = refractionHeightPx,
                                refractionAmount = refractionAmountPx,
                                depthEffect = true,
                                chromaticAberration = true,
                                dispersionIntensity = dispersionIntensity,
                            )
                        }
                    },
                    highlight = {
                        liquidGlassHighlight(
                            isDark = isDark,
                            isFrosted = isFrosted,
                            isClear = isClearLiquid,
                            angle = lightAngleState.value,
                            rimTint = rimTint,
                        )
                    },
                    shadow = { dropShadow },
                    innerShadow = { innerRimShadow },
                    layerBlock = layerBlock,
                    exportedBackdrop = exportedBackdrop,
                    onDrawSurface = {
                        if (fillTint != null) {
                            drawRect(fillTint, blendMode = BlendMode.Hue)
                            drawRect(fillTint.copy(alpha = 0.65f))
                        } else {
                            drawRect(surfaceBaseColor)
                            drawRect(brush = surfaceSheenBrush)
                        }
                    },
                )
            )
            .then(contrastModifier)
    }

    val rawFill = fillTint ?: if (elevated) palette.glassFillElevated else palette.glassFill
    // Surface alpha follows the upstream demo (~40% container colour): with a
    // real blurred/refracted backdrop behind it, more fill only washes the
    // glass out to flat white/black. Explicit tint callers keep palette alpha.
    val modeFillBoost = when (variant) {
        GlassVariant.CLEAR -> -0.12f
        GlassVariant.REGULAR -> if (glassMode == GlassMode.FROSTED) 0.18f else 0.06f
    }
    val blurAttenuation = if (useRealBlur || fillTint != null) 0f else 0.30f
    val baseFill = if (fillTint != null) {
        rawFill.copy(
            alpha = (rawFill.alpha + modeFillBoost + blurAttenuation).coerceIn(0.05f, 0.94f),
        )
    } else {
        val targetAlpha = when (variant) {
            GlassVariant.CLEAR -> 0.30f
            GlassVariant.REGULAR -> if (glassMode == GlassMode.FROSTED) 0.55f else 0.40f
        }
        rawFill.copy(
            alpha = (targetAlpha + if (useRealBlur) 0f else 0.25f).coerceIn(0.05f, 0.94f),
        )
    }
    val topFill = baseFill.copy(
        alpha = (baseFill.alpha * if (palette.isDark) 1.02f else 1.03f).coerceAtMost(0.92f),
    )
    val bottomFill = baseFill.copy(
        alpha = (baseFill.alpha * if (palette.isDark) 0.88f else 0.93f).coerceAtLeast(0.08f),
    )
    val bodyBrush = remember(topFill, bottomFill) {
        Brush.verticalGradient(colors = listOf(topFill, bottomFill))
    }

    // One soft inner light along the lit edge. iOS chrome is matte: its brightness lives in a
    // hairline rim, not in a wide gloss or a diagonal catchlight. Kept faint now that the
    // library's specular Highlight draws the real rim (below).
    val (edgeLightTopAlpha, edgeLightBottomAlpha) = when (variant) {
        GlassVariant.REGULAR -> if (palette.isDark) 0.05f to 0.02f else 0.10f to 0.02f
        GlassVariant.CLEAR -> if (palette.isDark) 0.07f to 0.02f else 0.14f to 0.02f
    }
    val edgeLightBrush = remember(edgeLightTopAlpha, edgeLightBottomAlpha) {
        Brush.verticalGradient(
            0.00f to Color.White.copy(alpha = edgeLightTopAlpha),
            0.10f to Color.White.copy(alpha = edgeLightTopAlpha * 0.35f),
            0.26f to Color.Transparent,
            0.84f to Color.Transparent,
            1.00f to Color.White.copy(alpha = edgeLightBottomAlpha),
        )
    }

    // Bottom edge shade: in light theme this is what separates the capsule from a white canvas
    // (a soft slate gradient hugging the lower rim); in dark theme it is a faint bounce shadow.
    val bottomShadeAlpha = when (variant) {
        GlassVariant.REGULAR -> if (palette.isDark) 0.03f else 0.05f
        GlassVariant.CLEAR -> if (palette.isDark) 0.04f else 0.05f
    }
    val bottomShadeBrush = remember(bottomShadeAlpha) {
        Brush.verticalGradient(
            0.78f to Color.Transparent,
            1.00f to Color.Black.copy(alpha = bottomShadeAlpha),
        )
    }

    val rimTop = if (rimTint != null) {
        lerp(
            palette.glassRimTop,
            rimTint.copy(alpha = if (palette.isDark) 0.30f else 0.30f),
            0.32f,
        )
    } else {
        palette.glassRimTop
    }
    val rimSide = if (rimTint != null) {
        lerp(
            palette.glassRimSide,
            rimTint.copy(alpha = if (palette.isDark) 0.10f else 0.10f),
            0.30f,
        )
    } else {
        palette.glassRimSide
    }
    val rimBottom = if (rimTint != null) {
        lerp(
            palette.glassRimBottom,
            rimTint.copy(alpha = if (palette.isDark) 0.16f else 0.14f),
            0.30f,
        )
    } else {
        palette.glassRimBottom
    }

    // Apple iOS 26 Liquid Glass catchlight rim: bright top specular, refractive middle, bottom bounce.
    val rimBrush = remember(rimTop, rimSide, rimBottom) {
        Brush.verticalGradient(
            0.00f to rimTop,
            0.38f to rimSide,
            0.74f to rimSide,
            1.00f to rimBottom,
        )
    }

    val neutralShadow = remember(palette.isDark) {
        Color.Black.copy(alpha = if (palette.isDark) 0.40f else 0.14f)
    }

    val shadowModifier = if (elevated) {
        Modifier.shadow(
            elevation = if (palette.isDark) 12.dp else 10.dp,
            shape = shape,
            clip = false,
            ambientColor = neutralShadow,
            spotColor = neutralShadow,
        )
    } else {
        Modifier
    }

    val borderModifier = if (increaseContrast) {
        Modifier.border(width = 1.dp, color = palette.borderStrong, shape = shape)
    } else {
        Modifier.border(
            width = if (palette.isDark) 0.75.dp else 1.dp,
            brush = rimBrush,
            shape = shape,
        )
    }

    // Fallback path (LOW tier / no backdrop): plain translucent fill with our
    // gradient film, border and elevation shadow. The real Kyant glass above
    // returns earlier and never reaches this.
    this
        .then(if (layerBlock != null) Modifier.graphicsLayer(layerBlock) else Modifier)
        .then(shadowModifier)
        .clip(shape)
        .drawBehind {
            drawRect(brush = bodyBrush)
            drawRect(brush = edgeLightBrush)
            drawRect(brush = bottomShadeBrush)
        }
        .then(borderModifier)
}

internal fun liquidGlassHighlight(
    isDark: Boolean,
    isFrosted: Boolean,
    isClear: Boolean,
    angle: Float,
    rimTint: Color? = null,
    alpha: Float = 1f,
): Highlight {
    val width = if (isFrosted) 0.8.dp else 1.15.dp
    val blurRadius = if (isFrosted) 0.35.dp else 0.45.dp
    val style = if (isDark) {
        val basePrimary = Color.White.copy(alpha = if (isFrosted) 0.40f else if (isClear) 0.82f else 0.72f)
        val baseSecondary = Color.White.copy(alpha = if (isFrosted) 0.20f else if (isClear) 0.46f else 0.38f)
        val baseAmbient = Color.White.copy(alpha = if (isFrosted) 0.08f else 0.13f)
        val primary = if (rimTint != null) lerp(basePrimary, rimTint.copy(alpha = basePrimary.alpha), 0.30f) else basePrimary
        val secondary = if (rimTint != null) lerp(baseSecondary, rimTint.copy(alpha = baseSecondary.alpha), 0.28f) else baseSecondary
        HighlightStyle.LiquidGlass(
            primaryColor = primary,
            secondaryColor = secondary,
            ambientColor = baseAmbient,
            fallbackColor = Color.White.copy(alpha = 0.34f),
            blendMode = BlendMode.Plus,
            angle = angle,
            falloff = if (isFrosted) 1.4f else 1.85f,
        )
    } else {
        val slate = Color(0xFF2E4059)
        val primary = Color.White.copy(alpha = if (isFrosted) 0.80f else 0.96f)
        val baseSecondary = slate.copy(alpha = if (isFrosted) 0.16f else 0.24f)
        val secondary = if (rimTint != null) lerp(baseSecondary, rimTint.copy(alpha = baseSecondary.alpha), 0.28f) else baseSecondary
        val ambient = slate.copy(alpha = if (isFrosted) 0.09f else 0.11f)
        HighlightStyle.LiquidGlass(
            primaryColor = primary,
            secondaryColor = secondary,
            ambientColor = ambient,
            fallbackColor = slate.copy(alpha = 0.18f),
            blendMode = DrawScope.DefaultBlendMode,
            angle = angle,
            falloff = if (isFrosted) 1.4f else 1.70f,
        )
    }
    return Highlight(
        width = width,
        blurRadius = blurRadius,
        alpha = alpha.coerceIn(0f, 1f),
        style = style,
    )
}

@Composable
fun FloatingGlassIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    badgeColor: Color? = null,
    enabled: Boolean = true,
    icon: @Composable BoxScope.() -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.93f else 1f,
        animationSpec = DpiMobileMotion.pressSpring,
        label = "floatingGlassButtonScale",
    )
    val touchTarget = if (size >= 44.dp) size else 44.dp

    Box(
        modifier = modifier
            .size(touchTarget)
            .alpha(if (enabled) 1f else 0.42f)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidGlass(
                        shape = CircleShape,
                        elevated = true,
                        layerBlock = {
                            scaleX = pressScale
                            scaleY = pressScale
                        },
                    ),
                contentAlignment = Alignment.Center,
                content = icon,
            )

            if (badgeColor != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                        .size(7.dp)
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        }
                        .clip(CircleShape)
                        .background(badgeColor)
                        .border(
                            width = 1.dp,
                            color = palette.canvas,
                            shape = CircleShape,
                        ),
                )
            }
        }
    }
}

/**
 * Very low-frequency colour wash behind the content layer so the glass chrome always has
 * something chromatic to refract, even over otherwise flat canvas areas.
 */
fun Modifier.ambientCanvasBackground(): Modifier = composed {
    val palette = DpiMobileThemeTokens.palette
    // A soft four-point mesh instead of two giant corner washes. The extra variation near the
    // bottom edge is what the floating tab bar gets to blur and refract; without it the glass
    // sits on a nearly flat colour and reads as a plain translucent rectangle.
    // In light theme the backdrop must carry real colour at tab-bar scale, otherwise there is
    // nothing for the glass to blur/refract and a white translucent bar vanishes on white.
    // Saturated pastel fields (indigo / orange / mint / violet) mimic colourful app content
    // scrolling under iOS chrome.
    // Restored verbatim from the v0.7.0 release palette (bluish dark fields,
    // pastel light fields) after the neon/greyscale/muted experiments.
    val topRight = if (palette.isDark) Color(0xFF342C72) else Color(0xFFA9BFFF)
    val bottomLeft = if (palette.isDark) Color(0xFF0A3F45) else Color(0xFFFFB37C)
    val bottomCentre = if (palette.isDark) Color(0xFF16345C) else Color(0xFF7FE3C3)
    val topLeft = if (palette.isDark) Color(0xFF2A1C47) else Color(0xFFC4A6FF)
    val aTopRight = if (palette.isDark) 0.30f else 0.38f
    val aBottomLeft = if (palette.isDark) 0.30f else 0.34f
    val aBottomCentre = if (palette.isDark) 0.30f else 0.32f
    val aTopLeft = if (palette.isDark) 0.20f else 0.30f
    drawBehind {
        drawRect(palette.canvas)
        drawRect(
            Brush.radialGradient(
                colors = listOf(topRight.copy(alpha = aTopRight), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.04f),
                radius = size.maxDimension * 0.80f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(bottomLeft.copy(alpha = aBottomLeft), Color.Transparent),
                center = Offset(size.width * 0.06f, size.height * 0.99f),
                radius = size.maxDimension * 0.72f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(bottomCentre.copy(alpha = aBottomCentre), Color.Transparent),
                center = Offset(size.width * 0.55f, size.height * 1.04f),
                radius = size.maxDimension * 0.40f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(topLeft.copy(alpha = aTopLeft), Color.Transparent),
                center = Offset(size.width * 0.10f, size.height * 0.08f),
                radius = size.maxDimension * 0.55f,
            ),
        )
    }
}

/**
 * Opaque Apple Inset Grouped surface for the content layer.
 * Zero blur and zero drop shadow; adds a crisp 1dp border when Increase Contrast is enabled.
 */
@Composable
fun InsetGroupedCard(
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    backgroundColor: Color = DpiMobileThemeTokens.palette.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    val increaseContrast = LocalIncreaseContrast.current
    val palette = DpiMobileThemeTokens.palette
    val shape = remember(radius) { RoundedCornerShape(radius) }
    val borderColor = when {
        increaseContrast -> palette.borderStrong
        palette.isDark -> Color.White.copy(alpha = 0.10f)
        else -> Color.Black.copy(alpha = 0.06f)
    }
    Column(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.35f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.45f,
                    ),
                )
            }
            .border(width = if (increaseContrast) 1.dp else 0.5.dp, color = borderColor, shape = shape),
        content = content,
    )
}
