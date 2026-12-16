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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.Category
import com.pratamax.pxtracker.data.PeriodFilter
import com.pratamax.pxtracker.data.Transaction
import com.pratamax.pxtracker.data.TransactionType
import com.pratamax.pxtracker.ui.components.AnimatedRupiahText
import com.pratamax.pxtracker.ui.components.GlassCircleButton
import com.pratamax.pxtracker.ui.components.LiquidGlassSurface
import com.pratamax.pxtracker.ui.components.TransactionRowCard
import com.pratamax.pxtracker.ui.components.bounceClick
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings

@Composable
fun ActivityScreen(
    periodFilter: PeriodFilter,
    transactions: List<Transaction>,
    accounts: List<Account>,
    accountsById: Map<String, Account>,
    categoriesById: Map<String, Category>,
    onOpenPeriodPicker: () -> Unit,
    onTransactionClick: (Transaction) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var activeTypeFilter by remember { mutableStateOf<TransactionType?>(null) }
    var activeAccountId by remember { mutableStateOf<String?>(null) }

    val basePeriodTxs = remember(transactions, periodFilter, activeAccountId) {
        Formatters.filterByPeriod(transactions, periodFilter).filter { tx ->
            activeAccountId == null || tx.accountId == activeAccountId || tx.toAccountId == activeAccountId
        }
    }

    val totalExpense = remember(basePeriodTxs) {
        basePeriodTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val totalIncome = remember(basePeriodTxs) {
        basePeriodTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }

    val visibleTxs = remember(basePeriodTxs, searchQuery, activeTypeFilter) {
        val q = searchQuery.trim().lowercase()
        basePeriodTxs
            .filter { tx -> activeTypeFilter == null || tx.type == activeTypeFilter }
            .filter { tx ->
                if (q.isEmpty()) true
                else {
                    val catName = categoriesById[tx.categoryId]?.name.orEmpty().lowercase()
                    val accName = accountsById[tx.accountId]?.name.orEmpty().lowercase()
                    tx.title.lowercase().contains(q) ||
                        tx.note.lowercase().contains(q) ||
                        catName.contains(q) ||
                        accName.contains(q)
                }
            }
            .sortedByDescending { it.timestampEpochMs }
    }

    val grouped = remember(visibleTxs) {
        visibleTxs.groupBy { Formatters.dayGroupKey(it.timestampEpochMs) }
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
        item(key = "activity_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.activityTitle,
                    color = colors.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(
                        icon = Icons.Filled.Search,
                        contentDescription = "Search",
                        onClick = {
                            searchExpanded = !searchExpanded
                            if (!searchExpanded) searchQuery = ""
                        },
                        size = 38.dp,
                        highlight = searchExpanded
                    )
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(19.dp),
                        elevation = 8.dp,
                        modifier = Modifier.bounceClick(pressedScale = 0.94f, onClick = onOpenPeriodPicker)
                    ) {
                        Text(
                            text = "$periodLabel ▾",
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        item(key = "search_bar") {
            AnimatedVisibility(visible = searchExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(strings.searchHint, color = colors.textMuted, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(colors.primaryCta),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Interactive Summary Cards (Tap to filter Expense / Income!)
        item(key = "activity_summary") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val expSelected = activeTypeFilter == TransactionType.EXPENSE
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .bounceClick(pressedScale = 0.96f) {
                            activeTypeFilter = if (expSelected) null else TransactionType.EXPENSE
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (expSelected) colors.elevated else colors.surface)
                        .border(
                            width = if (expSelected) 1.5.dp else 1.dp,
                            color = if (expSelected) colors.primaryCta else colors.border,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(14.dp)
                ) {
                    Text(strings.expense, color = colors.textSecondary, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    AnimatedRupiahText(
                        amount = totalExpense,
                        masked = false,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                val incSelected = activeTypeFilter == TransactionType.INCOME
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .bounceClick(pressedScale = 0.96f) {
                            activeTypeFilter = if (incSelected) null else TransactionType.INCOME
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (incSelected) colors.elevated else colors.surface)
                        .border(
                            width = if (incSelected) 1.5.dp else 1.dp,
                            color = if (incSelected) colors.income else colors.border,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(14.dp)
                ) {
                    Text(strings.income, color = colors.textSecondary, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    AnimatedRupiahText(
                        amount = totalIncome,
                        masked = false,
                        color = colors.income,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Interactive Account Filter Strip
        item(key = "account_filter_strip") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "acc_all") {
                    val active = activeAccountId == null
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.93f) { activeAccountId = null }
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) colors.primaryCta else colors.surface)
                            .border(1.dp, if (active) Color.Transparent else colors.border, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = strings.all,
                            color = if (active) colors.onPrimaryCta else colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                items(accounts, key = { it.id }) { acc ->
                    val active = activeAccountId == acc.id
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.93f) {
                                activeAccountId = if (active) null else acc.id
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) colors.primaryCta else colors.surface)
                            .border(1.dp, if (active) Color.Transparent else colors.border, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = acc.name,
                            color = if (active) colors.onPrimaryCta else colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (grouped.isEmpty()) {
            item(key = "empty_activity") {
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
                val dayNet = dayTxs.sumOf {
                    when (it.type) {
                        TransactionType.INCOME -> it.amount
                        TransactionType.EXPENSE -> -it.amount
                        TransactionType.TRANSFER -> 0L
                    }
                }
                item(key = "act_day_$dayStart") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = Formatters.dayGroupLabel(dayStart, strings.today, strings.yesterday),
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = Formatters.formatRupiah(dayNet, withSign = true),
                            color = if (dayNet >= 0) colors.income else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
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
