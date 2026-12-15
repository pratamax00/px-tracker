package com.pratamax.pxtracker.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

object MotionTokens {
    val SpringExpressiveFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 420f
    )

    val SpringExpressiveDp: SpringSpec<Dp> = spring(
        dampingRatio = 0.72f,
        stiffness = 420f
    )

    val SpringWalletFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 360f
    )

    val SpringWalletDp: SpringSpec<Dp> = spring(
        dampingRatio = 0.78f,
        stiffness = 360f
    )

    val SpringSheetOffset: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.82f,
        stiffness = 380f
    )

    val SpringBouncyFloat: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}
