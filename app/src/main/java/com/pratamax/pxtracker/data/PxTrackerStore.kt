package com.pratamax.pxtracker.data

import android.content.Context
import com.pratamax.pxtracker.ui.theme.PxLanguage
import com.pratamax.pxtracker.ui.theme.PxThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class PxTrackerStore(private val context: Context) {

    private val storeFile: File
        get() = File(context.filesDir, "px_tracker_store.json")

    fun load(): TrackerSnapshot {
        val file = storeFile
        if (!file.exists()) {
            val initial = createStarterSnapshot()
            save(initial)
            return initial
        }
        return runCatching {
            deserialize(file.readText(Charsets.UTF_8))
        }.getOrElse {
            createStarterSnapshot()
        }
    }

    fun save(snapshot: TrackerSnapshot) {
        val json = serialize(snapshot)
        val tmp = File(context.filesDir, "px_tracker_store.json.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        if (!tmp.renameTo(storeFile)) {
            storeFile.writeText(json, Charsets.UTF_8)
            tmp.delete()
        }
    }

    fun exportToJson(snapshot: TrackerSnapshot): String = serialize(snapshot)

    fun importFromJson(rawJson: String): Result<TrackerSnapshot> = runCatching {
        val parsed = deserialize(rawJson)
        save(parsed)
        parsed
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 1

        fun defaultCategories(): List<Category> = listOf(
            Category("cat_food", "Makan & Minum", TransactionType.EXPENSE, "food", 0xFF38BDF8),
            Category("cat_bills", "Tagihan & Utilitas", TransactionType.EXPENSE, "bills", 0xFFF59E0B),
            Category("cat_transport", "Transportasi", TransactionType.EXPENSE, "transport", 0xFF60A5FA),
            Category("cat_shopping", "Belanja", TransactionType.EXPENSE, "shopping", 0xFFF472B6),
            Category("cat_entertain", "Hiburan", TransactionType.EXPENSE, "entertain", 0xFFA78BFA),
            Category("cat_health", "Kesehatan", TransactionType.EXPENSE, "health", 0xFF34D399),
            Category("cat_other", "Lainnya", TransactionType.EXPENSE, "other", 0xFF71717A),
            Category("cat_salary", "Gaji Pokok", TransactionType.INCOME, "salary", 0xFF22C55E),
            Category("cat_bonus", "Bonus & Freelance", TransactionType.INCOME, "bonus", 0xFF10B981),
            Category("cat_invest", "Investasi", TransactionType.INCOME, "invest", 0xFF38BDF8),
            Category("cat_transfer", "Transfer", TransactionType.TRANSFER, "transfer", 0xFFA1A1AA)
        )

        fun createStarterSnapshot(nowMs: Long = System.currentTimeMillis()): TrackerSnapshot {
            val calToday = Calendar.getInstance().apply { timeInMillis = nowMs }
            val yesterday = (calToday.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
            val nextMonth14 = (calToday.clone() as Calendar).apply {
                add(Calendar.MONTH, 1)
                set(Calendar.DAY_OF_MONTH, 14)
            }.timeInMillis

            val accounts = listOf(
                Account("acc_bca", "Bank BCA", "BCA", AccountType.BANK, initialBalance = 120_000L, categoryLabel = "Rekening Utama", isPrimary = true, sortOrder = 0),
                Account("acc_gopay", "GoPay", "GOPAY", AccountType.E_WALLET, initialBalance = 350_000L, categoryLabel = "Harian", sortOrder = 1),
                Account("acc_tunai", "Tunai", "TUNAI", AccountType.CASH, initialBalance = 250_000L, categoryLabel = "Dompet", sortOrder = 2),
                Account("acc_bri", "Bank BRI", "BRI", AccountType.BANK, initialBalance = 1_500_000L, categoryLabel = "Tabungan", sortOrder = 3),
                Account("acc_mandiri", "Bank Mandiri", "MANDIRI", AccountType.BANK, initialBalance = 850_000L, categoryLabel = "Cadangan", sortOrder = 4),
                Account("acc_shopeepay", "ShopeePay", "SHOPEEPAY", AccountType.E_WALLET, initialBalance = 180_000L, categoryLabel = "Belanja", sortOrder = 5)
            )

            val transactions = listOf(
                Transaction("tx_1", TransactionType.EXPENSE, "Kopi Susu", 25_000L, "acc_bca", categoryId = "cat_food", timestampEpochMs = nowMs - 1_200_000L),
                Transaction("tx_2", TransactionType.INCOME, "Gajian", 5_000_000L, "acc_bca", categoryId = "cat_salary", timestampEpochMs = yesterday + 3_600_000L),
                Transaction("tx_3", TransactionType.EXPENSE, "Pertalite", 5_000L, "acc_bca", categoryId = "cat_transport", timestampEpochMs = yesterday + 1_800_000L),
                Transaction("tx_4", TransactionType.EXPENSE, "Netflix", 300_000L, "acc_bca", categoryId = "cat_bills", timestampEpochMs = yesterday + 1_200_000L, source = EntrySource.SUBSCRIPTION, subscriptionId = "sub_netflix"),
                Transaction("tx_5", TransactionType.EXPENSE, "Admin Transfer", 1_000L, "acc_gopay", categoryId = "cat_other", timestampEpochMs = yesterday),
                Transaction("tx_6", TransactionType.EXPENSE, "Makan Siang", 35_000L, "acc_tunai", categoryId = "cat_food", timestampEpochMs = yesterday - 7_200_000L)
            )

            val subscriptions = listOf(
                Subscription("sub_netflix", "Netflix", 186_000L, SubscriptionCycle.MONTHLY, nextMonth14, "acc_bca", 0xFFB91C1C),
                Subscription("sub_youtube", "YouTube Premium", 69_000L, SubscriptionCycle.MONTHLY, nextMonth14, "acc_gopay", 0xFFDC2626),
                Subscription("sub_spotify", "Spotify", 54_990L, SubscriptionCycle.MONTHLY, nextMonth14, null, 0xFF15803D)
            )

            return TrackerSnapshot(
                schemaVersion = CURRENT_SCHEMA_VERSION,
                preferences = TrackerPreferences(
                    themeMode = PxThemeMode.AMOLED,
                    language = PxLanguage.ID,
                    isBalanceHidden = true
                ),
                accounts = accounts,
                categories = defaultCategories(),
                transactions = transactions,
                subscriptions = subscriptions
            )
        }

        fun serialize(snapshot: TrackerSnapshot): String {
            val root = JSONObject()
            root.put("schemaVersion", CURRENT_SCHEMA_VERSION)
            root.put("updatedAtEpochMs", System.currentTimeMillis())

            val prefs = JSONObject().apply {
                put("themeMode", snapshot.preferences.themeMode.code)
                put("language", snapshot.preferences.language.code)
                put("isBalanceHidden", snapshot.preferences.isBalanceHidden)
            }
            root.put("preferences", prefs)

            val accArr = JSONArray()
            snapshot.accounts.forEach { a ->
                accArr.put(JSONObject().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("providerCode", a.providerCode)
                    put("type", a.type.code)
                    put("designPreset", a.designPreset)
                    if (a.customColorHex != null) put("customColorHex", a.customColorHex)
                    put("initialBalance", a.initialBalance)
                    put("categoryLabel", a.categoryLabel)
                    put("showCategoryOnCard", a.showCategoryOnCard)
                    put("isPrimary", a.isPrimary)
                    put("sortOrder", a.sortOrder)
                })
            }
            root.put("accounts", accArr)

            val catArr = JSONArray()
            snapshot.categories.forEach { c ->
                catArr.put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("type", c.type.code)
                    put("iconKey", c.iconKey)
                    put("colorHex", c.colorHex)
                })
            }
            root.put("categories", catArr)

            val txArr = JSONArray()
            snapshot.transactions.forEach { t ->
                txArr.put(JSONObject().apply {
                    put("id", t.id)
                    put("type", t.type.code)
                    put("title", t.title)
                    put("amount", t.amount)
                    put("accountId", t.accountId)
                    if (t.toAccountId != null) put("toAccountId", t.toAccountId)
                    put("categoryId", t.categoryId)
                    put("timestampEpochMs", t.timestampEpochMs)
                    put("note", t.note)
                    put("location", t.location)
                    put("items", JSONArray(t.items))
                    put("source", t.source.code)
                    if (t.subscriptionId != null) put("subscriptionId", t.subscriptionId)
                })
            }
            root.put("transactions", txArr)

            val subArr = JSONArray()
            snapshot.subscriptions.forEach { s ->
                subArr.put(JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("amount", s.amount)
                    put("cycle", s.cycle.code)
                    put("nextDueDateEpochMs", s.nextDueDateEpochMs)
                    if (s.accountId != null) put("accountId", s.accountId)
                    put("colorHex", s.colorHex)
                    put("active", s.active)
                })
            }
            root.put("subscriptions", subArr)

            return root.toString(2)
        }

        fun deserialize(raw: String): TrackerSnapshot {
            val root = JSONObject(raw)
            val version = root.optInt("schemaVersion", CURRENT_SCHEMA_VERSION)
            val prefsObj = root.optJSONObject("preferences")
            val prefs = TrackerPreferences(
                themeMode = PxThemeMode.fromCode(prefsObj?.optString("themeMode")),
                language = PxLanguage.fromCode(prefsObj?.optString("language")),
                isBalanceHidden = prefsObj?.optBoolean("isBalanceHidden", true) ?: true
            )

            val accounts = mutableListOf<Account>()
            val accArr = root.optJSONArray("accounts")
            if (accArr != null) {
                for (i in 0 until accArr.length()) {
                    val o = accArr.optJSONObject(i) ?: continue
                    accounts.add(
                        Account(
                            id = o.optString("id", "acc_$i"),
                            name = o.optString("name", "Akun"),
                            providerCode = o.optString("providerCode", "BCA"),
                            type = AccountType.fromCode(o.optString("type")),
                            designPreset = o.optString("designPreset", "AUTO"),
                            customColorHex = if (o.has("customColorHex") && !o.isNull("customColorHex")) o.optLong("customColorHex") else null,
                            initialBalance = o.optLong("initialBalance", 0L),
                            categoryLabel = o.optString("categoryLabel", "Rekening Utama"),
                            showCategoryOnCard = o.optBoolean("showCategoryOnCard", true),
                            isPrimary = o.optBoolean("isPrimary", false),
                            sortOrder = o.optInt("sortOrder", i)
                        )
                    )
                }
            }

            val categories = mutableListOf<Category>()
            val catArr = root.optJSONArray("categories")
            if (catArr != null) {
                for (i in 0 until catArr.length()) {
                    val o = catArr.optJSONObject(i) ?: continue
                    categories.add(
                        Category(
                            id = o.optString("id", "cat_$i"),
                            name = o.optString("name", "Lainnya"),
                            type = TransactionType.fromCode(o.optString("type")),
                            iconKey = o.optString("iconKey", "other"),
                            colorHex = o.optLong("colorHex", 0xFF71717A)
                        )
                    )
                }
            }

            val transactions = mutableListOf<Transaction>()
            val txArr = root.optJSONArray("transactions")
            if (txArr != null) {
                for (i in 0 until txArr.length()) {
                    val o = txArr.optJSONObject(i) ?: continue
                    val itemsList = mutableListOf<String>()
                    val itemsArr = o.optJSONArray("items")
                    if (itemsArr != null) {
                        for (j in 0 until itemsArr.length()) {
                            val item = itemsArr.optString(j, "").trim()
                            if (item.isNotEmpty()) itemsList.add(item)
                        }
                    }
                    transactions.add(
                        Transaction(
                            id = o.optString("id", "tx_$i"),
                            type = TransactionType.fromCode(o.optString("type")),
                            title = o.optString("title", "Transaksi"),
                            amount = o.optLong("amount", 0L),
                            accountId = o.optString("accountId", ""),
                            toAccountId = o.optString("toAccountId", "").ifBlank { null },
                            categoryId = o.optString("categoryId", "cat_other"),
                            timestampEpochMs = o.optLong("timestampEpochMs", System.currentTimeMillis()),
                            note = o.optString("note", ""),
                            location = o.optString("location", ""),
                            items = itemsList,
                            source = EntrySource.fromCode(o.optString("source")),
                            subscriptionId = o.optString("subscriptionId", "").ifBlank { null }
                        )
                    )
                }
            }

            val subscriptions = mutableListOf<Subscription>()
            val subArr = root.optJSONArray("subscriptions")
            if (subArr != null) {
                for (i in 0 until subArr.length()) {
                    val o = subArr.optJSONObject(i) ?: continue
                    subscriptions.add(
                        Subscription(
                            id = o.optString("id", "sub_$i"),
                            name = o.optString("name", "Langganan"),
                            amount = o.optLong("amount", 0L),
                            cycle = SubscriptionCycle.fromCode(o.optString("cycle")),
                            nextDueDateEpochMs = o.optLong("nextDueDateEpochMs", System.currentTimeMillis()),
                            accountId = o.optString("accountId", "").ifBlank { null },
                            colorHex = o.optLong("colorHex", 0xFFB91C1C),
                            active = o.optBoolean("active", true)
                        )
                    )
                }
            }

            return TrackerSnapshot(
                schemaVersion = version,
                preferences = prefs,
                accounts = accounts,
                categories = if (categories.isEmpty()) defaultCategories() else categories,
                transactions = transactions,
                subscriptions = subscriptions
            )
        }
    }
}
