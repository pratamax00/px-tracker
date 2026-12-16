package com.pratamax.pxtracker.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.core.Formatters
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.CardPresets
import com.pratamax.pxtracker.data.Category
import com.pratamax.pxtracker.data.TrackerDomain
import com.pratamax.pxtracker.data.TransactionDraft
import com.pratamax.pxtracker.data.TransactionType
import com.pratamax.pxtracker.ui.components.ExpressiveSegmentedToggle
import com.pratamax.pxtracker.ui.components.GlassCircleButton
import com.pratamax.pxtracker.ui.components.bounceClick
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEntryScreen(
    initialDraft: TransactionDraft,
    accounts: List<Account>,
    balances: Map<String, Long>,
    categories: List<Category>,
    onBack: () -> Unit,
    onSave: (TransactionDraft) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val context = LocalContext.current

    var type by remember { mutableStateOf(initialDraft.type) }
    var amountText by remember {
        mutableStateOf(if (initialDraft.amount > 0L) initialDraft.amount.toString() else "")
    }
    var selectedAccountId by remember {
        mutableStateOf(
            initialDraft.accountId.ifBlank {
                accounts.firstOrNull { it.isPrimary }?.id ?: accounts.firstOrNull()?.id.orEmpty()
            }
        )
    }
    var selectedCategoryId by remember { mutableStateOf(initialDraft.categoryId) }
    var title by remember { mutableStateOf(initialDraft.title) }
    var note by remember { mutableStateOf(initialDraft.note) }
    var location by remember { mutableStateOf(initialDraft.location) }
    val itemList = remember { mutableStateListOf<String>().apply { addAll(initialDraft.items) } }
    var newItemInput by remember { mutableStateOf("") }
    var showItemsField by remember { mutableStateOf(initialDraft.items.isNotEmpty()) }
    var showNoteField by remember { mutableStateOf(initialDraft.note.isNotBlank()) }
    var showLocationField by remember { mutableStateOf(initialDraft.location.isNotBlank()) }
    var timestampMs by remember { mutableLongStateOf(initialDraft.timestampEpochMs) }

    var showAccountSheet by remember { mutableStateOf(false) }
    var showCategorySheet by remember { mutableStateOf(false) }

    val amount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val selectedAccount = accounts.firstOrNull { it.id == selectedAccountId } ?: accounts.firstOrNull()
    val currentAccBalance = selectedAccount?.let { balances[it.id] ?: it.initialBalance } ?: 0L
    val balanceAfter = TrackerDomain.computeBalanceAfterDraft(currentAccBalance, type, amount)

    val filteredCategories = remember(categories, type) {
        categories.filter { it.type == type }
    }
    val selectedCategory = filteredCategories.firstOrNull { it.id == selectedCategoryId }
        ?: filteredCategories.firstOrNull()

    val canSave = amount > 0L && title.isNotBlank() && selectedAccount != null
    val ctaLabel = when {
        amount <= 0L -> strings.enterAmountFirst
        title.isBlank() -> strings.enterTitleFirst
        else -> strings.save
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
                size = 38.dp
            )
            Text(
                text = strings.recordTransaction,
                color = colors.textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ExpressiveSegmentedToggle(
                    options = listOf(strings.expense, strings.income),
                    selectedIndex = if (type == TransactionType.EXPENSE) 0 else 1,
                    onSelect = { idx ->
                        val nextType = if (idx == 0) TransactionType.EXPENSE else TransactionType.INCOME
                        type = nextType
                        val firstForType = categories.firstOrNull { it.type == nextType }
                        if (firstForType != null) selectedCategoryId = firstForType.id
                    }
                )
            }

            // Large Nominal Display + Input
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (type == TransactionType.EXPENSE) "Nominal pengeluaran" else "Nominal pemasukan",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = Formatters.formatRupiah(amount),
                            color = if (type == TransactionType.EXPENSE) {
                                if (amount > 0L) colors.expense else colors.textMuted
                            } else {
                                if (amount > 0L) colors.income else colors.textMuted
                            },
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        BasicTextField(
                            value = amountText,
                            onValueChange = { input ->
                                amountText = input.filter { it.isDigit() }.take(12)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(
                                color = Color.Transparent,
                                fontSize = 36.sp,
                                textAlign = TextAlign.Center
                            ),
                            cursorBrush = SolidColor(colors.primaryCta),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Quick-add chips (+10rb, +20rb, +50rb, +100rb)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            10_000L to "+10rb",
                            20_000L to "+20rb",
                            50_000L to "+50rb",
                            100_000L to "+100rb"
                        ).forEach { (delta, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                    .clickable {
                                        amountText = (amount + delta).toString()
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Source Account (with Live Balance Preview) & Category Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val preset = selectedAccount?.let { CardPresets.byCode(it.providerCode) }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                            .clickable { showAccountSheet = true }
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(preset?.primaryColorHex ?: 0xFF1D4ED8))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = preset?.badgeText ?: "AKUN",
                                color = if (preset?.lightText != false) Color.White else Color(0xFF064E3B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = selectedAccount?.name ?: "-",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (amount > 0L) {
                                "${strings.balanceAfterPrefix} ${Formatters.formatRupiah(balanceAfter)}"
                            } else {
                                Formatters.formatRupiah(currentAccBalance)
                            },
                            color = when {
                                amount <= 0L -> colors.textSecondary
                                type == TransactionType.EXPENSE -> colors.expense
                                else -> colors.income
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    val catColor = Color(selectedCategory?.colorHex ?: 0xFF38BDF8)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                            .clickable { showCategorySheet = true }
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(catColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = selectedCategory?.name?.firstOrNull()?.uppercase() ?: "K",
                                color = catColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = selectedCategory?.name ?: "Kategori",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${strings.category} ▾",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Title Input
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, if (title.isNotBlank()) colors.glassBorder else colors.border, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    if (title.isEmpty()) {
                        Text(strings.titleRequired, color = colors.textMuted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                        cursorBrush = SolidColor(colors.primaryCta),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Interactive Date & Time Row (Native DatePicker & TimePicker!)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .bounceClick(pressedScale = 0.98f) {
                            val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    cal.set(Calendar.YEAR, y)
                                    cal.set(Calendar.MONTH, m)
                                    cal.set(Calendar.DAY_OF_MONTH, d)
                                    timestampMs = cal.timeInMillis
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = Formatters.formatInputDate(timestampMs),
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("${strings.transactionTime} • ketuk untuk ubah", color = colors.textMuted, fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier
                            .bounceClick(pressedScale = 0.92f) {
                                val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
                                TimePickerDialog(
                                    context,
                                    { _, h, min ->
                                        cal.set(Calendar.HOUR_OF_DAY, h)
                                        cal.set(Calendar.MINUTE, min)
                                        timestampMs = cal.timeInMillis
                                    },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    true
                                ).show()
                            }
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.elevated)
                            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = Formatters.formatTime(timestampMs),
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Optional Line Items
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClick(pressedScale = 0.98f) { showItemsField = !showItemsField }
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (itemList.isEmpty()) "Tambah item" else "Item (${itemList.size})",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(if (showItemsField) "−" else "+", color = colors.textSecondary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    AnimatedVisibility(visible = showItemsField) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (newItemInput.isEmpty()) Text("Nama item (mis. Es Kopi)", color = colors.textMuted, fontSize = 13.sp)
                                    BasicTextField(
                                        value = newItemInput,
                                        onValueChange = { newItemInput = it },
                                        singleLine = true,
                                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                                        cursorBrush = SolidColor(colors.primaryCta),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .bounceClick(pressedScale = 0.92f) {
                                            val clean = newItemInput.trim()
                                            if (clean.isNotEmpty()) {
                                                itemList.add(clean)
                                                newItemInput = ""
                                            }
                                        }
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.primaryCta)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("+", color = colors.onPrimaryCta, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (itemList.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(itemList.toList()) { itName ->
                                        Box(
                                            modifier = Modifier
                                                .bounceClick(pressedScale = 0.93f) { itemList.remove(itName) }
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.elevated)
                                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("$itName ×", color = colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Optional Location
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .clickable { showLocationField = !showLocationField }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tambah lokasi", color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (showLocationField) "−" else "+", color = colors.textSecondary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    AnimatedVisibility(visible = showLocationField) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                .padding(horizontal = 16.dp, vertical = 13.dp)
                        ) {
                            if (location.isEmpty()) Text("Contoh: Jakarta Selatan", color = colors.textMuted, fontSize = 13.sp)
                            BasicTextField(
                                value = location,
                                onValueChange = { location = it },
                                singleLine = true,
                                textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                                cursorBrush = SolidColor(colors.primaryCta),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Optional Note
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .clickable { showNoteField = !showNoteField }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tambah catatan", color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (showNoteField) "−" else "+", color = colors.textSecondary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    AnimatedVisibility(visible = showNoteField) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                .padding(horizontal = 16.dp, vertical = 13.dp)
                        ) {
                            if (note.isEmpty()) Text("Catatan tambahan...", color = colors.textMuted, fontSize = 13.sp)
                            BasicTextField(
                                value = note,
                                onValueChange = { note = it },
                                textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                                cursorBrush = SolidColor(colors.primaryCta),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Bottom CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (canSave) colors.primaryCta else colors.elevated)
                    .clickable(enabled = canSave) {
                        onSave(
                            initialDraft.copy(
                                type = type,
                                title = title.trim(),
                                amount = amount,
                                accountId = selectedAccount!!.id,
                                categoryId = selectedCategory?.id ?: "cat_other",
                                timestampEpochMs = timestampMs,
                                note = note.trim(),
                                location = location.trim(),
                                items = itemList.toList()
                            )
                        )
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canSave) {
                    Icon(Icons.Filled.Check, null, tint = colors.onPrimaryCta, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = ctaLabel,
                    color = if (canSave) colors.onPrimaryCta else colors.textMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            containerColor = colors.surface
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = strings.sourceAccount,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(accounts, key = { it.id }) { acc ->
                    val bal = balances[acc.id] ?: acc.initialBalance
                    val selected = acc.id == selectedAccountId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) colors.elevated else colors.background)
                            .border(1.dp, if (selected) colors.primaryCta else colors.border, RoundedCornerShape(16.dp))
                            .clickable {
                                selectedAccountId = acc.id
                                showAccountSheet = false
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(acc.name, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(acc.type.labelId, color = colors.textSecondary, fontSize = 11.sp)
                        }
                        Text(Formatters.formatRupiah(bal), color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showCategorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            containerColor = colors.surface
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = strings.category,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(filteredCategories, key = { it.id }) { cat ->
                    val selected = cat.id == selectedCategory?.id
                    val catColor = Color(cat.colorHex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) colors.elevated else colors.background)
                            .border(1.dp, if (selected) colors.primaryCta else colors.border, RoundedCornerShape(16.dp))
                            .clickable {
                                selectedCategoryId = cat.id
                                showCategorySheet = false
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(catColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat.name.firstOrNull()?.uppercase() ?: "•", color = catColor, fontWeight = FontWeight.Bold)
                        }
                        Text(cat.name, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
