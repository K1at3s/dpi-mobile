package com.k1at3s.dpimobile.ui.components

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.util.PerfTier
import com.k1at3s.dpimobile.ui.theme.DpiMobileThemeTokens
import kotlin.math.min
import kotlin.math.roundToInt

val LocalBottomChromePadding = compositionLocalOf { 100.dp }
val LocalTopOverlayPadding = compositionLocalOf { 0.dp }
val LocalGlassBackdropLayer = compositionLocalOf<GraphicsLayer?> { null }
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

@RequiresApi(Build.VERSION_CODES.S)
private fun createBackdropBlurEffect(radiusPx: Float, saturationValue: Float = 1.6f): RenderEffect {
    val blur = AndroidRenderEffect
        .createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
    // iOS glass lifts backdrop saturation instead of just fogging it. The lift stays modest
    // in light theme, where a big boost turns the pale backdrop into a murky coloured bar.
    val saturation = ColorMatrix().apply { setSaturation(saturationValue) }
    return AndroidRenderEffect
        .createColorFilterEffect(ColorMatrixColorFilter(saturation), blur)
        .asComposeRenderEffect()
}

/**
 * Backdrop adaptation + a restrained edge lens for the Liquid Glass material, modelled on Apple's
 * iOS 26 chrome:
 *
 *  - `regular` (Buzlu / Yumuşak): a matte, cloudy film that adapts its luminosity for legibility.
 *  - `clear` (Sıvı): almost invisible; only dims (up to ~35%) when the content behind is bright.
 *
 * Apple's material has no thick outline and no glossy sheen: the edge is a very thin specular
 * line where the rounded glass thickness catches the light. The lens band samples the sharp
 * backdrop and pulls it toward the rim, but stays gentle so the material never reads as a stroke.
 */
private const val GLASS_LENS_AGSL = """
uniform shader content;
uniform float2 uSize;
uniform float uCorner;
uniform float uBand;
uniform float uMargin;
uniform float uTintStrength;
uniform float uDarkTheme;
uniform float uClear;
uniform float uDimMax;

half4 main(float2 coord) {
    float2 halfSize = uSize * 0.5;
    float2 p = coord - halfSize;
    float corner = min(uCorner, min(halfSize.x, halfSize.y));
    float2 q = abs(p) - (halfSize - corner);
    float dist = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - corner + uMargin;

    // HIG, regular variant: adjust the luminosity of the backdrop. The material reads lighter
    // over bright content and darker over dark content while still following the interface style.
    half3 s0 = content.eval(float2(uSize.x * 0.22, uSize.y * 0.25)).rgb;
    half3 s1 = content.eval(float2(uSize.x * 0.78, uSize.y * 0.25)).rgb;
    half3 s2 = content.eval(float2(uSize.x * 0.50, uSize.y * 0.50)).rgb;
    half3 s3 = content.eval(float2(uSize.x * 0.22, uSize.y * 0.78)).rgb;
    half3 s4 = content.eval(float2(uSize.x * 0.78, uSize.y * 0.78)).rgb;
    half3 avg = (s0 + s1 + s2 + s3 + s4) * 0.2;
    float luma = dot(avg, half3(0.299, 0.587, 0.114));

    float themed = mix(0.86, 0.16, uDarkTheme);
    float adapted = clamp(mix(themed, luma, 0.58), 0.0, 1.0);
    half3 tint = mix(half3(0.0), half3(1.0), adapted);

    float tintAlpha = uTintStrength * mix(1.0, 0.45, uClear);

    // HIG: clear Liquid Glass adds a dark dimming layer only when the content beneath it is
    // bright (35% opacity is the recommended cap); never over dark content.
    float dim = uClear * clamp((luma - 0.55) / 0.45, 0.0, 1.0) * uDimMax;

    float band = clamp(1.0 + dist / uBand, 0.0, 1.0);

    // Black dim layer at alpha `dim` composited over the adaptive tint.
    half3 interiorPremul = tint * tintAlpha * (1.0 - dim);
    float interiorAlpha = tintAlpha * (1.0 - dim) + dim;

    half3 premul = interiorPremul;
    float alpha = interiorAlpha;

    if (band > 0.001) {
        // Convex edge: the backdrop is pulled toward the rim by a fraction of the band, as if
        // seen through the rounded glass thickness. No RGB split, no neon fringe.
        float2 dir = p / max(length(p), 0.0001);
        float2 sp = coord + dir * (uBand * mix(0.55, 0.9, uClear) * band * band);
        half3 sharp = content.eval(sp).rgb;

        float rim = smoothstep(0.45, 1.0, band) * mix(0.22, 0.42, uClear);
        premul = premul * (1.0 - rim) + sharp * rim;
        alpha = alpha * (1.0 - rim) + rim;

        float top = clamp(-dir.y, 0.0, 1.0);
        float bottom = clamp(dir.y, 0.0, 1.0);
        float side = 1.0 - abs(dir.y);

        // Light theme only: the faintest possible edge definition at the very rim. Anything
        // stronger turns the clear bar grey on a white canvas, which is exactly the bug this
        // replaces; separation comes from the specular line, refraction and shadow instead.
        float shade = pow(band, 6.0) * (1.0 - uDarkTheme) * mix(0.03, 0.05, uClear)
            * (0.55 + 0.45 * bottom + 0.25 * side);
        premul *= (1.0 - shade);
        alpha = alpha * (1.0 - shade) + shade;

        // One very thin specular line: strongest on the top edge, a faint bounce at the bottom,
        // barely there on the sides. This is what makes the material read as glass.
        float spec = pow(band, 14.0) * (0.28 + 0.55 * top + 0.10 * bottom);
        spec *= mix(0.55, 0.85, uClear) * (1.0 - uDarkTheme * 0.45);
        premul = premul * (1.0 - spec) + half3(spec);
        alpha = alpha * (1.0 - spec) + spec;
    }

    return half4(premul, alpha);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createGlassLensEffect(
    widthPx: Float,
    heightPx: Float,
    cornerPx: Float,
    bandPx: Float,
    marginPx: Float,
    tintStrength: Float,
    darkTheme: Boolean,
    clearVariant: Boolean,
): RenderEffect {
    val shader = RuntimeShader(GLASS_LENS_AGSL)
    shader.setFloatUniform("uSize", widthPx, heightPx)
    shader.setFloatUniform("uCorner", cornerPx)
    shader.setFloatUniform("uBand", bandPx)
    shader.setFloatUniform("uMargin", marginPx)
    shader.setFloatUniform("uTintStrength", tintStrength)
    shader.setFloatUniform("uDarkTheme", if (darkTheme) 1f else 0f)
    shader.setFloatUniform("uClear", if (clearVariant) 1f else 0f)
    // The bright-content dimming layer exists to keep *light* glyphs legible over bright
    // media. Light theme draws dark glyphs, so dimming there only greys the bar: never dim.
    shader.setFloatUniform("uDimMax", if (darkTheme) 0.35f else 0f)
    return AndroidRenderEffect
        .createRuntimeShaderEffect(shader, "content")
        .asComposeRenderEffect()
}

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

    val backdropLayer = LocalGlassBackdropLayer.current
    val density = LocalDensity.current
    val perfTier = LocalPerfTier.current
    // LOW tier never pays for backdrop capture/blur: the translucent fill below
    // (already the pre-blur fallback look) replaces it at near-zero GPU cost.
    val useRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        backdropLayer != null &&
        perfTier != PerfTier.LOW
    val blurLayer = if (useRealBlur) rememberGraphicsLayer() else null
    val variant = if (preferRegularVariant) GlassVariant.REGULAR else glassMode.glassVariant()
    // HIG: regular blurs enough to protect text while keeping colour shapes recognisable;
    // clear keeps much more of the backdrop's detail. Oversized radii flatten the material.
    // MID tier shrinks the radius: blur cost grows with kernel size, and a smaller
    // radius on a mid-range GPU reads nearly identical behind the chrome.
    val baseBlurDp = when (variant) {
        GlassVariant.REGULAR -> if (glassMode == GlassMode.FROSTED) 34.dp else 24.dp
        GlassVariant.CLEAR -> 14.dp
    }
    val blurDp = baseBlurDp * when (perfTier) {
        PerfTier.HIGH -> 1f
        PerfTier.MID -> 0.55f
        PerfTier.LOW -> 0f
    }
    val blurRadiusPx = remember(density, blurDp) {
        with(density) { blurDp.toPx() }
    }
    val cachedBlurEffect = remember(useRealBlur, blurRadiusPx, palette.isDark) {
        if (useRealBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                createBackdropBlurEffect(blurRadiusPx, if (palette.isDark) 1.6f else 1.25f)
            }.getOrNull()
        } else {
            null
        }
    }
    var boundsInRoot by remember { mutableStateOf(Rect.Zero) }

    // The AGSL lens pass is a second full-bounds backdrop draw + shader per element;
    // keep it for HIGH tier only. MID keeps blur+fill+rim, LOW has no backdrop at all.
    val lensLayer = if (
        useRealBlur &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        perfTier == PerfTier.HIGH
    ) {
        rememberGraphicsLayer()
    } else {
        null
    }
    val lensBandPx = remember(density) { with(density) { 5.dp.toPx() } }
    val lensMarginPx = lensBandPx * 1.6f
    val glassTintStrength = if (palette.isDark) 0.12f else 0.20f
    val lensCornerPx = remember(shape, boundsInRoot.width, boundsInRoot.height, density) {
        val w = boundsInRoot.width
        val h = boundsInRoot.height
        if (w <= 0f || h <= 0f) {
            0f
        } else {
            runCatching {
                when (
                    val outline = shape.createOutline(
                        Size(w, h),
                        LayoutDirection.Ltr,
                        density,
                    )
                ) {
                    is Outline.Rounded -> outline.roundRect.topLeftCornerRadius.x
                    else -> min(w, h) / 2f
                }
            }.getOrDefault(min(w, h) / 2f)
        }
    }
    val lensEffect = remember(
        lensLayer,
        boundsInRoot.width,
        boundsInRoot.height,
        lensCornerPx,
        lensBandPx,
        lensMarginPx,
        glassTintStrength,
        palette.isDark,
        variant,
    ) {
        if (
            lensLayer != null &&
            boundsInRoot.width > 0f &&
            boundsInRoot.height > 0f &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            runCatching {
                createGlassLensEffect(
                    widthPx = boundsInRoot.width + lensMarginPx * 2f,
                    heightPx = boundsInRoot.height + lensMarginPx * 2f,
                    cornerPx = lensCornerPx + lensMarginPx,
                    bandPx = lensBandPx,
                    marginPx = lensMarginPx,
                    tintStrength = glassTintStrength,
                    darkTheme = palette.isDark,
                    clearVariant = variant == GlassVariant.CLEAR,
                )
            }.getOrNull()
        } else {
            null
        }
    }

    val rawFill = fillTint ?: if (elevated) palette.glassFillElevated else palette.glassFill
    // HIG: clear Liquid Glass is highly translucent; regular keeps a thicker fill for legibility.
    val modeFillBoost = when (variant) {
        GlassVariant.CLEAR -> -0.12f
        GlassVariant.REGULAR -> if (glassMode == GlassMode.FROSTED) 0.18f else 0.06f
    }
    val blurAttenuation = if (useRealBlur || fillTint != null) 0f else 0.30f
    val baseFill = rawFill.copy(
        alpha = (rawFill.alpha + modeFillBoost + blurAttenuation).coerceIn(0.05f, 0.94f),
    )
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
    // hairline rim, not in a wide gloss or a diagonal catchlight.
    val (edgeLightTopAlpha, edgeLightBottomAlpha) = when (variant) {
        GlassVariant.REGULAR -> if (palette.isDark) 0.10f to 0.03f else 0.22f to 0.03f
        GlassVariant.CLEAR -> if (palette.isDark) 0.14f to 0.04f else 0.30f to 0.04f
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

    val positionModifier = if (useRealBlur) {
        Modifier.onGloballyPositioned { coords ->
            if (coords.isAttached) {
                boundsInRoot = coords.boundsInRoot()
            }
        }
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

    this
        .then(shadowModifier)
        .then(positionModifier)
        .clip(shape)
        .drawBehind {
            if (backdropLayer != null &&
                blurLayer != null &&
                cachedBlurEffect != null &&
                backdropLayer.size.width > 0 &&
                backdropLayer.size.height > 0 &&
                size.width >= 32f &&
                size.height >= 32f &&
                !boundsInRoot.isEmpty
            ) {
                runCatching {
                    val targetSize = IntSize(
                        width = size.width.roundToInt().coerceAtLeast(1),
                        height = size.height.roundToInt().coerceAtLeast(1),
                    )
                    blurLayer.renderEffect = cachedBlurEffect
                    blurLayer.record(size = targetSize) {
                        translate(left = -boundsInRoot.left, top = -boundsInRoot.top) {
                            drawLayer(backdropLayer)
                        }
                    }
                    drawLayer(blurLayer)

                    // The tinted film sits over the blurred backdrop, then the lens layer goes on
                    // top so the hairline specular is not dimmed by the body fill.
                    drawRect(brush = bodyBrush)

                    if (lensLayer != null && lensEffect != null) {
                        val margin = lensMarginPx.roundToInt().coerceAtLeast(1)
                        val lensSize = IntSize(
                            width = targetSize.width + margin * 2,
                            height = targetSize.height + margin * 2,
                        )
                        lensLayer.renderEffect = lensEffect
                        lensLayer.record(size = lensSize) {
                            translate(
                                left = -boundsInRoot.left + margin,
                                top = -boundsInRoot.top + margin,
                            ) {
                                drawLayer(backdropLayer)
                            }
                        }
                        translate(left = -margin.toFloat(), top = -margin.toFloat()) {
                            drawLayer(lensLayer)
                        }
                    }
                }
            } else {
                drawRect(brush = bodyBrush)
            }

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
