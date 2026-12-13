// File: app/src/main/java/com/ebanking/bear/util/CurrencyFormatter.kt
package com.ebanking.bear.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyFormatter {

    private val indonesianLocale: Locale = Locale.forLanguageTag("id-ID")

    private val indonesianSymbols: DecimalFormatSymbols = DecimalFormatSymbols(indonesianLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val bearFormat: DecimalFormat
        get() = DecimalFormat("#,##0.00", indonesianSymbols)

    private val wholeNumberFormat: DecimalFormat
        get() = DecimalFormat("#,##0", indonesianSymbols)

    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", indonesianLocale)

    private val usernameRegex = Regex("^[a-z0-9._-]{3,30}$")
    private val pinRegex = Regex("^\\d{6}$")
    private val accountNumberRegex = Regex("^BR-[A-Z0-9]{4}-[A-Z0-9]{4}$")

    fun formatBear(amount: Double): String {
        val safeAmount = if (amount.isFinite()) amount else 0.0
        return "B ${bearFormat.format(safeAmount)}"
    }

    fun formatSignedBear(amount: Double, isIncoming: Boolean): String {
        val prefix = if (isIncoming) "+" else "-"
        return "$prefix${formatBear(abs(amount))}"
    }

    fun formatBearWhole(amount: Double): String {
        val safeAmount = if (amount.isFinite()) amount else 0.0
        return if (safeAmount % 1.0 == 0.0) {
            wholeNumberFormat.format(safeAmount.roundToLong())
        } else {
            bearFormat.format(safeAmount)
        }
    }

    fun formatIdr(amountIdr: Double): String {
        val safeAmount = if (amountIdr.isFinite()) amountIdr.roundToLong() else 0L
        return "Rp ${wholeNumberFormat.format(safeAmount)}"
    }

    fun computeDynamicRateIdr(circulatingSupply: Double, maxSupply: Double = 4000.0): Double {
        if (maxSupply <= 0.0) return 500.0
        val clamped = circulatingSupply.coerceIn(0.0, maxSupply)
        return 500.0 * (1.0 + (clamped / maxSupply))
    }

    fun formatIsoDate(isoTimestamp: String?): String {
        if (isoTimestamp.isNullOrBlank()) return "-"
        return try {
            val zoned = OffsetDateTime.parse(isoTimestamp)
                .atZoneSameInstant(ZoneId.systemDefault())
            dateTimeFormatter.format(zoned)
        } catch (_: Exception) {
            try {
                val zoned = Instant.parse(isoTimestamp).atZone(ZoneId.systemDefault())
                dateTimeFormatter.format(zoned)
            } catch (_: Exception) {
                isoTimestamp.take(16).replace('T', ' ')
            }
        }
    }

    fun formatCurrentTimestamp(): String {
        return dateTimeFormatter.format(Instant.now().atZone(ZoneId.systemDefault()))
    }

    fun sanitizeUsername(raw: String): String = raw.trim().lowercase(Locale.ROOT)

    fun isValidUsername(username: String): Boolean = usernameRegex.matches(username)

    fun isValidPin(pin: String): Boolean = pinRegex.matches(pin)

    fun normalizeAccountNumber(raw: String): String =
        raw.trim().uppercase(Locale.ROOT).replace(" ", "")

    fun isValidAccountNumber(accountNumber: String): Boolean =
        accountNumberRegex.matches(accountNumber)

    fun parseBearAmount(raw: String): Double? {
        val normalized = raw.trim().replace(',', '.')
        val value = normalized.toDoubleOrNull() ?: return null
        return if (value.isFinite() && value > 0.0) value else null
    }
}
