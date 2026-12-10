package com.k1at3s.dpimobile.ui.components

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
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
import androidx.compose.ui.graphics.drawscope.scale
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
import androidx.compose.ui.platform.LocalContext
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

private val NoGlassTilt = mutableStateOf(Offset.Zero)

/**
 * Device tilt in the range -1..1 on each axis, used to make specular highlights drift across
 * the glass as the phone moves (the signature light response of Liquid Glass).
 */
val LocalGlassTilt = staticCompositionLocalOf<State<Offset>> { NoGlassTilt }

@Composable
fun rememberGlassTiltState(enabled: Boolean = true): State<Offset> {
    val context = LocalContext.current
    val tilt = remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(context, enabled) {
        if (!enabled) {
            tilt.value = Offset.Zero
            return@DisposableEffect onDispose { }
        }
        val manager = context.getSystemService(SensorManager::class.java)
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val gx = (event.values[0] / SensorManager.GRAVITY_EARTH).coerceIn(-1f, 1f)
                val gy = (event.values[1] / SensorManager.GRAVITY_EARTH).coerceIn(-1f, 1f)
                tilt.value = Offset(gx, gy)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        val registered = manager != null && sensor != null &&
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            if (registered) manager?.unregisterListener(listener)
        }
    }
    return tilt
}

object DpiMobileMotion {
    val tabLensSpring = spring<Dp>(dampingRatio = 0.78f, stiffness = 360f)
    val pressSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 800f)
    val toggleSpring = spring<Float>(dampingRatio = 0.78f, stiffness = 620f)
    val popupSpring = spring<IntOffset>(dampingRatio = 0.82f, stiffness = 340f)
}

@RequiresApi(Build.VERSION_CODES.S)
private fun createBackdropBlurEffect(radiusPx: Float): RenderEffect {
    val blur = AndroidRenderEffect
        .createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
    // iOS glass lifts backdrop saturation instead of just fogging it.
    val saturation = ColorMatrix().apply { setSaturation(1.55f) }
    return AndroidRenderEffect
        .createColorFilterEffect(ColorMatrixColorFilter(saturation), blur)
        .asComposeRenderEffect()
}

/**
 * Real refractive rim for API 33+: samples the sharp backdrop only inside a thin band at the
 * edge, pulls it inward like a convex lens, splits RGB into a subtle chromatic fringe and adds
 * a directional specular highlight. The interior stays on the gaussian-blurred layer, so the
 * cost is three texture taps over the rim only.
 */
private const val GLASS_LENS_AGSL = """
uniform shader content;
uniform float2 uSize;
uniform float uCorner;
uniform float uBand;
uniform float uMargin;
uniform float uTintStrength;
uniform float uDarkTheme;

half4 main(float2 coord) {
    float2 halfSize = uSize * 0.5;
    float2 p = coord - halfSize;
    float corner = min(uCorner, min(halfSize.x, halfSize.y));
    float2 q = abs(p) - (halfSize - corner);
    float dist = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - corner + uMargin;

    // Regular Liquid Glass adjusts the luminosity of the backdrop: it reads lighter over
    // bright content and darker over dark content while still following the interface style.
    half3 s0 = content.eval(float2(uSize.x * 0.22, uSize.y * 0.25)).rgb;
    half3 s1 = content.eval(float2(uSize.x * 0.78, uSize.y * 0.25)).rgb;
    half3 s2 = content.eval(float2(uSize.x * 0.50, uSize.y * 0.50)).rgb;
    half3 s3 = content.eval(float2(uSize.x * 0.22, uSize.y * 0.78)).rgb;
    half3 s4 = content.eval(float2(uSize.x * 0.78, uSize.y * 0.78)).rgb;
    half3 avg = (s0 + s1 + s2 + s3 + s4) * 0.2;
    float luma = dot(avg, half3(0.299, 0.587, 0.114));

    float themed = mix(0.82, 0.18, uDarkTheme);
    float adapted = clamp(mix(themed, luma, 0.6), 0.0, 1.0);
    half3 tint = mix(half3(0.0), half3(1.0), adapted);
    float tintAlpha = uTintStrength * (0.35 + 0.65 * abs(adapted * 2.0 - 1.0));

    float band = clamp(1.0 + dist / uBand, 0.0, 1.0);
    float rim = smoothstep(0.0, 0.45, band);

    // Refractive rim: sharp backdrop pulled inward, split into an RGB fringe, plus a
    // directional specular highlight along the upper edge.
    half3 rimCol = tint;
    if (band > 0.001) {
        float2 dir = p / max(length(p), 0.0001);
        float2 sp = coord + dir * (uBand * 0.9 * band);
        half4 cr = content.eval(sp + dir * 1.6);
        half4 cg = content.eval(sp);
        half4 cb = content.eval(sp - dir * 1.6);
        rimCol = half3(cr.r, cg.g, cb.b);
        rimCol = mix(rimCol, rimCol * 1.14 + 0.02, band * 0.8);
        float top = clamp(-dir.y, 0.0, 1.0);
        float spec = pow(band, 5.0) * (0.30 + 0.70 * top);
        rimCol += half3(spec * 0.55);
    }

    half3 premul = rimCol * rim + tint * tintAlpha * (1.0 - rim);
    float alpha = rim + tintAlpha * (1.0 - rim);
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
): RenderEffect {
    val shader = RuntimeShader(GLASS_LENS_AGSL)
    shader.setFloatUniform("uSize", widthPx, heightPx)
    shader.setFloatUniform("uCorner", cornerPx)
    shader.setFloatUniform("uBand", bandPx)
    shader.setFloatUniform("uMargin", marginPx)
    shader.setFloatUniform("uTintStrength", tintStrength)
    shader.setFloatUniform("uDarkTheme", if (darkTheme) 1f else 0f)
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
): Modifier = composed {
    val palette = DpiMobileThemeTokens.palette
    val reduceTransparency = LocalReduceTransparency.current
    val increaseContrast = LocalIncreaseContrast.current
    val reduceMotion = LocalReduceMotion.current
    val glassMode = LocalGlassMode.current
    val tiltState = LocalGlassTilt.current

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
    val useRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdropLayer != null
    val blurLayer = if (useRealBlur) rememberGraphicsLayer() else null
    val blurDp = when (glassMode) {
        GlassMode.FROSTED -> 40.dp
        GlassMode.LIQUID -> 34.dp
        else -> 28.dp
    }
    val blurRadiusPx = remember(density, blurDp) {
        with(density) { blurDp.toPx() }
    }
    val cachedBlurEffect = remember(useRealBlur, blurRadiusPx) {
        if (useRealBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { createBackdropBlurEffect(blurRadiusPx) }.getOrNull()
        } else {
            null
        }
    }
    var boundsInRoot by remember { mutableStateOf(Rect.Zero) }

    val lensLayer = if (useRealBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberGraphicsLayer()
    } else {
        null
    }
    val lensBandPx = remember(density) { with(density) { 7.dp.toPx() } }
    val lensMarginPx = lensBandPx * 1.5f
    val glassTintStrength = if (palette.isDark) 0.13f else 0.20f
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
                )
            }.getOrNull()
        } else {
            null
        }
    }

    val rawFill = fillTint ?: if (elevated) palette.glassFillElevated else palette.glassFill
    val modeFillBoost = when (glassMode) {
        GlassMode.FROSTED -> 0.16f
        GlassMode.LIQUID -> -0.08f
        else -> 0f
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

    // Wide top gloss + faint bottom bounce: the signature wet sheen of Apple's Liquid Glass.
    val (sheenTopAlpha, sheenBottomAlpha) = when (glassMode) {
        GlassMode.FROSTED -> if (palette.isDark) 0.05f to 0.02f else 0.34f to 0.14f
        GlassMode.LIQUID -> if (palette.isDark) 0.16f to 0.05f else 0.62f to 0.26f
        else -> if (palette.isDark) 0.09f to 0.03f else 0.46f to 0.18f
    }
    val sheenBrush = remember(sheenTopAlpha, sheenBottomAlpha) {
        Brush.verticalGradient(
            0.00f to Color.White.copy(alpha = sheenTopAlpha),
            0.20f to Color.White.copy(alpha = sheenTopAlpha * 0.45f),
            0.55f to Color.Transparent,
            0.86f to Color.Transparent,
            1.00f to Color.White.copy(alpha = sheenBottomAlpha),
        )
    }

    // Diagonal catchlight sweeping across the upper-left corner, like light raking a glass slab.
    val specularAlpha = if (palette.isDark) 0.10f else 0.30f
    val specularBrush = remember(specularAlpha) {
        Brush.linearGradient(
            0.00f to Color.White.copy(alpha = specularAlpha),
            0.22f to Color.White.copy(alpha = specularAlpha * 0.45f),
            0.50f to Color.Transparent,
            1.00f to Color.Transparent,
        )
    }

    // Chromatic fringe: glass bends short wavelengths at the opposite edge.
    val fringeColor = if (palette.isDark) Color(0xFF64D2FF) else Color(0xFF8EC5FF)
    val chromaticBrush = remember(fringeColor) {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.62f to Color.Transparent,
            1.00f to fringeColor.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
        )
    }

    // Soft accent bloom that reads as coloured light trapped inside the material.
    val accentBloom = remember(palette.accent, palette.isDark) {
        palette.accent.copy(alpha = if (palette.isDark) 0.16f else 0.10f)
    }

    val innerRimBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            0.00f to Color.White.copy(alpha = if (palette.isDark) 0.34f else 0.78f),
            0.40f to Color.Transparent,
            0.72f to Color.Transparent,
            1.00f to Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.34f),
        )
    }

    val rimTop = if (rimTint != null) {
        lerp(
            palette.glassRimTop,
            rimTint.copy(alpha = if (palette.isDark) 0.44f else 0.42f),
            0.38f,
        )
    } else {
        palette.glassRimTop
    }
    val rimSide = if (rimTint != null) {
        lerp(
            palette.glassRimSide,
            rimTint.copy(alpha = if (palette.isDark) 0.16f else 0.20f),
            0.35f,
        )
    } else {
        palette.glassRimSide
    }
    val rimBottom = if (rimTint != null) {
        lerp(
            palette.glassRimBottom,
            rimTint.copy(alpha = if (palette.isDark) 0.24f else 0.28f),
            0.35f,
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
        Color.Black.copy(alpha = if (palette.isDark) 0.56f else 0.16f)
    }

    val shadowModifier = if (elevated) {
        Modifier.shadow(
            elevation = if (palette.isDark) 14.dp else 10.dp,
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
        Modifier.border(width = 0.5.dp, brush = rimBrush, shape = shape)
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
            }

            drawRect(brush = bodyBrush)
            drawRect(brush = chromaticBrush)

            val tilt = if (reduceMotion) Offset.Zero else tiltState.value
            val glareShiftPx = 7.dp.toPx()
            translate(
                left = tilt.x * glareShiftPx,
                top = tilt.y * glareShiftPx,
            ) {
                scale(
                    scaleX = 1.10f,
                    scaleY = 1.10f,
                    pivot = Offset(size.width / 2f, size.height / 2f),
                ) {
                    drawRect(brush = specularBrush)
                }
            }

            if (size.height > 0f) {
                drawRect(brush = sheenBrush)
            }

            if (size.width > 0f && size.height > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(accentBloom, Color.Transparent),
                        center = Offset(
                            size.width * (0.82f + 0.05f * tilt.x),
                            size.height * (0.92f + 0.05f * tilt.y),
                        ),
                        radius = size.maxDimension * 0.85f,
                    ),
                )
            }
        }
        .then(borderModifier)
        .border(width = 1.dp, brush = innerRimBrush, shape = shape)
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
    val warm = if (palette.isDark) Color(0xFF322C74) else Color(0xFFD6E1FF)
    val cool = if (palette.isDark) Color(0xFF093F44) else Color(0xFFFFE2CB)
    val warmAlpha = if (palette.isDark) 0.32f else 0.42f
    val coolAlpha = if (palette.isDark) 0.24f else 0.34f
    drawBehind {
        drawRect(palette.canvas)
        drawRect(
            Brush.radialGradient(
                colors = listOf(warm.copy(alpha = warmAlpha), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.05f),
                radius = size.maxDimension * 0.85f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(cool.copy(alpha = coolAlpha), Color.Transparent),
                center = Offset(size.width * 0.08f, size.height * 0.98f),
                radius = size.maxDimension * 0.80f,
            ),
        )
    }
}

/**
 * Apple HIG Scroll Edge Effect: dissolves scrolled content cleanly into the canvas edge
 * behind the floating tab bar / 3-button nav bar (bottom) or status bar (top).
 */
@Composable
fun ScrollEdgeFadeScrim(
    modifier: Modifier = Modifier,
    height: Dp = 96.dp,
    fromBottom: Boolean = true,
) {
    if (height <= 0.dp) return
    val canvas = DpiMobileThemeTokens.palette.canvas
    val brush = remember(canvas, fromBottom) {
        if (fromBottom) {
            Brush.verticalGradient(
                0.00f to canvas.copy(alpha = 0.000f),
                0.18f to canvas.copy(alpha = 0.140f),
                0.36f to canvas.copy(alpha = 0.320f),
                0.54f to canvas.copy(alpha = 0.460f),
                0.72f to canvas.copy(alpha = 0.600f),
                0.88f to canvas.copy(alpha = 0.700f),
                1.00f to canvas.copy(alpha = 0.760f),
            )
        } else {
            Brush.verticalGradient(
                0.00f to canvas.copy(alpha = 0.760f),
                0.12f to canvas.copy(alpha = 0.700f),
                0.28f to canvas.copy(alpha = 0.600f),
                0.46f to canvas.copy(alpha = 0.460f),
                0.64f to canvas.copy(alpha = 0.320f),
                0.82f to canvas.copy(alpha = 0.140f),
                1.00f to canvas.copy(alpha = 0.000f),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(brush),
    )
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
