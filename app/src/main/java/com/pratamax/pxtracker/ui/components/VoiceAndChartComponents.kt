package com.pratamax.pxtracker.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.MotionTokens
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun VoiceAuroraWaveCanvas(
    amplitude: Float, // 0f..1f
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "auroraWave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val smoothAmp by animateFloatAsState(
        targetValue = amplitude.coerceIn(0.15f, 1f),
        animationSpec = MotionTokens.SpringExpressiveFloat,
        label = "waveAmp"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h * 0.55f

        val layers = listOf(
            Triple(Color(0x550284C7), 22f, 1.0f),
            Triple(Color(0x9938BDF8), 11f, 1.35f),
            Triple(Color(0xD9A5F3FC), 5f, 1.7f),
            Triple(Color(0xF2FFFFFF), 2.5f, 2.0f)
        )

        layers.forEachIndexed { idx, (color, strokePx, freq) ->
            val path = Path()
            val steps = 48
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = t * w
                val envelope = sin(t * PI).toFloat()
                val y = midY +
                    sin(t * PI.toFloat() * 2.4f * freq + phase + idx * 0.7f) *
                    (h * 0.34f * smoothAmp * envelope)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun SlideToSaveButton(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var rawDragPx by remember { mutableFloatStateOf(0f) }
    var triggered by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(colors.elevated)
            .border(1.dp, colors.glassBorder, RoundedCornerShape(28.dp))
            .padding(4.dp)
    ) {
        val thumbSize = 48.dp
        val maxSlidePx = with(density) { (maxWidth - thumbSize).toPx().coerceAtLeast(1f) }
        val targetOffset = if (triggered) maxSlidePx else rawDragPx.coerceIn(0f, maxSlidePx)
        val animatedOffset by animateFloatAsState(
            targetValue = targetOffset,
            animationSpec = MotionTokens.SpringExpressiveFloat,
            label = "slideThumb"
        )
        val progress = (animatedOffset / maxSlidePx).coerceIn(0f, 1f)

        // Progressive glow fill
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction = (0.18f + progress * 0.82f).coerceIn(0.18f, 1f))
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.income.copy(alpha = 0.15f + progress * 0.45f),
                            colors.primaryCta.copy(alpha = 0.08f + progress * 0.20f)
                        )
                    )
                )
        )

        // Label
        Text(
            text = label,
            color = colors.textSecondary.copy(alpha = (1f - progress * 1.1f).coerceIn(0f, 1f)),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 36.dp)
        )

        // Draggable thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .size(thumbSize)
                .clip(CircleShape)
                .background(if (progress > 0.85f) colors.income else colors.primaryCta)
                .pointerInput(maxSlidePx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (rawDragPx / maxSlidePx >= 0.78f && !triggered) {
                                triggered = true
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmed()
                            } else {
                                rawDragPx = 0f
                            }
                        },
                        onDragCancel = {
                            if (!triggered) rawDragPx = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (!triggered) {
                                rawDragPx = (rawDragPx + dragAmount).coerceIn(0f, maxSlidePx)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PxIcons.DoubleChevronRight,
                contentDescription = label,
                tint = colors.onPrimaryCta,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

data class CategorySlice(
    val categoryId: String,
    val name: String,
    val amount: Long,
    val count: Int,
    val color: Color
)

@Composable
fun AnimatedDonutChart(
    slices: List<CategorySlice>,
    centerLabel: String,
    totalAmount: Long,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val total = slices.sumOf { it.amount }.coerceAtLeast(1L)
    val sweepProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650),
        label = "donutSweep"
    )

    Box(
        modifier = modifier.size(204.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 26.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)

            if (slices.isEmpty() || totalAmount <= 0L) {
                drawArc(
                    color = colors.elevated,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                )
            } else {
                var startAngle = -90f
                val gapDeg = if (slices.size > 1) 2.5f else 0f
                slices.forEach { slice ->
                    val fraction = slice.amount.toFloat() / total.toFloat()
                    val sweep = (fraction * 360f * sweepProgress - gapDeg).coerceAtLeast(2f)
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                    )
                    startAngle += fraction * 360f * sweepProgress
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                color = colors.textSecondary,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = Formatters.formatRupiah(totalAmount),
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AnimatedBarChart(
    slices: List<CategorySlice>,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val maxVal = slices.maxOfOrNull { it.amount }?.coerceAtLeast(1L) ?: 1L

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        slices.take(5).forEach { slice ->
            val ratio by animateFloatAsState(
                targetValue = (slice.amount.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f),
                animationSpec = MotionTokens.SpringExpressiveFloat,
                label = "bar${slice.categoryId}"
            )
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = slice.name,
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = Formatters.formatRupiah(slice.amount),
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(colors.elevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(ratio)
                            .clip(RoundedCornerShape(5.dp))
                            .background(slice.color)
                    )
                }
            }
        }
    }
}
