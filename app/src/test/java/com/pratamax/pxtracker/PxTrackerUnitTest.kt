package com.pratamax.pxtracker

import com.pratamax.pxtracker.core.VoiceTransactionParser
import com.pratamax.pxtracker.core.updater.GitHubUpdater
import com.pratamax.pxtracker.data.Account
import com.pratamax.pxtracker.data.AccountType
import com.pratamax.pxtracker.data.PxTrackerStore
import com.pratamax.pxtracker.data.Subscription
import com.pratamax.pxtracker.data.SubscriptionCycle
import com.pratamax.pxtracker.data.TrackerDomain
import com.pratamax.pxtracker.data.Transaction
import com.pratamax.pxtracker.data.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PxTrackerUnitTest {

    @Test
    fun voiceParser_extractsSpbuAndPlainNumber() {
        val draft = VoiceTransactionParser.parse("SPBU 5000", "acc_bca")
        assertEquals("SPBU", draft.title)
        assertEquals(5_000L, draft.amount)
        assertEquals(TransactionType.EXPENSE, draft.type)
        assertEquals("cat_transport", draft.categoryId)
    }

    @Test
    fun voiceParser_extractsRbAndJtSuffixes() {
        val coffee = VoiceTransactionParser.parse("Kopi Susu 25rb", "acc_bca")
        assertEquals(25_000L, coffee.amount)
        assertEquals("cat_food", coffee.categoryId)

        val salary = VoiceTransactionParser.parse("Gaji bulan ini 5.5jt", "acc_bca")
        assertEquals(5_500_000L, salary.amount)
        assertEquals(TransactionType.INCOME, salary.type)
        assertEquals("cat_salary", salary.categoryId)
    }

    @Test
    fun domain_computesBalancesAndTransferInvariance() {
        val bca = Account("acc_bca", "BCA", "BCA", AccountType.BANK, initialBalance = 1_000_000L)
        val gopay = Account("acc_gopay", "GoPay", "GOPAY", AccountType.E_WALLET, initialBalance = 200_000L)

        val txs = listOf(
            Transaction("t1", TransactionType.INCOME, "Gaji", 500_000L, "acc_bca", categoryId = "cat_salary", timestampEpochMs = 1L),
            Transaction("t2", TransactionType.EXPENSE, "Kopi", 25_000L, "acc_bca", categoryId = "cat_food", timestampEpochMs = 2L),
            Transaction("t3", TransactionType.TRANSFER, "Topup", 100_000L, "acc_bca", toAccountId = "acc_gopay", categoryId = "cat_transfer", timestampEpochMs = 3L)
        )

        assertEquals(1_375_000L, TrackerDomain.computeAccountBalance(bca, txs))
        assertEquals(300_000L, TrackerDomain.computeAccountBalance(gopay, txs))
        assertEquals(1_675_000L, TrackerDomain.computeTotalBalance(listOf(bca, gopay), txs))
    }

    @Test
    fun domain_liveBalancePreviewDelta() {
        assertEquals(4_765_000L, TrackerDomain.computeBalanceAfterDraft(4_790_000L, TransactionType.EXPENSE, 25_000L))
        assertEquals(4_815_000L, TrackerDomain.computeBalanceAfterDraft(4_790_000L, TransactionType.INCOME, 25_000L))
    }

    @Test
    fun store_jsonRoundTripPreservesSnapshot() {
        val original = PxTrackerStore.createStarterSnapshot(nowMs = 1_765_770_300_000L)
        val json = PxTrackerStore.serialize(original)
        val restored = PxTrackerStore.deserialize(json)

        assertEquals(PxTrackerStore.CURRENT_SCHEMA_VERSION, restored.schemaVersion)
        assertEquals(original.accounts.size, restored.accounts.size)
        assertEquals(original.transactions.size, restored.transactions.size)
        assertEquals(original.subscriptions.size, restored.subscriptions.size)
        assertEquals(original.preferences.themeMode, restored.preferences.themeMode)
    }

    @Test
    fun domain_monthlySubscriptionTotalHandlesYearlyDivision() {
        val subs = listOf(
            Subscription("s1", "Netflix", 120_000L, SubscriptionCycle.MONTHLY, 0L),
            Subscription("s2", "Cloud", 1_200_000L, SubscriptionCycle.YEARLY, 0L)
        )
        assertEquals(220_000L, TrackerDomain.computeMonthlySubscriptionTotal(subs))
    }

    @Test
    fun updater_comparesSemanticVersions() {
        assertTrue(GitHubUpdater.isVersionNewer("v1.0.1", "1.0.0"))
        assertTrue(GitHubUpdater.isVersionNewer("v1.1.0", "1.0.9"))
        assertFalse(GitHubUpdater.isVersionNewer("v1.0.0", "1.0.0"))
        assertFalse(GitHubUpdater.isVersionNewer("v0.9.9", "1.0.0"))
    }
}
