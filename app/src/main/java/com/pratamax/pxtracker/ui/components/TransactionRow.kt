package com.pratamax.pxtracker.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.CardPresets
import com.pratamax.pxtracker.data.Category
import com.pratamax.pxtracker.data.Transaction
import com.pratamax.pxtracker.data.TransactionType
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings
import com.pratamax.pxtracker.ui.theme.MotionTokens

@Composable
fun ExpressiveSegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(23.dp))
            .padding(4.dp)
    ) {
        val slotWidth = maxWidth / options.size.coerceAtLeast(1)
        val offset by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = MotionTokens.SpringExpressiveDp,
            label = "segOffset"
        )
        Box(
            modifier = Modifier
                .offset(x = offset)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(19.dp))
                .background(colors.primaryCta)
        )
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { idx, label ->
                val active = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(19.dp))
                        .clickable { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (active) colors.onPrimaryCta else colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionRowCard(
    transaction: Transaction,
    account: Account?,
    category: Category?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val catColor = Color(category?.colorHex ?: 0xFF38BDF8)
    val badgeLetter = (category?.name?.firstOrNull() ?: 'T').uppercase()
    val preset = account?.let { CardPresets.byCode(it.providerCode) }

    val amountText = when (transaction.type) {
        TransactionType.INCOME -> Formatters.formatRupiah(transaction.amount, withSign = true)
        TransactionType.EXPENSE -> Formatters.formatRupiah(-transaction.amount)
        TransactionType.TRANSFER -> Formatters.formatRupiah(transaction.amount)
    }
    val amountColor = when (transaction.type) {
        TransactionType.INCOME -> colors.income
        TransactionType.EXPENSE -> colors.textPrimary
        TransactionType.TRANSFER -> colors.info
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(pressedScale = 0.975f, onClick = onClick)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(catColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeLetter,
                color = catColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (preset != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(preset.primaryColorHex))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = preset.badgeText,
                            color = if (preset.lightText) Color.White else Color(0xFF064E3B),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = category?.name ?: "Lainnya",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amountText,
                color = amountColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = Formatters.formatTime(transaction.timestampEpochMs),
                color = colors.textMuted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun TransactionDetailSheetContent(
    transaction: Transaction,
    account: Account?,
    category: Category?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val amtText = when (transaction.type) {
        TransactionType.INCOME -> Formatters.formatRupiah(transaction.amount, withSign = true)
        TransactionType.EXPENSE -> Formatters.formatRupiah(-transaction.amount)
        TransactionType.TRANSFER -> Formatters.formatRupiah(transaction.amount)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.size(32.dp))
            Text(
                text = strings.detail,
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.elevated)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text("×", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = transaction.title,
            color = colors.textSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = amtText,
            color = if (transaction.type == TransactionType.INCOME) colors.income else colors.textPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailMetaBox(
                title = account?.name ?: "-",
                subtitle = strings.sourceAccount,
                modifier = Modifier.weight(1f)
            )
            DetailMetaBox(
                title = category?.name ?: "-",
                subtitle = strings.category,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        DetailMetaBox(
            title = Formatters.formatFullDateTime(transaction.timestampEpochMs),
            subtitle = strings.transactionTime,
            modifier = Modifier.fillMaxWidth()
        )

        if (transaction.note.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            DetailMetaBox(
                title = transaction.note,
                subtitle = strings.note,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (transaction.location.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            DetailMetaBox(
                title = transaction.location,
                subtitle = "Lokasi",
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.elevated)
                    .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                    .clickable(onClick = onEdit),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Edit, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.edit, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.expenseSoft)
                    .border(1.dp, colors.expense.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .clickable(onClick = onDelete),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Delete, null, tint = colors.expense, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.delete, color = colors.expense, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(22.dp))
    }
}

@Composable
fun DetailMetaBox(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.elevated)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = colors.textMuted,
            fontSize = 11.sp
        )
    }
}
