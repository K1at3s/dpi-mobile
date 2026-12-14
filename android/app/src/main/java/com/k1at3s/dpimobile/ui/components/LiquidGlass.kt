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
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.util.PerfTier
import com.k1at3s.dpimobile.ui.theme.DpiMobileThemeTokens

val LocalBottomChromePadding = compositionLocalOf { 100.dp }
val LocalTopOverlayPadding = compositionLocalOf { 0.dp }
val LocalGlassBackdropLayer = compositionLocalOf<LayerBackdrop?> { null }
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
): Modifier = composed {
    val palette = DpiMobileThemeTokens.palette
    val reduceTransparency = LocalReduceTransparency.current
    val increaseContrast = LocalIncreaseContrast.current
    val glassMode = LocalGlassMode.current

    if (reduceTransparency) {
        val solidFill = if (palette.isDark) Color(0xEB1C1C1E) else Color(0xF2FFFFFF)
        val borderColor = if (increaseContrast) palette.borderStrong else palette.border
        return@composed this
            .clip(shape)
            .background(solidFill)
            .border(width = 1.dp, color = borderColor, shape = shape)
    }

    val backdrop = LocalGlassBackdropLayer.current
    val density = LocalDensity.current
    val perfTier = LocalPerfTier.current
    // LOW tier never pays for backdrop capture/blur: the translucent fill below
    // (already the pre-blur fallback look) replaces it at near-zero GPU cost.
    // Rendering is done by the vendored Kyant Backdrop library
    // (com.kyant.backdrop, Apache-2.0): shared LayerBackdrop capture plus
    // blur / saturation / lens-refraction effects.
    val useRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        backdrop != null &&
        perfTier != PerfTier.LOW
    val variant = if (preferRegularVariant) GlassVariant.REGULAR else glassMode.glassVariant()
    // Tuned to the upstream Kyant demo recipe (LiquidBottomTabs/LiquidButton):
    // a light 8dp blur keeps the refracted backdrop readable — heavy blur
    // (24-34dp) turns the material into opaque fog and hides the lens effect.
    // FROSTED is the exception: fog is literally its material.
    // MID tier shrinks the radius: blur cost grows with kernel size, and a smaller
    // radius on a mid-range GPU reads nearly identical behind the chrome.
    val baseBlurDp = when (variant) {
        GlassVariant.REGULAR -> if (glassMode == GlassMode.FROSTED) 18.dp else 8.dp
        GlassVariant.CLEAR -> 8.dp
    }
    val blurDp = baseBlurDp * when (perfTier) {
        PerfTier.HIGH -> 1f
        PerfTier.MID -> 0.55f
        PerfTier.LOW -> 0f
    }
    val blurRadiusPx = remember(density, blurDp) {
        with(density) { blurDp.toPx() }
    }
    // Lens refraction is the priciest pass; HIGH tier only (the library also
    // gates it on API 33+ internally). CornerBasedShape guard keeps
    // non-SDF shapes on the plain blur path instead of throwing. Band/amount
    // follow the upstream demo (tabs: lens(24dp, 24dp)) — an 8-12dp amount
    // barely bends the backdrop and reads as flat translucency.
    val useLens = perfTier == PerfTier.HIGH && shape is CornerBasedShape

    // Upstream Kyant recipe verbatim (LiquidBottomTabs / LiquidButton): the
    // library facade draws vibrancy + blur + lens backdrop, a flat container
    // colour surface, and its own Highlight/Shadow rim. Our hand-rolled
    // gradient fill, edge-light washes, gradient border and elevation shadow
    // are deliberately NOT layered on top — they are what made the material
    // look milky and unrelated to the upstream glass. FROSTED keeps its
    // identity (heavier blur, denser container, no lens); explicit tints use
    // the upstream LiquidButton hue recipe. MID tier keeps blur-only (no lens).
    // Reduced-transparency / LOW-tier / no-backdrop fall through to the plain
    // translucent fill below.
    if (useRealBlur && backdrop != null) {
        val isFrosted = variant == GlassVariant.REGULAR && glassMode == GlassMode.FROSTED
        val containerColor = if (palette.isDark) Color(0xFF121212) else Color(0xFFFAFAFA)
        val containerAlpha = if (isFrosted) 0.55f else 0.4f
        return@composed this
            .clip(shape)
            .then(
                Modifier.drawBackdrop(
                    backdrop = backdrop,
                    shape = { shape },
                    effects = {
                        vibrancy()
                        blur(blurRadiusPx)
                        if (useLens && !isFrosted) {
                            lens(24.dp.toPx(), 24.dp.toPx())
                        }
                    },
                    onDrawSurface = {
                        if (fillTint != null) {
                            drawRect(fillTint, blendMode = BlendMode.Hue)
                            drawRect(fillTint.copy(alpha = 0.75f))
                        } else {
                            drawRect(containerColor.copy(alpha = containerAlpha))
                        }
                    },
                )
            )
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
        .then(shadowModifier)
        .clip(shape)
        .drawBehind {
            drawRect(brush = bodyBrush)
            drawRect(brush = edgeLightBrush)
            drawRect(brush = bottomShadeBrush)
        }
        .then(borderModifier)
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
    val interactionSource = remember { MutableInteractionSource() }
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
            modifier = Modifier
                .size(size)
                .springPress(interactionSource = interactionSource, pressedScale = 0.96f),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidGlass(
                        shape = CircleShape,
                        elevated = true,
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
    // Dark-theme fields are deliberately saturated/strong: the upstream glass
    // only reads as "liquid" when the backdrop carries colour edges for the
    // lens to bend; on near-black flat colour it collapses to plain translucency.
    // Vivid fields chosen so the (dark or light) glass reads instantly on top:
    // electric blue / cyan / magenta / violet in dark theme, saturated
    // counterparts in light theme. The mid-stop in each gradient keeps the
    // colour boundary defined enough for the lens to visibly bend it.
    val topRight = if (palette.isDark) Color(0xFF4D5BFF) else Color(0xFF7D9BFF)
    val bottomLeft = if (palette.isDark) Color(0xFF00B4C8) else Color(0xFFFF9E4D)
    val bottomCentre = if (palette.isDark) Color(0xFFFF3D7E) else Color(0xFF2FD6B5)
    val topLeft = if (palette.isDark) Color(0xFF8B3DFF) else Color(0xFFB388FF)
    val aTopRight = if (palette.isDark) 0.70f else 0.55f
    val aBottomLeft = if (palette.isDark) 0.65f else 0.50f
    val aBottomCentre = if (palette.isDark) 0.55f else 0.45f
    val aTopLeft = if (palette.isDark) 0.60f else 0.50f
    drawBehind {
        drawRect(palette.canvas)
        drawRect(
            Brush.radialGradient(
                colorStops = arrayOf(
                    0f to topRight.copy(alpha = aTopRight),
                    0.55f to topRight.copy(alpha = aTopRight * 0.45f),
                    1f to Color.Transparent,
                ),
                center = Offset(size.width * 0.88f, size.height * 0.04f),
                radius = size.maxDimension * 0.65f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colorStops = arrayOf(
                    0f to bottomLeft.copy(alpha = aBottomLeft),
                    0.55f to bottomLeft.copy(alpha = aBottomLeft * 0.45f),
                    1f to Color.Transparent,
                ),
                center = Offset(size.width * 0.06f, size.height * 0.99f),
                radius = size.maxDimension * 0.60f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colorStops = arrayOf(
                    0f to bottomCentre.copy(alpha = aBottomCentre),
                    0.55f to bottomCentre.copy(alpha = aBottomCentre * 0.45f),
                    1f to Color.Transparent,
                ),
                center = Offset(size.width * 0.55f, size.height * 1.04f),
                radius = size.maxDimension * 0.45f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colorStops = arrayOf(
                    0f to topLeft.copy(alpha = aTopLeft),
                    0.55f to topLeft.copy(alpha = aTopLeft * 0.45f),
                    1f to Color.Transparent,
                ),
                center = Offset(size.width * 0.10f, size.height * 0.08f),
                radius = size.maxDimension * 0.50f,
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
