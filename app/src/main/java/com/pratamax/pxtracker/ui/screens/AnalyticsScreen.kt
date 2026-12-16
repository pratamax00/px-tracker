package com.pratamax.pxtracker.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.Category
import com.pratamax.pxtracker.data.PeriodFilter
import com.pratamax.pxtracker.data.Transaction
import com.pratamax.pxtracker.data.TransactionType
import com.pratamax.pxtracker.ui.components.AnimatedBarChart
import com.pratamax.pxtracker.ui.components.AnimatedDonutChart
import com.pratamax.pxtracker.ui.components.AnimatedRupiahText
import com.pratamax.pxtracker.ui.components.CategorySlice
import com.pratamax.pxtracker.ui.components.LiquidGlassSurface
import com.pratamax.pxtracker.ui.components.PxIcons
import com.pratamax.pxtracker.ui.components.TransactionRowCard
import com.pratamax.pxtracker.ui.components.bounceClick
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings
import com.pratamax.pxtracker.ui.theme.MotionTokens
import java.util.Locale

@Composable
fun AnalyticsScreen(
    periodFilter: PeriodFilter,
    initialType: TransactionType,
    transactions: List<Transaction>,
    accountsById: Map<String, Account>,
    categoriesById: Map<String, Category>,
    onOpenPeriodPicker: () -> Unit,
    onTransactionClick: (Transaction) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    var selectedType by remember { mutableStateOf(initialType) }
    var useDonutChart by remember { mutableStateOf(true) }
    var expandedCategoryId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialType) {
        selectedType = initialType
        expandedCategoryId = null
    }

    val periodTxs = remember(transactions, periodFilter) {
        Formatters.filterByPeriod(transactions, periodFilter)
    }
    val totalExpense = remember(periodTxs) {
        periodTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val totalIncome = remember(periodTxs) {
        periodTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }

    val activeTotal = if (selectedType == TransactionType.EXPENSE) totalExpense else totalIncome

    val groupedByCategory = remember(periodTxs, selectedType) {
        periodTxs.filter { it.type == selectedType }
            .groupBy { it.categoryId }
    }

    val slices = remember(groupedByCategory, categoriesById) {
        groupedByCategory
            .map { (catId, list) ->
                val cat = categoriesById[catId]
                CategorySlice(
                    categoryId = catId,
                    name = cat?.name ?: "Lainnya",
                    amount = list.sumOf { it.amount },
                    count = list.size,
                    color = Color(cat?.colorHex ?: 0xFF71717A)
                )
            }
            .sortedByDescending { it.amount }
    }

    val periodLabel = if (periodFilter.isAll) strings.allPeriods
    else Formatters.formatMonthYear(periodFilter.year!!, periodFilter.month!!)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "analytics_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.analyticsTitle,
                    color = colors.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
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

        // Selectable Expense / Income Summary Pills
        item(key = "analytics_tabs") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val expActive = selectedType == TransactionType.EXPENSE
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .bounceClick(pressedScale = 0.96f) {
                            selectedType = TransactionType.EXPENSE
                            expandedCategoryId = null
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (expActive) colors.elevated else colors.surface)
                        .border(
                            width = if (expActive) 1.5.dp else 1.dp,
                            color = if (expActive) colors.primaryCta else colors.border,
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

                val incActive = selectedType == TransactionType.INCOME
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .bounceClick(pressedScale = 0.96f) {
                            selectedType = TransactionType.INCOME
                            expandedCategoryId = null
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (incActive) colors.elevated else colors.surface)
                        .border(
                            width = if (incActive) 1.5.dp else 1.dp,
                            color = if (incActive) colors.income else colors.border,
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

        // Chart Card (Donut / Bar Toggle)
        item(key = "chart_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.byCategory,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.background)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .bounceClick(pressedScale = 0.92f) { useDonutChart = false }
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (!useDonutChart) colors.primaryCta else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = PxIcons.Analytics,
                                contentDescription = "Bar",
                                tint = if (!useDonutChart) colors.onPrimaryCta else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .bounceClick(pressedScale = 0.92f) { useDonutChart = true }
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (useDonutChart) colors.primaryCta else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = PxIcons.Donut,
                                contentDescription = "Donut",
                                tint = if (useDonutChart) colors.onPrimaryCta else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                AnimatedContent(
                    targetState = useDonutChart,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "chartSwitch"
                ) { isDonut ->
                    if (isDonut) {
                        AnimatedDonutChart(
                            slices = slices,
                            centerLabel = if (selectedType == TransactionType.EXPENSE) strings.totalExpense else strings.totalIncome,
                            totalAmount = activeTotal
                        )
                    } else {
                        AnimatedBarChart(slices = slices)
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }

        // Interactive Category Breakdown List (Tap to expand transactions!)
        items(slices, key = { it.categoryId }) { slice ->
            val pct = if (activeTotal > 0L) (slice.amount * 100f / activeTotal) else 0f
            val pctText = if (pct < 1f && pct > 0f) String.format(Locale.US, "%.1f%%", pct)
            else "${pct.toInt()}%"
            val ratio by animateFloatAsState(
                targetValue = (pct / 100f).coerceIn(0.02f, 1f),
                animationSpec = MotionTokens.SpringExpressiveFloat,
                label = "catBar_${slice.categoryId}"
            )
            val isExpanded = expandedCategoryId == slice.categoryId
            val catTxs = remember(groupedByCategory, slice.categoryId) {
                groupedByCategory[slice.categoryId].orEmpty().sortedByDescending { it.timestampEpochMs }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .border(
                        width = if (isExpanded) 1.5.dp else 1.dp,
                        color = if (isExpanded) slice.color else colors.border,
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick(pressedScale = 0.98f) {
                            expandedCategoryId = if (isExpanded) null else slice.categoryId
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(slice.color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = slice.name.firstOrNull()?.uppercase() ?: "•",
                            color = slice.color,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = slice.name,
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = Formatters.formatRupiah(slice.amount),
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$pctText • ${slice.count} transaksi",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = if (isExpanded) "Tutup ▴" else "Rincian ▾",
                                color = colors.textMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(colors.elevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(ratio)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(slice.color)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        catTxs.forEach { tx ->
                            TransactionRowCard(
                                transaction = tx,
                                account = accountsById[tx.accountId],
                                category = categoriesById[tx.categoryId],
                                onClick = { onTransactionClick(tx) }
                            )
                        }
                    }
                }
            }
        }
    }
}
