package com.pratamax.pxtracker.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.core.updater.ReleaseInfo
import com.pratamax.pxtracker.data.PeriodFilter
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings
import com.pratamax.pxtracker.ui.theme.MotionTokens
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 12.dp,
    fillColor: Color? = null,
    content: @Composable () -> Unit
) {
    val colors = LocalPxColors.current
    val baseFill = fillColor ?: colors.glassSurface
    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.55f),
            Color.Transparent
        )
    )
    Box(
        modifier = modifier
            .shadow(elevation = elevation, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(baseFill)
            .background(sheenBrush)
            .border(1.dp, colors.glassBorder, shape)
    ) {
        content()
    }
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    highlight: Boolean = false
) {
    val colors = LocalPxColors.current
    val bg = if (highlight) colors.primaryCta else colors.glassSurface
    val tint = if (highlight) colors.onPrimaryCta else colors.textPrimary
    Box(
        modifier = modifier
            .size(size)
            .bounceClick(pressedScale = 0.90f, onClick = onClick)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (highlight) Color.Transparent else colors.glassBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun LiquidGlassBottomNav(
    currentPage: Int,
    pageOffsetFraction: Float,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val haptics = LocalHapticFeedback.current

    val items = listOf(
        Pair(PxIcons.Home, strings.navHome),
        Pair(PxIcons.Wallet, strings.navWallet),
        Pair(PxIcons.Receipt, strings.navActivity),
        Pair(PxIcons.Analytics, strings.navAnalytics)
    )

    val continuousIndex = (currentPage + pageOffsetFraction).coerceIn(0f, (items.size - 1).toFloat())
    val dragVelocityStretch = (1f + abs(pageOffsetFraction) * 0.16f).coerceAtMost(1.16f)

    LiquidGlassSurface(
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(30.dp),
        elevation = 16.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        ) {
            val slotWidth = maxWidth / items.size
            val indicatorOffsetX by animateDpAsState(
                targetValue = slotWidth * continuousIndex,
                animationSpec = MotionTokens.SpringExpressiveDp,
                label = "navPillOffset"
            )

            // Morphing liquid glass active pill
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffsetX)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = dragVelocityStretch
                        scaleY = 1f - (dragVelocityStretch - 1f) * 0.25f
                    }
                    .clip(RoundedCornerShape(25.dp))
                    .background(colors.primaryCta)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { index, (icon, label) ->
                    val isSelected = currentPage == index
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 0.94f,
                        animationSpec = MotionTokens.SpringExpressiveFloat,
                        label = "navIconScale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(25.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(index)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) colors.onPrimaryCta else colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                color = if (isSelected) colors.onPrimaryCta else colors.textSecondary,
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class QuickEntryAction { VOICE, RECEIPT, MANUAL }

@Composable
fun ExpressiveDualFabOverlay(
    speedDialOpen: Boolean,
    onToggleSpeedDial: (Boolean) -> Unit,
    onAction: (QuickEntryAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var radialActive by remember { mutableStateOf(false) }
    var hoveredRadialIndex by remember { mutableIntStateOf(-1) }
    var dragAccum by remember { mutableStateOf(Offset.Zero) }

    // Radial target offsets relative to FAB center (in dp):
    // 0: Voice (top), 1: Receipt (top-left), 2: Manual (left)
    val radialTargetsDp = remember {
        listOf(
            Offset(-6f, -108f),   // Voice
            Offset(-78f, -78f),   // Receipt
            Offset(-110f, -6f)    // Manual
        )
    }

    val fabRotation by animateFloatAsState(
        targetValue = if (speedDialOpen) 45f else 0f,
        animationSpec = MotionTokens.SpringExpressiveFloat,
        label = "fabRotate"
    )
    val fabScale by animateFloatAsState(
        targetValue = if (radialActive) 0.90f else 1f,
        animationSpec = MotionTokens.SpringExpressiveFloat,
        label = "fabScale"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Dim Scrim when speed-dial or radial hold is open
        AnimatedVisibility(
            visible = speedDialOpen || radialActive,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onToggleSpeedDial(false) }
            )
        }

        // Tap Speed-Dial Chips (Staggered Spring)
        AnimatedVisibility(
            visible = speedDialOpen && !radialActive,
            enter = fadeIn(tween(140)) + slideInVertically(MotionTokens.SpringSheetOffset) { it / 2 },
            exit = fadeOut(tween(120)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 92.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpeedDialChip(
                    label = strings.voiceEntry,
                    icon = PxIcons.Mic,
                    accentColor = Color(0xFF0284C7),
                    onClick = {
                        onToggleSpeedDial(false)
                        onAction(QuickEntryAction.VOICE)
                    }
                )
                SpeedDialChip(
                    label = strings.receiptScan,
                    icon = PxIcons.Camera,
                    accentColor = colors.glassSurface,
                    onClick = {
                        onToggleSpeedDial(false)
                        onAction(QuickEntryAction.RECEIPT)
                    }
                )
                SpeedDialChip(
                    label = strings.manualEntry,
                    icon = Icons.Filled.Edit,
                    accentColor = colors.glassSurface,
                    onClick = {
                        onToggleSpeedDial(false)
                        onAction(QuickEntryAction.MANUAL)
                    }
                )
            }
        }

        // Long-Press Radial Gesture Menu ("Geser untuk memilih")
        AnimatedVisibility(
            visible = radialActive,
            enter = fadeIn(tween(120)) + scaleIn(MotionTokens.SpringExpressiveFloat, initialScale = 0.6f),
            exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.6f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 20.dp)
        ) {
            Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                val tooltip = when (hoveredRadialIndex) {
                    0 -> strings.voiceEntry
                    1 -> strings.receiptScan
                    2 -> strings.manualEntry
                    else -> strings.dragToSelect
                }
                Box(
                    modifier = Modifier
                        .offset(x = (-78).dp, y = (-154).dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassSurface)
                        .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tooltip,
                        color = colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                val radialIcons = listOf(PxIcons.Mic, PxIcons.Camera, Icons.Filled.Edit)
                val radialColors = listOf(Color(0xFF0284C7), Color(0xFF0D9488), Color(0xFF334155))
                radialTargetsDp.forEachIndexed { idx, dpOffset ->
                    val hovered = hoveredRadialIndex == idx
                    val targetScale by animateFloatAsState(
                        targetValue = if (hovered) 1.28f else 1f,
                        animationSpec = MotionTokens.SpringBouncyFloat,
                        label = "radialScale$idx"
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = dpOffset.x.dp, y = dpOffset.y.dp)
                            .size(50.dp)
                            .graphicsLayer {
                                scaleX = targetScale
                                scaleY = targetScale
                            }
                            .shadow(10.dp, CircleShape)
                            .clip(CircleShape)
                            .background(if (hovered) colors.primaryCta else radialColors[idx])
                            .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = radialIcons[idx],
                            contentDescription = null,
                            tint = if (hovered) colors.onPrimaryCta else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Main Expressive FAB "+"
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 20.dp)
                .size(60.dp)
                .graphicsLayer {
                    scaleX = fabScale
                    scaleY = fabScale
                }
                .shadow(16.dp, CircleShape, ambientColor = colors.primaryCta, spotColor = colors.primaryCta)
                .clip(CircleShape)
                .background(colors.primaryCta)
                .pointerInput(speedDialOpen) {
                    detectTapGestures(
                        onTap = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleSpeedDial(!speedDialOpen)
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleSpeedDial(false)
                            radialActive = true
                            hoveredRadialIndex = -1
                            dragAccum = Offset.Zero
                        },
                        onDragCancel = {
                            radialActive = false
                            hoveredRadialIndex = -1
                            dragAccum = Offset.Zero
                        },
                        onDragEnd = {
                            val chosen = hoveredRadialIndex
                            radialActive = false
                            hoveredRadialIndex = -1
                            dragAccum = Offset.Zero
                            when (chosen) {
                                0 -> onAction(QuickEntryAction.VOICE)
                                1 -> onAction(QuickEntryAction.RECEIPT)
                                2 -> onAction(QuickEntryAction.MANUAL)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragAccum += dragAmount
                            val dragDp = Offset(
                                with(density) { dragAccum.x.toDp().value },
                                with(density) { dragAccum.y.toDp().value }
                            )
                            var bestIdx = -1
                            var bestDist = 52f
                            radialTargetsDp.forEachIndexed { idx, target ->
                                val d = hypot(dragDp.x - target.x, dragDp.y - target.y)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestIdx = idx
                                }
                            }
                            if (bestIdx != hoveredRadialIndex) {
                                hoveredRadialIndex = bestIdx
                                if (bestIdx >= 0) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add",
                tint = colors.onPrimaryCta,
                modifier = Modifier
                    .size(28.dp)
                    .graphicsLayer { rotationZ = fabRotation }
            )
        }
    }
}

@Composable
private fun SpeedDialChip(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = LocalPxColors.current
    val isAccent = accentColor != colors.glassSurface
    LiquidGlassSurface(
        shape = RoundedCornerShape(22.dp),
        elevation = 10.dp,
        fillColor = accentColor,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isAccent) Color.White else colors.textPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = if (isAccent) Color.White else colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun AnimatedRupiahText(
    amount: Long,
    masked: Boolean,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Bold,
    withSign: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedVal by animateFloatAsState(
        targetValue = amount.toFloat(),
        animationSpec = MotionTokens.SpringExpressiveFloat,
        label = "animatedRupiah"
    )
    AnimatedContent(
        targetState = masked,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        label = "maskCrossfade",
        modifier = modifier
    ) { isMasked ->
        Text(
            text = Formatters.formatRupiah(
                amount = animatedVal.roundToInt().toLong(),
                withSign = withSign,
                masked = isMasked
            ),
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PeriodDropdownOverlay(
    visible: Boolean,
    selected: PeriodFilter,
    onSelect: (PeriodFilter) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val options = remember { Formatters.recentPeriodOptions(12) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)) + scaleIn(MotionTokens.SpringExpressiveFloat, initialScale = 0.88f),
        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.92f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .padding(top = 74.dp)
                    .width(230.dp)
                    .height(340.dp)
                    .clickable(enabled = false, onClick = {}),
                shape = RoundedCornerShape(24.dp),
                elevation = 20.dp
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(options) { option ->
                        val active = option == selected
                        val label = if (option.isAll) strings.allPeriods else Formatters.formatMonthYear(option.year!!, option.month!!)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) colors.primaryCta else Color.Transparent)
                                .clickable {
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (active) colors.onPrimaryCta else colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingUpdateBanner(
    release: ReleaseInfo,
    isDownloading: Boolean,
    downloadProgress: Float,
    onInstallClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PX-Tracker ${release.tagName}",
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = release.changelog,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primaryCta)
                        .clickable(enabled = !isDownloading, onClick = onInstallClick)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (isDownloading) "${(downloadProgress * 100).roundToInt()}%" else "Perbarui",
                        color = colors.onPrimaryCta,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (!isDownloading) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.elevated)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "×",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        if (isDownloading) {
            LinearProgressIndicator(
                progress = { downloadProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = colors.primaryCta,
                trackColor = colors.elevated
            )
        }
    }
}
