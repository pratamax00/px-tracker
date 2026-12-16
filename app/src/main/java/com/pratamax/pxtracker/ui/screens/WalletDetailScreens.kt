package com.pratamax.pxtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.Category
import com.pratamax.pxtracker.data.Subscription
import com.pratamax.pxtracker.data.SubscriptionCycle
import com.pratamax.pxtracker.data.Transaction
import com.pratamax.pxtracker.data.TransactionDraft
import com.pratamax.pxtracker.data.TransactionType
import com.pratamax.pxtracker.ui.components.DetailMetaBox
import com.pratamax.pxtracker.ui.components.ExpressiveSegmentedToggle
import com.pratamax.pxtracker.ui.components.GlassCircleButton
import com.pratamax.pxtracker.ui.components.PxIcons
import com.pratamax.pxtracker.ui.components.SlideToSaveButton
import com.pratamax.pxtracker.ui.components.TransactionRowCard
import com.pratamax.pxtracker.ui.components.VoiceAuroraWaveCanvas
import androidx.compose.animation.AnimatedVisibility
import com.pratamax.pxtracker.ui.components.WalletCardVisual
import com.pratamax.pxtracker.ui.components.bounceClick
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings
import java.util.Calendar
import java.util.UUID

@Composable
fun AccountDetailScreen(
    account: Account,
    balance: Long,
    isBalanceHidden: Boolean,
    transactions: List<Transaction>,
    accountsById: Map<String, Account>,
    categoriesById: Map<String, Category>,
    onBack: () -> Unit,
    onToggleBalanceHidden: () -> Unit,
    onTransfer: () -> Unit,
    onEdit: () -> Unit,
    onSetPrimary: () -> Unit,
    onDelete: () -> Unit,
    onTransactionClick: (Transaction) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val cardTxs = remember(transactions, account.id) {
        transactions.filter { it.accountId == account.id || it.toAccountId == account.id }
            .sortedByDescending { it.timestampEpochMs }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    size = 38.dp
                )
                GlassCircleButton(
                    icon = if (isBalanceHidden) PxIcons.EyeOff else PxIcons.Eye,
                    contentDescription = "Hide",
                    onClick = onToggleBalanceHidden,
                    size = 38.dp
                )
            }
        }

        item {
            WalletCardVisual(
                account = account,
                balance = balance,
                isBalanceHidden = isBalanceHidden,
                height = 196.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.primaryCta)
                        .clickable(onClick = onTransfer),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(PxIcons.Swap, null, tint = colors.onPrimaryCta, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.transfer, color = colors.onPrimaryCta, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                        .clickable(onClick = onEdit),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Edit, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.edit, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!account.isPrimary) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable(onClick = onSetPrimary)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Jadikan Utama", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.expenseSoft)
                        .border(1.dp, colors.expense.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onDelete)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.delete, color = colors.expense, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (cardTxs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.noTransactions, color = colors.textSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(cardTxs, key = { it.id }) { tx ->
                TransactionRowCard(
                    transaction = tx,
                    account = accountsById[tx.accountId],
                    category = categoriesById[tx.categoryId],
                    onClick = { onTransactionClick(tx) }
                )
            }
        }

        item { Spacer(Modifier.height(40.dp)) }
    }
}

@Composable
fun SubscriptionDetailScreen(
    subscription: Subscription,
    isBalanceHidden: Boolean,
    accountsById: Map<String, Account>,
    categoriesById: Map<String, Category>,
    paymentHistory: List<Transaction>,
    onBack: () -> Unit,
    onMarkPaid: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTransactionClick: (Transaction) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val linkedAccount = subscription.accountId?.let { accountsById[it] }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
                size = 38.dp
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(subscription.colorHex))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(subscription.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(subscription.cycle.labelId, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Text(
                    text = Formatters.formatRupiah(subscription.amount, masked = isBalanceHidden),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Column {
                    Text(
                        text = "Jatuh tempo ${Formatters.formatDueDate(subscription.nextDueDateEpochMs)}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = linkedAccount?.name ?: "Belum dipilih",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .bounceClick(pressedScale = 0.96f, onClick = onMarkPaid)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.primaryCta),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Check, null, tint = colors.onPrimaryCta, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.markPaid, color = colors.onPrimaryCta, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .bounceClick(pressedScale = 0.95f, onClick = onEdit)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Edit, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.edit, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .bounceClick(pressedScale = 0.95f, onClick = onDelete)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.expenseSoft)
                        .border(1.dp, colors.expense.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.delete, color = colors.expense, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text(
                text = strings.paymentHistory,
                color = colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (paymentHistory.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.noSubscriptions, color = colors.textSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(paymentHistory, key = { it.id }) { tx ->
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

@Composable
fun VoiceListeningOverlay(
    amplitude: Float,
    liveTranscript: String,
    onQuickSample: (String) -> Unit,
    onStopAndParse: (String) -> Unit,
    onCancel: () -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    var manualSpeechFallback by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.listeningVoice,
                color = Color(0xFFD4D4D8),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = liveTranscript.ifBlank { "\"SPBU 5000\"" },
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(14.dp))
            VoiceAuroraWaveCanvas(
                amplitude = amplitude,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
            )
        }

        // Quick test / fallback input at bottom so it always works even without Google Speech Service
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("SPBU 5000", "Kopi Susu 25rb", "Makan Siang 35000", "Gaji 5jt")) { sample ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF1F1F1F))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))
                            .clickable { onQuickSample(sample) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(sample, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF141414))
                    .border(1.dp, Color(0xFF262626), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (manualSpeechFallback.isEmpty()) {
                        Text("Atau ketik cepat: SPBU 5000...", color = Color(0xFF71717A), fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = manualSpeechFallback,
                        onValueChange = { manualSpeechFallback = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .clickable {
                            val text = manualSpeechFallback.ifBlank { liveTranscript }.ifBlank { "SPBU 5000" }
                            onStopAndParse(text)
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("Proses", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF27272A))
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(strings.cancel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun VoiceConfirmationSheetContent(
    draft: TransactionDraft,
    accounts: List<Account>,
    categories: List<Category>,
    onUpdateDraft: (TransactionDraft) -> Unit,
    onEditFull: () -> Unit,
    onSlideSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    var showAccountPicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }

    val account = accounts.firstOrNull { it.id == draft.accountId } ?: accounts.firstOrNull()
    val filteredCats = remember(categories, draft.type) { categories.filter { it.type == draft.type } }
    val category = filteredCats.firstOrNull { it.id == draft.categoryId } ?: filteredCats.firstOrNull()

    val signedAmount = if (draft.type == TransactionType.INCOME) {
        Formatters.formatRupiah(draft.amount, withSign = true)
    } else {
        Formatters.formatRupiah(-draft.amount)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.size(32.dp))
            Text(
                text = strings.confirmTransaction,
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .bounceClick(pressedScale = 0.90f, onClick = onDismiss)
                    .clip(CircleShape)
                    .background(colors.elevated),
                contentAlignment = Alignment.Center
            ) {
                Text("×", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(14.dp))

        ExpressiveSegmentedToggle(
            options = listOf(strings.expense, strings.income),
            selectedIndex = if (draft.type == TransactionType.EXPENSE) 0 else 1,
            onSelect = { idx ->
                val nextType = if (idx == 0) TransactionType.EXPENSE else TransactionType.INCOME
                val nextCat = categories.firstOrNull { it.type == nextType }?.id ?: draft.categoryId
                onUpdateDraft(draft.copy(type = nextType, categoryId = nextCat))
            }
        )

        Spacer(Modifier.height(18.dp))

        Text(draft.title, color = colors.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            text = signedAmount,
            color = if (draft.type == TransactionType.INCOME) colors.income else colors.textPrimary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailMetaBox(
                title = account?.name ?: "-",
                subtitle = "${strings.sourceAccount} ▾",
                modifier = Modifier
                    .weight(1f)
                    .bounceClick(pressedScale = 0.96f) {
                        showAccountPicker = !showAccountPicker
                        showCategoryPicker = false
                    }
            )
            DetailMetaBox(
                title = category?.name ?: "-",
                subtitle = "${strings.category} ▾",
                modifier = Modifier
                    .weight(1f)
                    .bounceClick(pressedScale = 0.96f) {
                        showCategoryPicker = !showCategoryPicker
                        showAccountPicker = false
                    }
            )
        }

        AnimatedVisibility(visible = showAccountPicker) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(accounts, key = { it.id }) { acc ->
                    val active = acc.id == draft.accountId
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.93f) {
                                onUpdateDraft(draft.copy(accountId = acc.id))
                                showAccountPicker = false
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) colors.primaryCta else colors.elevated)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(acc.name, color = if (active) colors.onPrimaryCta else colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        AnimatedVisibility(visible = showCategoryPicker) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredCats, key = { it.id }) { cat ->
                    val active = cat.id == draft.categoryId
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.93f) {
                                onUpdateDraft(draft.copy(categoryId = cat.id))
                                showCategoryPicker = false
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) colors.primaryCta else colors.elevated)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(cat.name, color = if (active) colors.onPrimaryCta else colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        DetailMetaBox(
            title = Formatters.formatFullDateTime(draft.timestampEpochMs),
            subtitle = strings.transactionTime,
            modifier = Modifier.fillMaxWidth()
        )
        if (draft.note.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            DetailMetaBox(
                title = draft.note,
                subtitle = strings.note,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SlideToSaveButton(
                label = strings.slideToSave,
                onConfirmed = onSlideSave,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .bounceClick(pressedScale = 0.92f, onClick = onEditFull)
                    .clip(CircleShape)
                    .background(colors.elevated)
                    .border(1.dp, colors.border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Edit, null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun TransferSheetContent(
    accounts: List<Account>,
    balances: Map<String, Long>,
    onConfirmTransfer: (fromId: String, toId: String, amount: Long, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    var fromId by remember { mutableStateOf(accounts.firstOrNull()?.id.orEmpty()) }
    var toId by remember { mutableStateOf(accounts.getOrNull(1)?.id ?: accounts.firstOrNull()?.id.orEmpty()) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val amount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val valid = amount > 0L && fromId.isNotBlank() && toId.isNotBlank() && fromId != toId

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(strings.transfer, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)

        Text("Dari akun", color = colors.textSecondary, fontSize = 12.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(accounts, key = { it.id }) { acc ->
                val active = acc.id == fromId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) colors.primaryCta else colors.elevated)
                        .clickable { fromId = acc.id }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(acc.name, color = if (active) colors.onPrimaryCta else colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Ke akun", color = colors.textSecondary, fontSize = 12.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(accounts, key = { it.id }) { acc ->
                val active = acc.id == toId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) colors.primaryCta else colors.elevated)
                        .clickable { toId = acc.id }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(acc.name, color = if (active) colors.onPrimaryCta else colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.elevated)
                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (amountText.isEmpty()) Text("Nominal transfer (Rp)", color = colors.textMuted, fontSize = 14.sp)
            BasicTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() }.take(12) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(colors.primaryCta),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.elevated)
                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (note.isEmpty()) Text("Catatan transfer (opsional)", color = colors.textMuted, fontSize = 13.sp)
            BasicTextField(
                value = note,
                onValueChange = { note = it },
                singleLine = true,
                textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(colors.primaryCta),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(if (valid) colors.primaryCta else colors.elevated)
                .clickable(enabled = valid) {
                    onConfirmTransfer(fromId, toId, amount, note.trim())
                    onDismiss()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (valid) "Transfer ${Formatters.formatRupiah(amount)}" else "Pilih 2 akun berbeda & isi nominal",
                color = if (valid) colors.onPrimaryCta else colors.textMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(22.dp))
    }
}

@Composable
fun AddSubscriptionSheetContent(
    accounts: List<Account>,
    editingSubscription: Subscription? = null,
    onSave: (Subscription) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    var name by remember { mutableStateOf(editingSubscription?.name ?: "") }
    var amountText by remember {
        mutableStateOf(if (editingSubscription != null) editingSubscription.amount.toString() else "")
    }
    var cycle by remember { mutableStateOf(editingSubscription?.cycle ?: SubscriptionCycle.MONTHLY) }
    var accountId by remember { mutableStateOf(editingSubscription?.accountId ?: accounts.firstOrNull()?.id) }
    var colorHex by remember { mutableStateOf(editingSubscription?.colorHex ?: 0xFFB91C1C) }

    val amount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val valid = name.isNotBlank() && amount > 0L

    val swatches = listOf(0xFFB91C1C, 0xFFDC2626, 0xFF15803D, 0xFF1D4ED8, 0xFF6D28D9, 0xFFEA580C, 0xFF0F766E)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (editingSubscription != null) "Ubah Langganan" else strings.addSubscriptionTitle,
            color = colors.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.elevated)
                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            if (name.isEmpty()) Text("Nama layanan (Netflix, Spotify, iCloud...)", color = colors.textMuted, fontSize = 13.sp)
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                textStyle = TextStyle(color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                cursorBrush = SolidColor(colors.primaryCta),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.elevated)
                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            if (amountText.isEmpty()) Text("Biaya langganan (Rp)", color = colors.textMuted, fontSize = 13.sp)
            BasicTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() }.take(10) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(colors.primaryCta),
                modifier = Modifier.fillMaxWidth()
            )
        }

        ExpressiveSegmentedToggle(
            options = listOf("Bulanan", "Tahunan"),
            selectedIndex = if (cycle == SubscriptionCycle.MONTHLY) 0 else 1,
            onSelect = { cycle = if (it == 0) SubscriptionCycle.MONTHLY else SubscriptionCycle.YEARLY }
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(swatches) { hex ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(if (colorHex == hex) 2.5.dp else 1.dp, if (colorHex == hex) colors.primaryCta else colors.border, CircleShape)
                        .clickable { colorHex = hex }
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(accounts, key = { it.id }) { acc ->
                val active = acc.id == accountId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) colors.primaryCta else colors.elevated)
                        .clickable { accountId = acc.id }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(acc.name, color = if (active) colors.onPrimaryCta else colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(if (valid) colors.primaryCta else colors.elevated)
                .clickable(enabled = valid) {
                    val nextDue = editingSubscription?.nextDueDateEpochMs
                        ?: Calendar.getInstance().apply { add(Calendar.MONTH, 1) }.timeInMillis
                    onSave(
                        Subscription(
                            id = editingSubscription?.id ?: "sub_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            amount = amount,
                            cycle = cycle,
                            nextDueDateEpochMs = nextDue,
                            accountId = accountId,
                            colorHex = colorHex
                        )
                    )
                    onDismiss()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(strings.save, color = if (valid) colors.onPrimaryCta else colors.textMuted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(22.dp))
    }
}

@Composable
fun NotificationsSheetContent(
    subscriptions: List<Subscription>,
    onOpenSubscription: (Subscription) -> Unit,
    onQuickMarkPaid: (Subscription) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalPxColors.current
    val sortedSubs = remember(subscriptions) {
        subscriptions.filter { it.active }.sortedBy { it.nextDueDateEpochMs }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pengingat & Langganan", color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .bounceClick(pressedScale = 0.90f, onClick = onDismiss)
                    .clip(CircleShape)
                    .background(colors.elevated),
                contentAlignment = Alignment.Center
            ) {
                Text("×", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (sortedSubs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.elevated)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada jadwal tagihan langganan.", color = colors.textSecondary, fontSize = 13.sp)
            }
        } else {
            sortedSubs.forEach { sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick(pressedScale = 0.97f) { onOpenSubscription(sub) }
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.elevated)
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(sub.colorHex))
                        )
                        Column {
                            Text(sub.name, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${Formatters.formatRupiah(sub.amount)} • Jatuh tempo ${Formatters.formatShortDate(sub.nextDueDateEpochMs)}",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.92f) { onQuickMarkPaid(sub) }
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primaryCta)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text("Bayar", color = colors.onPrimaryCta, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
    }
}
