package com.pratamax.pxtracker.core

import com.pratamax.pxtracker.data.EntrySource
import com.pratamax.pxtracker.data.TransactionDraft
import com.pratamax.pxtracker.data.TransactionType
import java.util.Locale

object VoiceTransactionParser {

    private val amountRegex = Regex(
        """(?i)(?:rp\.?\s*)?(\d+(?:[.,]\d+)?)\s*(juta|jt|ribu|rb|k)?\b"""
    )

    fun parse(
        rawTranscript: String,
        defaultAccountId: String,
        source: EntrySource = EntrySource.VOICE
    ): TransactionDraft {
        val cleaned = rawTranscript.trim()
        val lower = cleaned.lowercase(Locale.ROOT)

        var parsedAmount = 0L
        var bestMatchRange: IntRange? = null

        val matches = amountRegex.findAll(cleaned).toList()
        for (match in matches) {
            val numberStr = match.groupValues[1]
            val suffix = match.groupValues[2].lowercase(Locale.ROOT)
            val value = parseNumberToken(numberStr, suffix)
            if (value >= parsedAmount) {
                parsedAmount = value
                bestMatchRange = match.range
            }
        }

        val rawTitle = if (bestMatchRange != null) {
            (cleaned.substring(0, bestMatchRange.first) + " " + cleaned.substring(bestMatchRange.last + 1))
                .replace(Regex("""(?i)\b(rp|rupiah|sebesar|bayar|beli|untuk|di)\b"""), " ")
                .replace(Regex("""\s+"""), " ")
                .trim()
        } else {
            cleaned
        }

        val isIncome = lower.contains("gaji") ||
            lower.contains("bonus") ||
            lower.contains("masuk") ||
            lower.contains("terima") ||
            lower.contains("pendapatan") ||
            lower.contains("freelance") ||
            lower.contains("dividen")

        val type = if (isIncome) TransactionType.INCOME else TransactionType.EXPENSE
        val categoryId = guessCategoryId(lower, type)

        val finalTitle = rawTitle.ifBlank {
            if (isIncome) "Pemasukan Suara" else "Transaksi Suara"
        }.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }

        val prefix = if (source == EntrySource.RECEIPT) "Foto struk" else "Input suara"
        return TransactionDraft(
            type = type,
            title = finalTitle,
            amount = parsedAmount,
            accountId = defaultAccountId,
            categoryId = categoryId,
            timestampEpochMs = System.currentTimeMillis(),
            note = "$prefix: \"$cleaned\"",
            source = source
        )
    }

    private fun parseNumberToken(numRaw: String, suffix: String): Long {
        val multiplier = when (suffix) {
            "juta", "jt" -> 1_000_000.0
            "ribu", "rb", "k" -> 1_000.0
            else -> 1.0
        }
        return if (multiplier > 1.0) {
            val normalized = numRaw.replace(',', '.')
            ((normalized.toDoubleOrNull() ?: 0.0) * multiplier).toLong()
        } else {
            val digitsOnly = numRaw.replace(".", "").replace(",", "")
            digitsOnly.toLongOrNull() ?: 0L
        }
    }

    private fun guessCategoryId(lower: String, type: TransactionType): String {
        if (type == TransactionType.INCOME) {
            return when {
                lower.contains("gaji") -> "cat_salary"
                lower.contains("invest") || lower.contains("dividen") -> "cat_invest"
                else -> "cat_bonus"
            }
        }
        return when {
            lower.contains("spbu") || lower.contains("bensin") || lower.contains("pertalite") ||
                lower.contains("pertamax") || lower.contains("parkir") || lower.contains("tol") ||
                lower.contains("grab") || lower.contains("gojek") || lower.contains("ojol") -> "cat_transport"

            lower.contains("netflix") || lower.contains("spotify") || lower.contains("youtube") ||
                lower.contains("listrik") || lower.contains("pln") || lower.contains("wifi") ||
                lower.contains("internet") || lower.contains("pulsa") || lower.contains("tagihan") -> "cat_bills"

            lower.contains("kopi") || lower.contains("makan") || lower.contains("minum") ||
                lower.contains("nasi") || lower.contains("bakso") || lower.contains("mie") ||
                lower.contains("cafe") || lower.contains("jajan") || lower.contains("sarapan") -> "cat_food"

            lower.contains("shopee") || lower.contains("tokopedia") || lower.contains("baju") ||
                lower.contains("sepatu") || lower.contains("indomaret") || lower.contains("alfamart") -> "cat_shopping"

            lower.contains("obat") || lower.contains("dokter") || lower.contains("apotek") ||
                lower.contains("klinik") -> "cat_health"

            lower.contains("bioskop") || lower.contains("game") || lower.contains("steam") ||
                lower.contains("nonton") -> "cat_entertain"

            else -> "cat_food"
        }
    }
}
