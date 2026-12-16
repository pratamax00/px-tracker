package com.pratamax.pxtracker.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.CardPresets
import com.pratamax.pxtracker.ui.theme.MotionTokens

@Composable
fun WalletCardStack(
    accounts: List<Account>,
    balances: Map<String, Long>,
    isBalanceHidden: Boolean,
    expanded: Boolean = false,
    onCardClick: (Account) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var pullExpandPx by remember { mutableFloatStateOf(0f) }

    val animatedExtraGap by animateDpAsState(
        targetValue = (pullExpandPx / 16f).coerceIn(0f, 36f).dp,
        animationSpec = MotionTokens.SpringWalletDp,
        label = "walletStackSpread"
    )

    val cardHeight = 180.dp
    val baseStep by animateDpAsState(
        targetValue = (if (expanded) 192.dp else 60.dp) + animatedExtraGap,
        animationSpec = MotionTokens.SpringWalletDp,
        label = "walletBaseStep"
    )
    val totalHeight = if (accounts.isEmpty()) 140.dp else cardHeight + baseStep * (accounts.size - 1)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .pointerInput(accounts.size, expanded) {
                if (!expanded) {
                    detectVerticalDragGestures(
                        onDragEnd = { pullExpandPx = 0f },
                        onDragCancel = { pullExpandPx = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            pullExpandPx = (pullExpandPx + dragAmount).coerceIn(0f, 520f)
                        }
                    )
                }
            }
    ) {
        accounts.forEachIndexed { index, account ->
            val yOffset by animateDpAsState(
                targetValue = baseStep * index,
                animationSpec = MotionTokens.SpringWalletDp,
                label = "cardY$index"
            )
            val cardScale by animateFloatAsState(
                targetValue = if (expanded) 1f else (1f - ((accounts.size - 1 - index) * 0.012f).coerceAtMost(0.06f)),
                animationSpec = MotionTokens.SpringWalletFloat,
                label = "cardScale$index"
            )
            WalletCardVisual(
                account = account,
                balance = balances[account.id] ?: account.initialBalance,
                isBalanceHidden = isBalanceHidden,
                height = cardHeight,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = yOffset)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .bounceClick(pressedScale = 0.97f) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCardClick(account)
                    }
            )
        }
    }
}

@Composable
fun WalletCardVisual(
    account: Account,
    balance: Long,
    isBalanceHidden: Boolean,
    height: Dp = 184.dp,
    modifier: Modifier = Modifier
) {
    val preset = CardPresets.byCode(
        if (account.designPreset == "AUTO") account.providerCode else account.designPreset
    )
    val startColor = account.customColorHex?.let { Color(it) } ?: Color(preset.primaryColorHex)
    val endColor = account.customColorHex?.let { Color(it).copy(alpha = 0.78f) } ?: Color(preset.secondaryColorHex)
    val textColor = if (account.customColorHex != null || preset.lightText) Color.White else Color(0xFF064E3B)

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .height(height)
            .shadow(14.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(startColor, endColor),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 500f)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.24f), shape)
    ) {
        // Subtle Apple Wallet-style decorative geometric arcs
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.height * 0.85f,
                center = Offset(size.width * 0.85f, size.height * 0.95f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.height * 0.55f,
                center = Offset(size.width * 0.12f, size.height * 0.1f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = account.name.ifBlank { preset.displayName },
                    color = textColor,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = Formatters.formatRupiah(balance, masked = isBalanceHidden),
                    color = textColor.copy(alpha = 0.94f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // EMV Chip visual
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 25.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFDE68A), Color(0xFFF59E0B))
                            )
                        )
                        .border(0.8.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                )
                Text(
                    text = account.type.labelId.uppercase(),
                    color = textColor.copy(alpha = 0.72f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset.badgeText,
                    color = textColor.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                if (account.showCategoryOnCard) {
                    Text(
                        text = if (account.isPrimary) "Rekening Utama" else account.categoryLabel,
                        color = textColor.copy(alpha = 0.88f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
