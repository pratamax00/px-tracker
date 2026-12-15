package com.pratamax.pxtracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PxTrackerLogoMark(
    size: Dp = 92.dp,
    cornerRadius: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val scaleFactor = size.value / 92f
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Black)
            .border(1.dp, Color(0xFF262626), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(
                modifier = Modifier.size(
                    width = (56f * scaleFactor).dp,
                    height = (40f * scaleFactor).dp
                )
            ) {
                val sx = this.size.width / 60f
                val sy = this.size.height / 42f

                // P (with even-odd counter hole)
                val pPath = Path().apply {
                    fillType = PathFillType.EvenOdd
                    moveTo(0f * sx, 0f * sy)
                    lineTo(20f * sx, 0f * sy)
                    cubicTo(27.5f * sx, 0f * sy, 31f * sx, 4.5f * sy, 31f * sx, 11.5f * sy)
                    cubicTo(31f * sx, 18.5f * sy, 27.5f * sx, 23f * sy, 20f * sx, 23f * sy)
                    lineTo(9f * sx, 23f * sy)
                    lineTo(9f * sx, 42f * sy)
                    lineTo(0f * sx, 42f * sy)
                    close()

                    moveTo(9f * sx, 7.5f * sy)
                    lineTo(18.5f * sx, 7.5f * sy)
                    cubicTo(21.5f * sx, 7.5f * sy, 22.8f * sx, 9f * sy, 22.8f * sx, 11.5f * sy)
                    cubicTo(22.8f * sx, 14f * sy, 21.5f * sx, 15.5f * sy, 18.5f * sx, 15.5f * sy)
                    lineTo(9f * sx, 15.5f * sy)
                    close()
                }
                drawPath(pPath, Color.White)

                // X main diagonal
                val xMain = Path().apply {
                    moveTo(31f * sx, 0f * sy)
                    lineTo(40.5f * sx, 0f * sy)
                    lineTo(60f * sx, 42f * sy)
                    lineTo(50.5f * sx, 42f * sy)
                    close()
                }
                drawPath(xMain, Color.White)

                // X top wing (#D4D4D8)
                val xTop = Path().apply {
                    moveTo(50.5f * sx, 0f * sy)
                    lineTo(60f * sx, 0f * sy)
                    lineTo(51.8f * sx, 17.6f * sy)
                    lineTo(47.1f * sx, 7.3f * sy)
                    close()
                }
                drawPath(xTop, Color(0xFFD4D4D8))

                // X bottom wing (#D4D4D8)
                val xBot = Path().apply {
                    moveTo(39.2f * sx, 24.4f * sy)
                    lineTo(43.9f * sx, 34.7f * sy)
                    lineTo(40.5f * sx, 42f * sy)
                    lineTo(31f * sx, 42f * sy)
                    close()
                }
                drawPath(xBot, Color(0xFFD4D4D8))
            }

            Spacer(Modifier.height((6f * scaleFactor).dp))

            Text(
                text = "TRACKER",
                color = Color(0xFFD4D4D8),
                fontSize = (8.8f * scaleFactor).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (2.2f * scaleFactor).sp
            )
        }
    }
}

object PxIcons {
    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private val stroke = SolidColor(Color.White)

    val Home: ImageVector by lazy {
        icon("Home") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 10.5f); lineTo(12f, 3f); lineTo(21f, 10.5f)
                moveTo(5f, 9.5f); lineTo(5f, 20f); lineTo(19f, 20f); lineTo(19f, 9.5f)
                moveTo(9.5f, 20f); lineTo(9.5f, 14f); lineTo(14.5f, 14f); lineTo(14.5f, 20f)
            }
        }
    }

    val Wallet: ImageVector by lazy {
        icon("Wallet") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 7f); lineTo(21f, 7f); lineTo(21f, 19f); lineTo(3f, 19f); close()
                moveTo(3f, 11f); lineTo(21f, 11f)
                moveTo(15.5f, 15f); lineTo(18f, 15f)
            }
        }
    }

    val Receipt: ImageVector by lazy {
        icon("Receipt") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 3f); lineTo(19f, 3f); lineTo(19f, 21f); lineTo(16f, 19f); lineTo(12f, 21f); lineTo(8f, 19f); lineTo(5f, 21f); close()
                moveTo(8.5f, 8f); lineTo(15.5f, 8f)
                moveTo(8.5f, 12f); lineTo(15.5f, 12f)
                moveTo(8.5f, 16f); lineTo(12.5f, 16f)
            }
        }
    }

    val Analytics: ImageVector by lazy {
        icon("Analytics") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(5f, 19f); lineTo(5f, 13f)
                moveTo(10f, 19f); lineTo(10f, 7f)
                moveTo(15f, 19f); lineTo(15f, 11f)
                moveTo(20f, 19f); lineTo(20f, 5f)
            }
        }
    }

    val Mic: ImageVector by lazy {
        icon("Mic") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 6f); lineTo(9f, 12f); arcTo(3f, 3f, 0f, false, false, 15f, 12f); lineTo(15f, 6f); arcTo(3f, 3f, 0f, false, false, 9f, 6f)
                moveTo(5f, 11f); arcTo(7f, 7f, 0f, false, false, 19f, 11f)
                moveTo(12f, 18f); lineTo(12f, 21f)
                moveTo(8.5f, 21f); lineTo(15.5f, 21f)
            }
        }
    }

    val Camera: ImageVector by lazy {
        icon("Camera") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 8f); lineTo(8f, 8f); lineTo(9.5f, 5.5f); lineTo(14.5f, 5.5f); lineTo(16f, 8f); lineTo(20f, 8f); lineTo(20f, 19f); lineTo(4f, 19f); close()
                moveTo(12f, 10.5f); arcTo(3f, 3f, 0f, true, false, 12f, 16.5f); arcTo(3f, 3f, 0f, true, false, 12f, 10.5f)
            }
        }
    }

    val Swap: ImageVector by lazy {
        icon("Swap") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 9f); lineTo(20f, 9f); lineTo(16f, 5f)
                moveTo(20f, 15f); lineTo(4f, 15f); lineTo(8f, 19f)
            }
        }
    }

    val Eye: ImageVector by lazy {
        icon("Eye") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2f, 12f); quadTo(12f, 4f, 22f, 12f); quadTo(12f, 20f, 2f, 12f)
                moveTo(12f, 9.5f); arcTo(2.5f, 2.5f, 0f, true, false, 12f, 14.5f); arcTo(2.5f, 2.5f, 0f, true, false, 12f, 9.5f)
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        icon("EyeOff") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 3f); lineTo(21f, 21f)
                moveTo(4f, 10f); quadTo(12f, 5f, 20f, 12f)
                moveTo(4f, 14f); quadTo(12f, 19f, 19f, 14f)
            }
        }
    }

    val ArrowDownLeft: ImageVector by lazy {
        icon("ArrowDownLeft") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17f, 7f); lineTo(7f, 17f)
                moveTo(15f, 17f); lineTo(7f, 17f); lineTo(7f, 9f)
            }
        }
    }

    val ArrowUpRight: ImageVector by lazy {
        icon("ArrowUpRight") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7f, 17f); lineTo(17f, 7f)
                moveTo(9f, 7f); lineTo(17f, 7f); lineTo(17f, 15f)
            }
        }
    }

    val Donut: ImageVector by lazy {
        icon("Donut") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 3f); arcTo(9f, 9f, 0f, true, false, 21f, 12f)
                moveTo(12f, 3f); lineTo(12f, 8f)
                moveTo(21f, 12f); lineTo(16f, 12f)
            }
        }
    }

    val DoubleChevronRight: ImageVector by lazy {
        icon("DoubleChevronRight") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 7f); lineTo(11f, 12f); lineTo(6f, 17f)
                moveTo(13f, 7f); lineTo(18f, 12f); lineTo(13f, 17f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        icon("Bell") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 16f); lineTo(6f, 16f); lineTo(7.5f, 14f); lineTo(7.5f, 10f)
                arcTo(4.5f, 4.5f, 0f, false, true, 16.5f, 10f); lineTo(16.5f, 14f); close()
                moveTo(10f, 19f); arcTo(2f, 2f, 0f, false, false, 14f, 19f)
            }
        }
    }
}
