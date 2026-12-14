package com.k1at3s.dpimobile.ui.chrome

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.k1at3s.dpimobile.ui.components.LocalIncreaseContrast
import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.ui.components.LocalGlassMode
import com.k1at3s.dpimobile.ui.components.LocalReduceMotion
import com.k1at3s.dpimobile.ui.components.MinimalTabIcon
import com.k1at3s.dpimobile.ui.components.TabIconKind
import com.k1at3s.dpimobile.ui.components.DpiMobileMotion
import com.k1at3s.dpimobile.ui.components.liquidGlass
import com.k1at3s.dpimobile.ui.components.springPress
import com.k1at3s.dpimobile.ui.components.LocalGlassBackdropLayer
import com.k1at3s.dpimobile.ui.components.LocalGlassLightAngle
import com.k1at3s.dpimobile.ui.components.LocalPerfTier
import com.k1at3s.dpimobile.ui.components.liquidGlassHighlight
import com.k1at3s.dpimobile.util.PerfTier
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.k1at3s.dpimobile.ui.i18n.LocalDpiMobileStrings
import com.k1at3s.dpimobile.ui.i18n.DpiMobileStrings
import com.k1at3s.dpimobile.ui.theme.GeistSans
import com.k1at3s.dpimobile.ui.theme.DpiMobileTextStyles
import com.k1at3s.dpimobile.ui.theme.DpiMobileThemeTokens
import com.k1at3s.dpimobile.util.formatBytes
import com.k1at3s.dpimobile.vpn.TunnelPhase
import com.k1at3s.dpimobile.vpn.TunnelRuntimeSnapshot
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class MainTab(val icon: TabIconKind) {
    TUNNEL(TabIconKind.TUNNEL),
    APPS(TabIconKind.APPS),
    SETTINGS(TabIconKind.SETTINGS);

    fun label(strings: DpiMobileStrings): String = when (this) {
        TUNNEL -> strings.tabTunnel
        APPS -> strings.tabApps
        SETTINGS -> strings.tabSettings
    }
}

// ── Accessibility ──

internal data class ChromeAccessibilityState(
    val reduceMotion: Boolean = false,
    val reduceTransparency: Boolean = false,
    val increaseContrast: Boolean = false,
)

@Composable
internal fun rememberChromeAccessibilityState(): ChromeAccessibilityState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var state by remember(context) { mutableStateOf(readChromeAccessibilityState(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                state = readChromeAccessibilityState(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return state
}

private fun readChromeAccessibilityState(context: Context): ChromeAccessibilityState {
    val reduceMotion = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) <= 0f
    }.getOrDefault(false)

    val powerSave = runCatching {
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
    }.getOrDefault(false)

    val increaseContrast = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        runCatching {
            val uiModeManager = context.getSystemService(UiModeManager::class.java)
            (uiModeManager?.contrast ?: 0f) >= 0.5f
        }.getOrDefault(false)
    } else {
        false
    }

    return ChromeAccessibilityState(
        reduceMotion = reduceMotion,
        // In-app RenderEffect glass does not depend on the system window-blur flag, so only
        // battery saver should flatten the material.
        reduceTransparency = powerSave,
        increaseContrast = increaseContrast,
    )
}

private fun Modifier.chromeGlassSurface(
    reduceTransparency: Boolean,
    increaseContrast: Boolean = false,
    shape: Shape = CircleShape,
): Modifier = composed {
    val palette = DpiMobileThemeTokens.palette
    val effectiveIncreaseContrast = increaseContrast || LocalIncreaseContrast.current
    if (reduceTransparency) {
        val borderColor = if (effectiveIncreaseContrast) palette.borderStrong else palette.border
        this
            .clip(shape)
            .background(palette.surface)
            .border(width = 1.dp, color = borderColor, shape = shape)
    } else {
        this.liquidGlass(shape = shape, elevated = true)
    }
}

// ── Top Reconnect Popup ──

@Composable
internal fun TopReconnectGlassPopup(
    pendingChangeSummary: String,
    isLandscape: Boolean,
    reduceMotion: Boolean,
    reduceTransparency: Boolean,
    increaseContrast: Boolean,
    onReconnect: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    var isReconnecting by remember(pendingChangeSummary) { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val animatedDragY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = if (reduceMotion) tween(150) else spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "reconnectPopupDrag",
    )

    val dismissDistancePx = with(density) { -24.dp.toPx() }
    val dismissVelocityPxPerSec = with(density) { -400.dp.toPx() }
    val maxUpDragPx = with(density) { -56.dp.toPx() }
    val maxDownDragPx = with(density) { 12.dp.toPx() }

    val reconnectInteraction = remember { MutableInteractionSource() }
    val dismissInteraction = remember { MutableInteractionSource() }
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    Box(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .widthIn(max = if (isLandscape) 460.dp else 520.dp)
            .fillMaxWidth()
            .heightIn(min = if (isLandscape) 48.dp else 56.dp)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(label = strings.actionDismiss) {
                        currentOnDismiss()
                        true
                    },
                )
            }
            .pointerInput(dismissDistancePx, dismissVelocityPxPerSec) {
                val velocityTracker = VelocityTracker()
                var totalDrag = 0f
                var dismissed = false
                detectVerticalDragGestures(
                    onDragStart = {
                        velocityTracker.resetTracking()
                        totalDrag = 0f
                        dismissed = false
                    },
                    onDragEnd = {
                        val velocityY = velocityTracker.calculateVelocity().y
                        if (!dismissed && (totalDrag <= dismissDistancePx || velocityY <= dismissVelocityPxPerSec)) {
                            dismissed = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnDismiss()
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = {
                        dragOffsetY = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                        velocityTracker.addPosition(change.uptimeMillis, Offset(0f, totalDrag))
                        dragOffsetY = if (totalDrag < 0f) {
                            totalDrag.coerceAtLeast(maxUpDragPx)
                        } else {
                            (totalDrag * 0.25f).coerceAtMost(maxDownDragPx)
                        }
                    },
                )
            }
            .offset { IntOffset(0, animatedDragY.roundToInt()) }
            .chromeGlassSurface(
                reduceTransparency = reduceTransparency,
                increaseContrast = increaseContrast,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val verticalPadding = if (isLandscape) 2.dp else 6.dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 2.dp, top = verticalPadding, bottom = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(palette.warning),
            )

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.reconnectSettingsChanged,
                    fontFamily = GeistSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.reconnectToApplyWithSummary(pendingChangeSummary),
                    fontFamily = GeistSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = palette.inkPrimary.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(
                        interactionSource = reconnectInteraction,
                        indication = null,
                        enabled = !isReconnecting,
                        role = Role.Button,
                    ) {
                        isReconnecting = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReconnect()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .then(
                            if (reduceMotion) {
                                Modifier
                            } else {
                                Modifier.springPress(interactionSource = reconnectInteraction, pressedScale = 0.95f)
                            },
                        )
                        .clip(CircleShape)
                        .background(palette.primaryButtonBg)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.actionReconnect,
                        fontFamily = GeistSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        color = palette.primaryButtonInk,
                        maxLines = 1,
                        modifier = Modifier.alpha(if (isReconnecting) 0f else 1f),
                    )
                    if (isReconnecting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = palette.primaryButtonInk,
                            strokeWidth = 2.dp,
                        )
                    }
                }
            }

            Spacer(Modifier.width(2.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(
                        interactionSource = dismissInteraction,
                        indication = null,
                        role = Role.Button,
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    }
                    .semantics { contentDescription = strings.actionDismiss },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .then(
                            if (reduceMotion) {
                                Modifier
                            } else {
                                Modifier.springPress(interactionSource = dismissInteraction, pressedScale = 0.90f)
                            },
                        )
                        .clip(CircleShape)
                        .background(palette.inkPrimary.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CloseGlyph(
                        tint = palette.inkPrimary.copy(alpha = 0.60f),
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
    }
}

// ── Live Accessory Pill ──

@Composable
internal fun FloatingLiveTunnelAccessoryPill(
    tunnelState: StateFlow<TunnelRuntimeSnapshot>,
    isLandscape: Boolean,
    reduceMotion: Boolean,
    reduceTransparency: Boolean,
    increaseContrast: Boolean,
    onOpenTunnel: () -> Unit,
    onDisconnect: () -> Unit,
    onReconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Scoped locally so 1Hz telemetry ticks never recompose MainActivity, AppsScreen, or SettingsScreen.
    val runtime by tunnelState.collectAsStateWithLifecycle()
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    val pillInteraction = remember { MutableInteractionSource() }
    val actionInteraction = remember { MutableInteractionSource() }

    val phase = runtime.phase
    val isError = phase == TunnelPhase.ERROR
    val snap = runtime.telemetry

    val dotColor by animateColorAsState(
        targetValue = when (phase) {
            TunnelPhase.CONNECTED -> palette.signal
            TunnelPhase.CONNECTING -> palette.warning
            TunnelPhase.ERROR -> palette.danger
            TunnelPhase.DISCONNECTED -> palette.inkMuted
        },
        animationSpec = tween(if (reduceMotion) 150 else 200),
        label = "accessoryPillDot",
    )

    val title = when (phase) {
        TunnelPhase.CONNECTED -> strings.statusConnected
        TunnelPhase.CONNECTING -> strings.statusConnectingEllipsis
        TunnelPhase.ERROR -> strings.statusTunnelError
        TunnelPhase.DISCONNECTED -> strings.statusDisconnected
    }

    val nonConnectedMetric = when (phase) {
        TunnelPhase.CONNECTED -> ""
        TunnelPhase.CONNECTING -> strings.accessoryEstablishingTunnel
        TunnelPhase.ERROR -> strings.friendlyError(runtime.errorMessage)
        TunnelPhase.DISCONNECTED -> strings.accessoryTapToOpen
    }

    val metricStyle = remember {
        TextStyle(
            fontFamily = GeistSans,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontFeatureSettings = "tnum",
        )
    }
    val metricColor = palette.inkPrimary.copy(alpha = 0.65f)

    val pillMinHeight = if (isLandscape) 44.dp else 50.dp
    val pillVerticalPadding = if (isLandscape) 4.dp else 6.dp

    Box(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .widthIn(max = if (isLandscape) 360.dp else 420.dp)
            .fillMaxWidth()
            .heightIn(min = pillMinHeight)
            .chromeGlassSurface(
                reduceTransparency = reduceTransparency,
                increaseContrast = increaseContrast,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = pillMinHeight)
                    .clickable(
                        interactionSource = pillInteraction,
                        indication = null,
                        role = Role.Button,
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenTunnel()
                    }
                    .padding(start = 14.dp, end = 6.dp, top = pillVerticalPadding, bottom = pillVerticalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CalmStatusDot(
                    color = dotColor,
                    breathing = phase == TunnelPhase.CONNECTING && !reduceMotion,
                )

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = title,
                        fontFamily = GeistSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        color = palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (phase == TunnelPhase.CONNECTED) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${formatCompactUptime(snap.uptimeSecs)} · ",
                                style = metricStyle,
                                color = metricColor,
                                maxLines = 1,
                                softWrap = false,
                            )
                            DownArrowGlyph(
                                tint = metricColor,
                                modifier = Modifier.size(10.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = formatBytes(snap.bytesRx),
                                style = metricStyle,
                                color = metricColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Text(
                            text = nonConnectedMetric,
                            style = metricStyle,
                            color = metricColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .padding(end = 3.dp)
                    .size(44.dp)
                    .clickable(
                        interactionSource = actionInteraction,
                        indication = null,
                        role = Role.Button,
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isError) {
                            onReconnect()
                        } else {
                            onDisconnect()
                        }
                    }
                    .semantics {
                        contentDescription = if (isError) strings.cdReconnectTunnel else strings.cdDisconnectTunnel
                    },
                contentAlignment = Alignment.Center,
            ) {
                val buttonFill = if (palette.isDark) {
                    Color.White.copy(alpha = 0.12f)
                } else {
                    palette.inkPrimary.copy(alpha = 0.10f)
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .then(
                            if (reduceMotion) {
                                Modifier
                            } else {
                                Modifier.springPress(interactionSource = actionInteraction, pressedScale = 0.92f)
                            },
                        )
                        .clip(CircleShape)
                        .background(buttonFill),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isError) {
                        RefreshGlyph(
                            tint = palette.inkPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                    } else {
                        PowerGlyph(
                            tint = palette.inkPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun formatCompactUptime(totalSecs: Long): String {
    val safe = totalSecs.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return if (h > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.US, "%02d:%02d", m, s)
    }
}

// ── Floating Tab Bar ──

@Composable
internal fun FloatingLiquidGlassTabBar(
    activeTab: MainTab,
    tunnelPhase: TunnelPhase,
    pendingReconnect: Boolean,
    isLandscape: Boolean,
    reduceMotion: Boolean,
    reduceTransparency: Boolean,
    increaseContrast: Boolean,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    showSettingsBadge: Boolean = false,
) {
    val palette = DpiMobileThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val effectiveReduceMotion = reduceMotion || LocalReduceMotion.current
    val glassMode = LocalGlassMode.current
    val screenBackdrop = LocalGlassBackdropLayer.current
    val lightAngleState = LocalGlassLightAngle.current
    val perfTier = LocalPerfTier.current
    val tabs = MainTab.entries
    val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)

    val currentActiveTab by rememberUpdatedState(activeTab)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)

    val useRealGlass = !reduceTransparency &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        screenBackdrop != null &&
        perfTier != PerfTier.LOW &&
        glassMode != GlassMode.OFF
    val useLiquidDroplet = useRealGlass &&
        !effectiveReduceMotion &&
        perfTier == PerfTier.HIGH &&
        glassMode != GlassMode.FROSTED
    val tabBarContentBackdrop = rememberLayerBackdrop()
    val innerPadding = if (isLandscape) 3.dp else 4.dp

    BoxWithConstraints(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .widthIn(max = if (isLandscape) 360.dp else 420.dp)
            .fillMaxWidth()
            .height(if (isLandscape) 50.dp else 62.dp),
        contentAlignment = Alignment.Center,
    ) {
        val innerWidth = (maxWidth - innerPadding * 2).coerceAtLeast(0.dp)
        val innerHeight = (maxHeight - innerPadding * 2).coerceAtLeast(0.dp)
        val tabWidth = innerWidth / tabs.size
        val tabHeight = innerHeight
        val tabWidthPx = with(density) { tabWidth.toPx() }
        val maxLensOffsetPx = (tabWidthPx * (tabs.size - 1)).coerceAtLeast(0f)

        var dragLensOffsetPx by remember { mutableFloatStateOf(Float.NaN) }
        var draggedHoveredIndex by remember { mutableIntStateOf(selectedIndex) }
        var pressedTabIndex by remember { mutableIntStateOf(-1) }
        val isDragging = !dragLensOffsetPx.isNaN()
        val isPressingActive = pressedTabIndex == selectedIndex
        val targetOffset = tabWidth * selectedIndex
        val animatedLensOffset by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = if (effectiveReduceMotion) tween(150) else DpiMobileMotion.tabLensSpring,
            label = "tabLensOffset",
        )
        val effectiveLensOffset = if (isDragging) {
            with(density) { dragLensOffsetPx.toDp() }
        } else {
            animatedLensOffset
        }

        val travelFraction = if (!effectiveReduceMotion && !isDragging && tabWidth.value > 0f) {
            (abs(animatedLensOffset.value - targetOffset.value) / tabWidth.value).coerceIn(0f, 1f)
        } else {
            0f
        }

        // Lift the floating refractive liquid droplet while dragging, pressing,
        // or gliding between tabs — mirroring iOS 26 / Kyant LiquidBottomTabs.
        val dropletTargetLift = when {
            effectiveReduceMotion -> 0f
            isDragging -> 1f
            travelFraction > 0.04f -> (travelFraction * 1.45f).coerceIn(0.45f, 1f)
            isPressingActive -> 0.78f
            else -> 0f
        }
        val dropletLift by animateFloatAsState(
            targetValue = dropletTargetLift,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
            label = "tabDropletLift",
        )

        val dropletScaleX by animateFloatAsState(
            targetValue = when {
                effectiveReduceMotion -> 1f
                isDragging -> 1.15f
                travelFraction > 0.04f -> 1f + travelFraction * 0.12f
                isPressingActive -> 1.07f
                else -> 1f
            },
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 380f),
            label = "tabDropletScaleX",
        )
        val dropletScaleY by animateFloatAsState(
            targetValue = when {
                effectiveReduceMotion -> 1f
                isDragging -> 1.10f
                travelFraction > 0.04f -> 1f + travelFraction * 0.04f
                isPressingActive -> 1.05f
                else -> 1f
            },
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 380f),
            label = "tabDropletScaleY",
        )

        val showDroplet = useLiquidDroplet && dropletLift > 0.01f
        val visualActiveIndex = if (isDragging) draggedHoveredIndex else selectedIndex

        // Layer 1: Base Liquid Glass capsule + resting active pill + tab items.
        // Recorded into tabBarContentBackdrop only while the lifted droplet is
        // visible so there is zero extra offscreen recording cost at rest.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (showDroplet) {
                        Modifier.layerBackdrop(tabBarContentBackdrop)
                    } else {
                        Modifier
                    },
                )
                .chromeGlassSurface(
                    reduceTransparency = reduceTransparency,
                    increaseContrast = increaseContrast,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .pointerInput(tabs.size, tabWidthPx, isRtl) {
                        if (tabWidthPx <= 0f) return@pointerInput
                        var hoveredIdx = currentSelectedIndex
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                hoveredIdx = currentSelectedIndex
                                draggedHoveredIndex = currentSelectedIndex
                                val rawOffset = startOffset.x - tabWidthPx * 0.5f
                                dragLensOffsetPx = (if (isRtl) maxLensOffsetPx - rawOffset else rawOffset)
                                    .coerceIn(0f, maxLensOffsetPx)
                            },
                            onDragEnd = {
                                val target = tabs[hoveredIdx.coerceIn(0, tabs.lastIndex)]
                                if (target != currentActiveTab) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentOnSelect(target)
                                }
                                dragLensOffsetPx = Float.NaN
                            },
                            onDragCancel = {
                                dragLensOffsetPx = Float.NaN
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val x = change.position.x
                                val rawOffset = x - tabWidthPx * 0.5f
                                dragLensOffsetPx = (if (isRtl) maxLensOffsetPx - rawOffset else rawOffset)
                                    .coerceIn(0f, maxLensOffsetPx)
                                val rawIdx = (x / tabWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                                val nextIdx = if (isRtl) tabs.lastIndex - rawIdx else rawIdx
                                if (nextIdx != hoveredIdx) {
                                    hoveredIdx = nextIdx
                                    draggedHoveredIndex = nextIdx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                        )
                    },
            ) {
                // Resting active tab glass pill (fades seamlessly into the lifted
                // optical droplet when pressing, dragging, or switching tabs).
                val restingAlpha = if (useLiquidDroplet) (1f - dropletLift).coerceIn(0f, 1f) else 1f
                if (restingAlpha > 0.01f) {
                    val restingFill = when {
                        reduceTransparency -> palette.surfaceRaised
                        palette.isDark -> Color.White.copy(alpha = 0.13f * restingAlpha)
                        else -> Color.White.copy(alpha = 0.72f * restingAlpha)
                    }
                    val restingBorderBrush = remember(palette.isDark, restingAlpha, reduceTransparency) {
                        if (reduceTransparency) {
                            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        } else if (palette.isDark) {
                            Brush.verticalGradient(
                                0.0f to Color.White.copy(alpha = 0.28f * restingAlpha),
                                0.5f to Color.White.copy(alpha = 0.06f * restingAlpha),
                                1.0f to Color.White.copy(alpha = 0.14f * restingAlpha),
                            )
                        } else {
                            Brush.verticalGradient(
                                0.0f to Color.White.copy(alpha = 0.90f * restingAlpha),
                                0.5f to Color(0xFF2E4059).copy(alpha = 0.06f * restingAlpha),
                                1.0f to Color(0xFF2E4059).copy(alpha = 0.14f * restingAlpha),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(effectiveLensOffset.roundToPx(), 0) }
                            .width(tabWidth)
                            .height(tabHeight)
                            .clip(CircleShape)
                            .background(restingFill)
                            .border(width = 0.75.dp, brush = restingBorderBrush, shape = CircleShape),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val statusDotColor = when {
                            tab == MainTab.TUNNEL && tunnelPhase == TunnelPhase.CONNECTED ->
                                if (pendingReconnect) palette.warning else palette.signal
                            tab == MainTab.SETTINGS && showSettingsBadge ->
                                palette.accent
                            else -> null
                        }
                        FloatingTabBarItem(
                            tab = tab,
                            selected = index == visualActiveIndex,
                            statusDotColor = statusDotColor,
                            isLandscape = isLandscape,
                            reduceMotion = effectiveReduceMotion,
                            onPressChanged = { pressed ->
                                if (pressed) {
                                    pressedTabIndex = index
                                } else if (pressedTabIndex == index) {
                                    pressedTabIndex = -1
                                }
                            },
                            onSelect = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(tab)
                            },
                        )
                    }
                }
            }
        }

        // Layer 2: Lifted interactive Liquid Glass droplet overlay.
        // Refracts and magnifies the tab bar icons & labels directly beneath it
        // with RGB chromatic dispersion, directional specular bevel, and jelly
        // scale locked via drawBackdrop's layerBlock (InverseLayerScope).
        if (showDroplet) {
            val isDark = palette.isDark
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(effectiveLensOffset.roundToPx(), 0) }
                        .width(tabWidth)
                        .height(tabHeight)
                        .drawBackdrop(
                            backdrop = tabBarContentBackdrop,
                            shape = { CircleShape },
                            effects = {
                                lens(
                                    refractionHeight = 11.dp.toPx() * dropletLift,
                                    refractionAmount = 18.dp.toPx() * dropletLift,
                                    depthEffect = true,
                                    chromaticAberration = true,
                                    dispersionIntensity = 1.0f,
                                )
                            },
                            highlight = {
                                liquidGlassHighlight(
                                    isDark = isDark,
                                    isFrosted = false,
                                    isClear = true,
                                    angle = lightAngleState.value,
                                    alpha = dropletLift,
                                )
                            },
                            shadow = {
                                Shadow(
                                    radius = 14.dp,
                                    offset = DpOffset(0.dp, 4.dp),
                                    color = Color.Black.copy(alpha = (if (isDark) 0.42f else 0.16f) * dropletLift),
                                )
                            },
                            innerShadow = {
                                InnerShadow(
                                    radius = 6.dp * dropletLift,
                                    offset = DpOffset(0.dp, 1.dp),
                                    color = Color.White.copy(alpha = (if (isDark) 0.22f else 0.55f) * dropletLift),
                                    blendMode = if (isDark) BlendMode.Plus else DrawScope.DefaultBlendMode,
                                )
                            },
                            layerBlock = {
                                scaleX = dropletScaleX
                                scaleY = dropletScaleY
                            },
                            onDrawSurface = {
                                drawRect(
                                    color = Color.White.copy(
                                        alpha = (if (isDark) 0.06f else 0.12f) * dropletLift,
                                    ),
                                )
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun RowScope.FloatingTabBarItem(
    tab: MainTab,
    selected: Boolean,
    statusDotColor: Color?,
    isLandscape: Boolean,
    reduceMotion: Boolean,
    onPressChanged: (Boolean) -> Unit,
    onSelect: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val tabLabel = tab.label(strings)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(isPressed) {
        onPressChanged(isPressed)
    }
    DisposableEffect(Unit) {
        onDispose { onPressChanged(false) }
    }
    val tint by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.inkMuted,
        animationSpec = tween(if (reduceMotion) 150 else 180),
        label = "tabTint",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected && !reduceMotion) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "tabIconScale",
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(CircleShape)
            .then(
                if (reduceMotion) {
                    Modifier
                } else {
                    Modifier.springPress(interactionSource = interactionSource, pressedScale = 0.95f)
                },
            )
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = {
                    if (!selected) {
                        onSelect()
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isLandscape) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    MinimalTabIcon(
                        kind = tab.icon,
                        tint = tint,
                        filled = selected,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                    )
                    if (statusDotColor != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-2).dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusDotColor),
                        )
                    }
                }
                Text(
                    text = tabLabel,
                    style = DpiMobileTextStyles.tabLabel.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = tint,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.graphicsLayer {
                    val s = if (selected) 1f else 0.98f
                    scaleX = s
                    scaleY = s
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    MinimalTabIcon(
                        kind = tab.icon,
                        tint = tint,
                        filled = selected,
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                    )
                    if (statusDotColor != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-3).dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusDotColor),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tabLabel,
                    style = DpiMobileTextStyles.tabLabel.copy(
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = tint,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

// ── Chrome Glyphs ──

@Composable
private fun CalmStatusDot(
    color: Color,
    breathing: Boolean,
    modifier: Modifier = Modifier,
) {
    val dotAlpha = if (breathing) {
        val infinite = rememberInfiniteTransition(label = "calmStatusDotBreathe")
        val animated by infinite.animateFloat(
            initialValue = 1f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "calmStatusDotAlpha",
        )
        animated
    } else {
        1f
    }

    Box(
        modifier = modifier
            .size(8.dp)
            .graphicsLayer { alpha = dotAlpha }
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun CloseGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 1.75.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width, 0f),
            end = Offset(0f, size.height),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun DownArrowGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val headPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.4.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.14f),
            end = Offset(w * 0.50f, h * 0.84f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        headPath.reset()
        headPath.moveTo(w * 0.22f, h * 0.56f)
        headPath.lineTo(w * 0.50f, h * 0.84f)
        headPath.lineTo(w * 0.78f, h * 0.56f)
        drawPath(path = headPath, color = tint, style = stroke)
    }
}

@Composable
private fun RefreshGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val arrowPath = remember { Path() }
    Canvas(modifier = modifier) {
        val strokeWidth = 1.75.dp.toPx()
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val radius = ((minOf(size.width, size.height) - strokeWidth * 2f) * 0.44f).coerceAtLeast(1f)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawArc(
            color = tint,
            startAngle = 30f,
            sweepAngle = 295f,
            useCenter = false,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2f, radius * 2f),
            style = stroke,
        )

        val tipAngle = -35.0 * PI / 180.0
        val tx = cx + (radius * cos(tipAngle)).toFloat()
        val ty = cy + (radius * sin(tipAngle)).toFloat()
        val backAngle = tipAngle + PI * 1.5
        val barbSpread = 42.0 * PI / 180.0
        val barbLen = radius * 0.46f

        val b1x = tx + (barbLen * cos(backAngle - barbSpread)).toFloat()
        val b1y = ty + (barbLen * sin(backAngle - barbSpread)).toFloat()
        val b2x = tx + (barbLen * cos(backAngle + barbSpread)).toFloat()
        val b2y = ty + (barbLen * sin(backAngle + barbSpread)).toFloat()

        arrowPath.reset()
        arrowPath.moveTo(b1x, b1y)
        arrowPath.lineTo(tx, ty)
        arrowPath.lineTo(b2x, b2y)
        drawPath(path = arrowPath, color = tint, style = stroke)
    }
}

@Composable
private fun PowerGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.75.dp.toPx()
        val inset = strokeWidth * 0.7f
        val arcSize = Size(
            width = (size.width - inset * 2f).coerceAtLeast(1f),
            height = (size.height - inset * 2f).coerceAtLeast(1f),
        )
        drawArc(
            color = tint,
            startAngle = -52f,
            sweepAngle = 284f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, inset * 0.45f),
            end = Offset(size.width * 0.5f, size.height * 0.48f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
