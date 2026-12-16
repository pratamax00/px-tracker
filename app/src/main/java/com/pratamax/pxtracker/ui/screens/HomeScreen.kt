package com.pratamax.pxtracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.core.updater.ReleaseInfo
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.Category
import com.pratamax.pxtracker.data.PeriodFilter
import com.pratamax.pxtracker.data.Transaction
import com.pratamax.pxtracker.data.TransactionType
import com.pratamax.pxtracker.ui.components.AnimatedRupiahText
import com.pratamax.pxtracker.ui.components.FloatingUpdateBanner
import com.pratamax.pxtracker.ui.components.GlassCircleButton
import com.pratamax.pxtracker.ui.components.LiquidGlassSurface
import com.pratamax.pxtracker.ui.components.PxIcons
import com.pratamax.pxtracker.ui.components.TransactionRowCard
import com.pratamax.pxtracker.ui.components.bounceClick
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings

@Composable
fun HomeScreen(
    totalBalance: Long,
    isBalanceHidden: Boolean,
    periodFilter: PeriodFilter,
    transactions: List<Transaction>,
    accountsById: Map<String, Account>,
    categoriesById: Map<String, Category>,
    pendingUpdate: ReleaseInfo?,
    isDownloadingUpdate: Boolean,
    updateProgress: Float,
    onInstallUpdate: () -> Unit,
    onDismissUpdate: () -> Unit,
    onToggleBalanceHidden: () -> Unit,
    onOpenPeriodPicker: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAnalyticsDetail: (TransactionType) -> Unit,
    onTransactionClick: (Transaction) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    var txTypeFilter by remember { mutableIntStateOf(0) } // 0: All, 1: Expense, 2: Income
    val collapsedDays = remember { mutableStateMapOf<Long, Boolean>() }
    val filterLabels = listOf(strings.all, strings.expense, strings.income)

    val periodTxs = remember(transactions, periodFilter) {
        Formatters.filterByPeriod(transactions, periodFilter).sortedByDescending { it.timestampEpochMs }
    }
    val totalIncome = remember(periodTxs) {
        periodTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }
    val totalExpense = remember(periodTxs) {
        periodTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    val filteredTxs = remember(periodTxs, txTypeFilter) {
        when (txTypeFilter) {
            1 -> periodTxs.filter { it.type == TransactionType.EXPENSE }
            2 -> periodTxs.filter { it.type == TransactionType.INCOME }
            else -> periodTxs
        }
    }

    val grouped = remember(filteredTxs) {
        filteredTxs.groupBy { Formatters.dayGroupKey(it.timestampEpochMs) }
            .toList()
            .sortedByDescending { it.first }
    }

    val periodLabel = if (periodFilter.isAll) strings.allPeriods
    else Formatters.formatMonthYear(periodFilter.year!!, periodFilter.month!!)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Bar
        item(key = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.Filled.Settings,
                    contentDescription = strings.settingsTitle,
                    onClick = onOpenSettings
                )

                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    elevation = 8.dp,
                    modifier = Modifier.bounceClick(pressedScale = 0.94f, onClick = onOpenPeriodPicker)
                ) {
                    Text(
                        text = "$periodLabel  ▾",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }

                GlassCircleButton(
                    icon = PxIcons.Bell,
                    contentDescription = "Notifikasi",
                    onClick = onOpenNotifications
                )
            }
        }

        // Anti-overlap In-App Update Banner
        if (pendingUpdate != null) {
            item(key = "update_banner") {
                FloatingUpdateBanner(
                    release = pendingUpdate,
                    isDownloading = isDownloadingUpdate,
                    downloadProgress = updateProgress,
                    onInstallClick = onInstallUpdate,
                    onDismiss = onDismissUpdate
                )
            }
        }

        // Total Saldo Hero (Interactive Privacy Toggle)
        item(key = "hero_balance") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(pressedScale = 0.96f, onClick = onToggleBalanceHidden)
                    .clip(RoundedCornerShape(22.dp))
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.totalBalance,
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                    Icon(
                        imageVector = if (isBalanceHidden) PxIcons.EyeOff else PxIcons.Eye,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                AnimatedRupiahText(
                    amount = totalBalance,
                    masked = isBalanceHidden,
                    color = colors.textPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Keuangan Anda Section
        item(key = "summary_section") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.yourFinance,
                        color = colors.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.93f) { onOpenAnalyticsDetail(TransactionType.EXPENSE) }
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${strings.detail} ›",
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Pemasukan Card -> Opens Analytics on INCOME tab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(pressedScale = 0.96f) { onOpenAnalyticsDetail(TransactionType.INCOME) }
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.incomeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PxIcons.ArrowDownLeft,
                                contentDescription = null,
                                tint = colors.income,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(strings.income, color = colors.textSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(3.dp))
                        AnimatedRupiahText(
                            amount = totalIncome,
                            masked = false,
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Pengeluaran Card -> Opens Analytics on EXPENSE tab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(pressedScale = 0.96f) { onOpenAnalyticsDetail(TransactionType.EXPENSE) }
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.expenseSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PxIcons.ArrowUpRight,
                                contentDescription = null,
                                tint = colors.expense,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(strings.expense, color = colors.textSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(3.dp))
                        AnimatedRupiahText(
                            amount = totalExpense,
                            masked = false,
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Transaksi Header + Filter Cycle Pill
        item(key = "tx_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.transactions,
                    color = colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .bounceClick(pressedScale = 0.93f) { txTypeFilter = (txTypeFilter + 1) % filterLabels.size }
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (txTypeFilter != 0) colors.primaryCta else colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${filterLabels[txTypeFilter]} ▾",
                        color = if (txTypeFilter != 0) colors.onPrimaryCta else colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (grouped.isEmpty()) {
            item(key = "empty_home") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.noTransactions, color = colors.textSecondary, fontSize = 13.sp)
                }
            }
        } else {
            grouped.forEach { (dayStart, dayTxs) ->
                val isCollapsed = collapsedDays[dayStart] == true
                val dayNet = dayTxs.sumOf {
                    when (it.type) {
                        TransactionType.INCOME -> it.amount
                        TransactionType.EXPENSE -> -it.amount
                        TransactionType.TRANSFER -> 0L
                    }
                }
                item(key = "day_$dayStart") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .bounceClick(pressedScale = 0.98f) {
                                collapsedDays[dayStart] = !isCollapsed
                            }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = Formatters.dayGroupLabel(dayStart, strings.today, strings.yesterday),
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isCollapsed) "▸ (${dayTxs.size})" else "▾",
                                color = colors.textMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = Formatters.formatRupiah(dayNet, withSign = true),
                            color = if (dayNet >= 0) colors.income else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                if (!isCollapsed) {
                    items(dayTxs, key = { it.id }) { tx ->
                        TransactionRowCard(
                            transaction = tx,
                            account = accountsById[tx.accountId],
                            category = categoriesById[tx.categoryId],
                            onClick = { onTransactionClick(tx) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}
