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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.AccountType
import com.pratamax.pxtracker.data.CardPresets
import com.pratamax.pxtracker.ui.components.GlassCircleButton
import com.pratamax.pxtracker.ui.components.WalletCardVisual
import com.pratamax.pxtracker.ui.theme.LocalPxColors
import com.pratamax.pxtracker.ui.theme.LocalPxStrings
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(
    editingAccount: Account? = null,
    isBalanceHidden: Boolean,
    onBack: () -> Unit,
    onSave: (Account) -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    var selectedType by remember { mutableStateOf(editingAccount?.type ?: AccountType.BANK) }
    var providerCode by remember { mutableStateOf(editingAccount?.providerCode ?: "BCA") }
    var designPreset by remember { mutableStateOf(editingAccount?.designPreset ?: "AUTO") }
    var customColorHex by remember { mutableStateOf(editingAccount?.customColorHex) }
    var customName by remember { mutableStateOf(editingAccount?.name ?: "") }
    var initialBalanceText by remember {
        mutableStateOf(
            if (editingAccount != null && editingAccount.initialBalance != 0L) editingAccount.initialBalance.toString()
            else ""
        )
    }
    var categoryLabel by remember { mutableStateOf(editingAccount?.categoryLabel ?: "Rekening Utama") }
    var showCategoryOnCard by remember { mutableStateOf(editingAccount?.showCategoryOnCard ?: true) }

    var showProviderSheet by remember { mutableStateOf(false) }
    var showDesignSheet by remember { mutableStateOf(false) }

    val activePreset = CardPresets.byCode(providerCode)
    val parsedInitialBalance = initialBalanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val previewAccount = Account(
        id = editingAccount?.id ?: "preview",
        name = customName.ifBlank { activePreset.displayName },
        providerCode = providerCode,
        type = selectedType,
        designPreset = designPreset,
        customColorHex = customColorHex,
        initialBalance = parsedInitialBalance,
        categoryLabel = categoryLabel,
        showCategoryOnCard = showCategoryOnCard,
        isPrimary = editingAccount?.isPrimary ?: false
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
    ) {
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
                text = if (editingAccount != null) "Ubah Akun" else strings.addAccountTitle,
                color = colors.textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WalletCardVisual(
                    account = previewAccount,
                    balance = parsedInitialBalance,
                    isBalanceHidden = isBalanceHidden,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 4 Account Type Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AccountType.entries) { type ->
                        val active = type == selectedType
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (active) colors.primaryCta else colors.surface)
                                .border(1.dp, if (active) Color.Transparent else colors.border, RoundedCornerShape(18.dp))
                                .clickable {
                                    selectedType = type
                                    val firstForType = CardPresets.byType(type).firstOrNull()
                                    if (firstForType != null) {
                                        providerCode = firstForType.code
                                        designPreset = "AUTO"
                                        customColorHex = null
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = type.labelId,
                                color = if (active) colors.onPrimaryCta else colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Provider Row (not needed for Cash)
            if (selectedType != AccountType.CASH) {
                item {
                    SelectorFormRow(
                        title = activePreset.displayName,
                        subtitle = "Bank atau e-wallet",
                        onClick = { showProviderSheet = true }
                    )
                }
            }

            // Card Design Row
            item {
                SelectorFormRow(
                    title = when {
                        customColorHex != null -> "Warna Polos"
                        designPreset == "AUTO" -> "Otomatis"
                        else -> CardPresets.byCode(designPreset).displayName
                    },
                    subtitle = "Desain kartu",
                    onClick = { showDesignSheet = true }
                )
            }

            // Optional Name
            item {
                SimpleInputBox(
                    value = customName,
                    onValueChange = { customName = it },
                    placeholder = "Nama (opsional)"
                )
            }

            // Initial Balance + Quick Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleInputBox(
                        value = initialBalanceText,
                        onValueChange = { initialBalanceText = it.filter { ch -> ch.isDigit() }.take(12) },
                        placeholder = "Saldo awal (Rp 0)",
                        keyboardType = KeyboardType.Number
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            100_000L to "+100rb",
                            500_000L to "+500rb",
                            1_000_000L to "+1jt",
                            5_000_000L to "+5jt"
                        ).forEach { (delta, lbl) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        initialBalanceText = (parsedInitialBalance + delta).toString()
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, color = colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Category label presets
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Rekening Utama", "Tabungan", "Harian", "Darurat", "Belanja")) { lbl ->
                        val active = categoryLabel == lbl
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) colors.elevated else colors.surface)
                                .border(1.dp, if (active) colors.primaryCta else colors.border, RoundedCornerShape(14.dp))
                                .clickable { categoryLabel = lbl }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(lbl, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Show Category Toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tampilkan kategori di kartu",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = showCategoryOnCard,
                        onCheckedChange = { showCategoryOnCard = it }
                    )
                }
            }
        }

        // Save CTA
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
                    .background(colors.primaryCta)
                    .clickable {
                        val saved = Account(
                            id = editingAccount?.id ?: "acc_${UUID.randomUUID().toString().take(8)}",
                            name = customName.trim().ifBlank { activePreset.displayName },
                            providerCode = providerCode,
                            type = selectedType,
                            designPreset = designPreset,
                            customColorHex = customColorHex,
                            initialBalance = parsedInitialBalance,
                            categoryLabel = categoryLabel,
                            showCategoryOnCard = showCategoryOnCard,
                            isPrimary = editingAccount?.isPrimary ?: false,
                            sortOrder = editingAccount?.sortOrder ?: 99
                        )
                        onSave(saved)
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Check, null, tint = colors.onPrimaryCta, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.save, color = colors.onPrimaryCta, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showProviderSheet) {
        val providers = CardPresets.byType(selectedType)
        ModalBottomSheet(onDismissRequest = { showProviderSheet = false }, containerColor = colors.surface) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("Pilih ${selectedType.labelId}", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                }
                items(providers, key = { it.code }) { preset ->
                    val selected = preset.code == providerCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) colors.elevated else colors.background)
                            .border(1.dp, if (selected) colors.primaryCta else colors.border, RoundedCornerShape(16.dp))
                            .clickable {
                                providerCode = preset.code
                                showProviderSheet = false
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(preset.primaryColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.badgeText.take(3),
                                color = if (preset.lightText) Color.White else Color(0xFF064E3B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(preset.displayName, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showDesignSheet) {
        val solidColors = listOf(0xFF18181B, 0xFF1D4ED8, 0xFF0D9488, 0xFFEA580C, 0xFFB91C1C, 0xFF6D28D9, 0xFF15803D)
        ModalBottomSheet(onDismissRequest = { showDesignSheet = false }, containerColor = colors.surface) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Desain Kartu", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                item {
                    Text("Warna Polos", color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(solidColors) { hex ->
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (customColorHex == hex) 2.5.dp else 1.dp,
                                        color = if (customColorHex == hex) colors.primaryCta else colors.border,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        customColorHex = hex
                                        showDesignSheet = false
                                    }
                            )
                        }
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.elevated)
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable {
                                designPreset = "AUTO"
                                customColorHex = null
                                showDesignSheet = false
                            }
                            .padding(14.dp)
                    ) {
                        Text("Otomatis (mengikuti bank/e-wallet)", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                items(CardPresets.all, key = { it.code }) { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(preset.primaryColorHex))
                            .clickable {
                                designPreset = preset.code
                                customColorHex = null
                                showDesignSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = preset.displayName,
                            color = if (preset.lightText) Color.White else Color(0xFF064E3B),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = preset.type.labelId,
                            color = (if (preset.lightText) Color.White else Color(0xFF064E3B)).copy(alpha = 0.75f),
                            fontSize = 11.sp
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun SelectorFormRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalPxColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = colors.textMuted, fontSize = 11.sp)
        }
        Text("▾", color = colors.textSecondary, fontSize = 14.sp)
    }
}

@Composable
private fun SimpleInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val colors = LocalPxColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        if (value.isEmpty()) {
            Text(placeholder, color = colors.textMuted, fontSize = 14.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            cursorBrush = SolidColor(colors.primaryCta),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
