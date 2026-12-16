package com.pratamax.pxtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.pratamax.pxtracker.data.Subscription
import com.pratamax.pxtracker.data.TrackerDomain
import com.pratamax.pxtracker.ui.components.AnimatedRupiahText
import com.pratamax.pxtracker.ui.components.GlassCircleButton
import com.pratamax.pxtracker.ui.components.PxIcons
import com.pratamax.pxtracker.ui.components.WalletCardStack
import com.pratamax.pxtracker.ui.components.bounceClick
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings

@Composable
fun WalletScreen(
    totalBalance: Long,
    isBalanceHidden: Boolean,
    accounts: List<Account>,
    balances: Map<String, Long>,
    subscriptions: List<Subscription>,
    onToggleBalanceHidden: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenAddChooser: () -> Unit,
    onOpenAddAccount: () -> Unit,
    onOpenAddSubscription: () -> Unit,
    onSubscriptionClick: (Subscription) -> Unit,
    onCardClick: (Account) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val monthlySubTotal = TrackerDomain.computeMonthlySubscriptionTotal(subscriptions)
    var cardsExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Total Saldo + 3 Action Buttons
        item(key = "wallet_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .bounceClick(pressedScale = 0.97f, onClick = onToggleBalanceHidden)
                ) {
                    Text(
                        text = strings.totalBalance,
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    AnimatedRupiahText(
                        amount = totalBalance,
                        masked = isBalanceHidden,
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleButton(
                        icon = if (isBalanceHidden) PxIcons.EyeOff else PxIcons.Eye,
                        contentDescription = "Toggle Balance",
                        onClick = onToggleBalanceHidden,
                        size = 38.dp
                    )
                    GlassCircleButton(
                        icon = PxIcons.Swap,
                        contentDescription = strings.transfer,
                        onClick = onOpenTransfer,
                        size = 38.dp
                    )
                    GlassCircleButton(
                        icon = Icons.Filled.Add,
                        contentDescription = strings.addChooserTitle,
                        onClick = onOpenAddChooser,
                        size = 38.dp,
                        highlight = true
                    )
                }
            }
        }

        // Subscriptions Horizontal Strip
        item(key = "subscriptions_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.subscriptions,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.93f, onClick = onOpenAddSubscription)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${Formatters.formatRupiah(monthlySubTotal, masked = isBalanceHidden)}${strings.perMonth} +",
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(subscriptions, key = { it.id }) { sub ->
                        Column(
                            modifier = Modifier
                                .width(138.dp)
                                .height(94.dp)
                                .bounceClick(pressedScale = 0.95f) { onSubscriptionClick(sub) }
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(sub.colorHex))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = sub.name,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Column {
                                Text(
                                    text = Formatters.formatRupiah(sub.amount, masked = isBalanceHidden),
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = Formatters.formatShortDate(sub.nextDueDateEpochMs),
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    // Interactive "+ Tambah" card at end of Subscriptions row
                    item(key = "add_sub_card") {
                        Column(
                            modifier = Modifier
                                .width(110.dp)
                                .height(94.dp)
                                .bounceClick(pressedScale = 0.95f, onClick = onOpenAddSubscription)
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("+", color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Tambah",
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Apple Wallet-Style Stacked Cards + Interactive Expand/Stack Toggle
        item(key = "wallet_cards") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.cards} (${accounts.size})",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .bounceClick(pressedScale = 0.93f) { cardsExpanded = !cardsExpanded }
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (cardsExpanded) colors.primaryCta else colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (cardsExpanded) "Tumpuk" else "Perluas",
                                color = if (cardsExpanded) colors.onPrimaryCta else colors.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .bounceClick(pressedScale = 0.93f, onClick = onOpenAddAccount)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "+ Kartu",
                                color = colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                WalletCardStack(
                    accounts = accounts.sortedBy { it.sortOrder },
                    balances = balances,
                    isBalanceHidden = isBalanceHidden,
                    expanded = cardsExpanded,
                    onCardClick = onCardClick
                )
            }
        }
    }
}
