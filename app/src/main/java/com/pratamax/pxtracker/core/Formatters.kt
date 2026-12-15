package com.pratamax.pxtracker.core

import com.pratamax.pxtracker.data.PeriodFilter
import com.pratamax.pxtracker.data.Transaction
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    private val idLocale = Locale("id", "ID")
    private val rupiahSymbols = DecimalFormatSymbols(idLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    fun formatRupiah(amount: Long, withSign: Boolean = false, masked: Boolean = false): String {
        if (masked) return "Rp ••••••"
        val df = DecimalFormat("#,###", rupiahSymbols)
        val absText = df.format(kotlin.math.abs(amount))
        return when {
            amount < 0 -> "- Rp $absText"
            withSign && amount > 0 -> "+ Rp $absText"
            else -> "Rp $absText"
        }
    }

    fun formatTime(epochMs: Long): String =
        SimpleDateFormat("HH:mm", idLocale).format(Date(epochMs))

    fun formatFullDateTime(epochMs: Long): String =
        SimpleDateFormat("d MMMM yyyy • HH:mm", idLocale).format(Date(epochMs))

    fun formatShortDate(epochMs: Long): String =
        SimpleDateFormat("d MMM", idLocale).format(Date(epochMs))

    fun formatDueDate(epochMs: Long): String =
        SimpleDateFormat("d MMMM yyyy", idLocale).format(Date(epochMs))

    fun formatInputDate(epochMs: Long): String =
        SimpleDateFormat("EEEE, d MMM yyyy", idLocale).format(Date(epochMs))

    fun formatMonthYear(year: Int, month: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", idLocale).format(cal.time)
    }

    fun dayGroupKey(epochMs: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun dayGroupLabel(dayStartMs: Long, todayLabel: String, yesterdayLabel: String): String {
        val todayStart = dayGroupKey(System.currentTimeMillis())
        val yesterdayStart = Calendar.getInstance().apply {
            timeInMillis = todayStart
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis
        return when (dayStartMs) {
            todayStart -> todayLabel
            yesterdayStart -> yesterdayLabel
            else -> SimpleDateFormat("d MMM yyyy", idLocale).format(Date(dayStartMs))
        }
    }

    fun filterByPeriod(transactions: List<Transaction>, filter: PeriodFilter): List<Transaction> {
        if (filter.isAll) return transactions
        val cal = Calendar.getInstance()
        return transactions.filter { tx ->
            cal.timeInMillis = tx.timestampEpochMs
            cal.get(Calendar.YEAR) == filter.year && cal.get(Calendar.MONTH) == filter.month
        }
    }

    fun recentPeriodOptions(count: Int = 12): List<PeriodFilter> {
        val list = mutableListOf(PeriodFilter(null, null))
        val cal = Calendar.getInstance()
        repeat(count) {
            list.add(PeriodFilter(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH)))
            cal.add(Calendar.MONTH, -1)
        }
        return list
    }
}
