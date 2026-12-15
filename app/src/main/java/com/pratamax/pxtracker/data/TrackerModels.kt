package com.pratamax.pxtracker.data

import androidx.compose.runtime.Immutable
import com.pratamax.pxtracker.ui.theme.PxLanguage
import com.pratamax.pxtracker.ui.theme.PxThemeMode

enum class AccountType(val code: String, val labelId: String) {
    BANK("BANK", "Bank"),
    E_WALLET("E_WALLET", "E-Wallet"),
    E_MONEY("E_MONEY", "Kartu Elektronik"),
    CASH("CASH", "Tunai");

    companion object {
        fun fromCode(code: String?): AccountType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BANK
    }
}

enum class TransactionType(val code: String) {
    EXPENSE("EXPENSE"),
    INCOME("INCOME"),
    TRANSFER("TRANSFER");

    companion object {
        fun fromCode(code: String?): TransactionType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EXPENSE
    }
}

enum class SubscriptionCycle(val code: String, val labelId: String) {
    MONTHLY("MONTHLY", "Bulanan"),
    YEARLY("YEARLY", "Tahunan");

    companion object {
        fun fromCode(code: String?): SubscriptionCycle =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MONTHLY
    }
}

enum class EntrySource(val code: String) {
    MANUAL("MANUAL"),
    VOICE("VOICE"),
    RECEIPT("RECEIPT"),
    SUBSCRIPTION("SUBSCRIPTION");

    companion object {
        fun fromCode(code: String?): EntrySource =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MANUAL
    }
}

@Immutable
data class CardPreset(
    val code: String,
    val displayName: String,
    val type: AccountType,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val lightText: Boolean = true,
    val badgeText: String = displayName
)

object CardPresets {
    val all: List<CardPreset> = listOf(
        // Banks
        CardPreset("BCA", "BCA", AccountType.BANK, 0xFF1D4ED8, 0xFF1E3A8A, true, "BCA"),
        CardPreset("MANDIRI", "mandiri", AccountType.BANK, 0xFFEA580C, 0xFFF59E0B, true, "MDR"),
        CardPreset("BRI", "BRI", AccountType.BANK, 0xFF1E40AF, 0xFF1D4ED8, true, "BRI"),
        CardPreset("BNI", "BNI", AccountType.BANK, 0xFFF97316, 0xFFFED7AA, false, "BNI"),
        CardPreset("BSI", "BSI", AccountType.BANK, 0xFF0D9488, 0xFF115E59, true, "BSI"),
        CardPreset("JAGO", "Jago", AccountType.BANK, 0xFFF59E0B, 0xFFD97706, false, "JGO"),
        CardPreset("SEABANK", "SeaBank", AccountType.BANK, 0xFFEA580C, 0xFF0284C7, true, "SEA"),
        CardPreset("BLU", "blu", AccountType.BANK, 0xFF0EA5E9, 0xFF0369A1, true, "BLU"),
        CardPreset("CIMB", "CIMB Niaga", AccountType.BANK, 0xFFB91C1C, 0xFF7F1D1D, true, "CMB"),
        CardPreset("JENIUS", "Jenius", AccountType.BANK, 0xFF0284C7, 0xFF1E3A8A, true, "JNS"),
        // E-Wallets
        CardPreset("GOPAY", "gopay", AccountType.E_WALLET, 0xFF0284C7, 0xFF0EA5E9, true, "GPY"),
        CardPreset("SHOPEEPAY", "ShopeePay", AccountType.E_WALLET, 0xFFF97316, 0xFFDC2626, true, "SPY"),
        CardPreset("OVO", "OVO", AccountType.E_WALLET, 0xFF6D28D9, 0xFF4C1D95, true, "OVO"),
        CardPreset("DANA", "DANA", AccountType.E_WALLET, 0xFF2563EB, 0xFF38BDF8, true, "DNA"),
        CardPreset("LINKAJA", "LinkAja", AccountType.E_WALLET, 0xFFDC2626, 0xFF991B1B, true, "LKA"),
        CardPreset("ASTRAPAY", "AstraPay", AccountType.E_WALLET, 0xFF1D4ED8, 0xFF0284C7, true, "AST"),
        // E-Money Cards
        CardPreset("EMONEY", "Mandiri e-Money", AccountType.E_MONEY, 0xFFF59E0B, 0xFFEA580C, true, "EM"),
        CardPreset("FLAZZ", "BCA Flazz", AccountType.E_MONEY, 0xFF1D4ED8, 0xFF0EA5E9, true, "FLZ"),
        CardPreset("BRIZZI", "BRI Brizzi", AccountType.E_MONEY, 0xFF1E3A8A, 0xFF2563EB, true, "BRZ"),
        CardPreset("TAPCASH", "BNI TapCash", AccountType.E_MONEY, 0xFFEA580C, 0xFFF97316, true, "TPC"),
        CardPreset("JAKCARD", "JakCard", AccountType.E_MONEY, 0xFFDC2626, 0xFF991B1B, true, "JAK"),
        // Cash
        CardPreset("TUNAI", "Tunai", AccountType.CASH, 0xFFFDE68A, 0xFF10B981, false, "CASH")
    )

    fun byCode(code: String): CardPreset =
        all.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: all.first()

    fun byType(type: AccountType): List<CardPreset> = all.filter { it.type == type }
}

@Immutable
data class Account(
    val id: String,
    val name: String,
    val providerCode: String,
    val type: AccountType,
    val designPreset: String = "AUTO",
    val customColorHex: Long? = null,
    val initialBalance: Long = 0L,
    val categoryLabel: String = "Rekening Utama",
    val showCategoryOnCard: Boolean = true,
    val isPrimary: Boolean = false,
    val sortOrder: Int = 0
)

@Immutable
data class Category(
    val id: String,
    val name: String,
    val type: TransactionType,
    val iconKey: String,
    val colorHex: Long
)

@Immutable
data class Transaction(
    val id: String,
    val type: TransactionType,
    val title: String,
    val amount: Long,
    val accountId: String,
    val toAccountId: String? = null,
    val categoryId: String,
    val timestampEpochMs: Long,
    val note: String = "",
    val location: String = "",
    val items: List<String> = emptyList(),
    val source: EntrySource = EntrySource.MANUAL,
    val subscriptionId: String? = null
)

@Immutable
data class Subscription(
    val id: String,
    val name: String,
    val amount: Long,
    val cycle: SubscriptionCycle = SubscriptionCycle.MONTHLY,
    val nextDueDateEpochMs: Long,
    val accountId: String? = null,
    val colorHex: Long = 0xFFB91C1C,
    val active: Boolean = true
)

@Immutable
data class TrackerPreferences(
    val themeMode: PxThemeMode = PxThemeMode.AMOLED,
    val language: PxLanguage = PxLanguage.ID,
    val isBalanceHidden: Boolean = true
)

@Immutable
data class TrackerSnapshot(
    val schemaVersion: Int = 1,
    val preferences: TrackerPreferences = TrackerPreferences(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val subscriptions: List<Subscription> = emptyList()
)

@Immutable
data class TransactionDraft(
    val editingTransactionId: String? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val title: String = "",
    val amount: Long = 0L,
    val accountId: String = "",
    val categoryId: String = "cat_food",
    val timestampEpochMs: Long = System.currentTimeMillis(),
    val note: String = "",
    val location: String = "",
    val items: List<String> = emptyList(),
    val source: EntrySource = EntrySource.MANUAL
)

@Immutable
data class PeriodFilter(
    val year: Int?, // null = All Periods
    val month: Int? // 0..11 Calendar.MONTH, null = All Periods
) {
    val isAll: Boolean get() = year == null || month == null
}

object TrackerDomain {
    fun computeAccountBalance(account: Account, transactions: List<Transaction>): Long {
        var balance = account.initialBalance
        for (tx in transactions) {
            when (tx.type) {
                TransactionType.INCOME -> if (tx.accountId == account.id) balance += tx.amount
                TransactionType.EXPENSE -> if (tx.accountId == account.id) balance -= tx.amount
                TransactionType.TRANSFER -> {
                    if (tx.accountId == account.id) balance -= tx.amount
                    if (tx.toAccountId == account.id) balance += tx.amount
                }
            }
        }
        return balance
    }

    fun computeTotalBalance(accounts: List<Account>, transactions: List<Transaction>): Long =
        accounts.sumOf { computeAccountBalance(it, transactions) }

    fun computeBalanceAfterDraft(currentBalance: Long, draftType: TransactionType, draftAmount: Long): Long =
        when (draftType) {
            TransactionType.INCOME -> currentBalance + draftAmount
            TransactionType.EXPENSE, TransactionType.TRANSFER -> currentBalance - draftAmount
        }

    fun computeMonthlySubscriptionTotal(subscriptions: List<Subscription>): Long =
        subscriptions.filter { it.active }.sumOf { sub ->
            when (sub.cycle) {
                SubscriptionCycle.MONTHLY -> sub.amount
                SubscriptionCycle.YEARLY -> sub.amount / 12L
            }
        }

    fun advanceDueDate(epochMs: Long, cycle: SubscriptionCycle): Long {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = epochMs }
        when (cycle) {
            SubscriptionCycle.MONTHLY -> cal.add(java.util.Calendar.MONTH, 1)
            SubscriptionCycle.YEARLY -> cal.add(java.util.Calendar.YEAR, 1)
        }
        return cal.timeInMillis
    }
}
