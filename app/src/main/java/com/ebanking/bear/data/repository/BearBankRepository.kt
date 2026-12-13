// File: app/src/main/java/com/ebanking/bear/data/repository/BearBankRepository.kt
package com.ebanking.bear.data.repository

import com.ebanking.bear.data.local.SessionManager
import com.ebanking.bear.data.model.BearAccount
import com.ebanking.bear.data.model.BearInvoice
import com.ebanking.bear.data.model.DashboardPayload
import com.ebanking.bear.data.model.EconomySnapshot
import com.ebanking.bear.data.model.PayInvoiceResponse
import com.ebanking.bear.data.model.RegisterBearAccountRequest
import com.ebanking.bear.data.model.SupabaseApiException
import com.ebanking.bear.data.model.TransferBearRequest
import com.ebanking.bear.data.model.TransferBearResponse
import com.ebanking.bear.data.remote.BearSupabaseApi
import com.ebanking.bear.data.remote.SupabaseConfig
import com.ebanking.bear.util.CurrencyFormatter
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow

class BearBankRepository(
    private val api: BearSupabaseApi,
    private val sessionManager: SessionManager
) {

    val activeAccountNumberFlow: Flow<String?> = sessionManager.activeAccountNumberFlow
    val balanceHiddenFlow: Flow<Boolean> = sessionManager.balanceHiddenFlow

    suspend fun login(rawUsername: String, pin: String): Result<BearAccount> {
        val username = CurrencyFormatter.sanitizeUsername(rawUsername)
        if (!CurrencyFormatter.isValidUsername(username)) {
            return Result.failure(
                IllegalArgumentException("Username minimal 3 karakter (huruf kecil, angka, titik, atau garis bawah).")
            )
        }
        if (!CurrencyFormatter.isValidPin(pin)) {
            return Result.failure(IllegalArgumentException("PIN wajib terdiri dari 6 digit angka."))
        }

        return runSafeApiCall {
            val account = api.loginAccount(username = username, pin = pin)
                ?: throw SupabaseApiException("Username atau PIN salah.", 401)
            sessionManager.saveSession(account.accountNumber)
            account
        }
    }

    suspend fun register(
        rawFullName: String,
        rawUsername: String,
        pin: String,
        welcomeGrant: Double = SupabaseConfig.DEFAULT_WELCOME_GRANT
    ): Result<BearAccount> {
        val fullName = rawFullName.trim()
        val username = CurrencyFormatter.sanitizeUsername(rawUsername)

        if (fullName.length < 2) {
            return Result.failure(IllegalArgumentException("Nama lengkap minimal 2 karakter."))
        }
        if (!CurrencyFormatter.isValidUsername(username)) {
            return Result.failure(
                IllegalArgumentException("Username hanya boleh 3-30 karakter huruf, angka, titik, atau garis bawah.")
            )
        }
        if (!CurrencyFormatter.isValidPin(pin)) {
            return Result.failure(IllegalArgumentException("PIN wajib terdiri dari 6 digit angka."))
        }

        return runSafeApiCall {
            val account = api.registerBearAccount(
                RegisterBearAccountRequest(
                    fullName = fullName,
                    username = username,
                    pin = pin,
                    welcomeGrant = welcomeGrant
                )
            )
            sessionManager.saveSession(account.accountNumber)
            account
        }
    }

    suspend fun fetchDashboardData(accountNumber: String): Result<DashboardPayload> {
        val normalized = CurrencyFormatter.normalizeAccountNumber(accountNumber)
        if (!CurrencyFormatter.isValidAccountNumber(normalized)) {
            return Result.failure(IllegalArgumentException("Format nomor rekening tidak valid."))
        }

        return runSafeApiCall {
            coroutineScope {
                val accountDeferred = async { api.getAccountByNumber(normalized) }
                val economyDeferred = async { api.getEconomySnapshot() }
                val transactionsDeferred = async { api.getTransactions(normalized, limit = 30) }

                val account = accountDeferred.await()
                    ?: throw SupabaseApiException(
                        "Rekening tidak ditemukan. Silakan masuk kembali.",
                        404
                    )
                val economy = economyDeferred.await()
                val transactions = transactionsDeferred.await()

                DashboardPayload(
                    account = account,
                    economySnapshot = economy,
                    transactions = transactions
                )
            }
        }
    }

    suspend fun fetchEconomySnapshot(): Result<EconomySnapshot> {
        return runSafeApiCall { api.getEconomySnapshot() }
    }

    suspend fun updateFullName(
        accountNumber: String,
        rawNewFullName: String
    ): Result<BearAccount> {
        val normalizedAcc = CurrencyFormatter.normalizeAccountNumber(accountNumber)
        val cleanName = rawNewFullName.trim()
        if (!CurrencyFormatter.isValidAccountNumber(normalizedAcc)) {
            return Result.failure(IllegalArgumentException("Nomor rekening aktif tidak valid."))
        }
        if (cleanName.length < 2 || cleanName.length > 50) {
            return Result.failure(IllegalArgumentException("Nama lengkap harus 2 sampai 50 karakter."))
        }

        return runSafeApiCall {
            api.updateAccountFullName(
                accountNumber = normalizedAcc,
                newFullName = cleanName
            )
        }
    }

    suspend fun changePin(
        accountNumber: String,
        currentPin: String,
        newPin: String,
        confirmNewPin: String
    ): Result<BearAccount> {
        val normalizedAcc = CurrencyFormatter.normalizeAccountNumber(accountNumber)
        if (!CurrencyFormatter.isValidAccountNumber(normalizedAcc)) {
            return Result.failure(IllegalArgumentException("Nomor rekening aktif tidak valid."))
        }
        if (!CurrencyFormatter.isValidPin(currentPin)) {
            return Result.failure(IllegalArgumentException("PIN lama harus 6 digit angka."))
        }
        if (!CurrencyFormatter.isValidPin(newPin)) {
            return Result.failure(IllegalArgumentException("PIN baru harus 6 digit angka."))
        }
        if (newPin != confirmNewPin) {
            return Result.failure(IllegalArgumentException("Konfirmasi PIN baru tidak cocok."))
        }
        if (currentPin == newPin) {
            return Result.failure(IllegalArgumentException("PIN baru harus berbeda dari PIN lama."))
        }

        return runSafeApiCall {
            api.updateAccountPin(
                accountNumber = normalizedAcc,
                currentPin = currentPin,
                newPin = newPin
            )
        }
    }

    suspend fun verifyRecipient(rawAccountNumber: String): Result<BearAccount> {
        val normalized = CurrencyFormatter.normalizeAccountNumber(rawAccountNumber)
        if (!CurrencyFormatter.isValidAccountNumber(normalized)) {
            return Result.failure(
                IllegalArgumentException("Format rekening harus BR-XXXX-XXXX.")
            )
        }
        return runSafeApiCall {
            api.getAccountByNumber(normalized)
                ?: throw SupabaseApiException("Rekening tujuan tidak ditemukan.", 404)
        }
    }

    suspend fun transferBear(
        senderAccount: String,
        pin: String,
        rawReceiverAccount: String,
        amount: Double,
        note: String
    ): Result<TransferBearResponse> {
        val normalizedSender = CurrencyFormatter.normalizeAccountNumber(senderAccount)
        val normalizedReceiver = CurrencyFormatter.normalizeAccountNumber(rawReceiverAccount)

        if (!CurrencyFormatter.isValidAccountNumber(normalizedReceiver)) {
            return Result.failure(
                IllegalArgumentException("Format nomor rekening tujuan harus BR-XXXX-XXXX.")
            )
        }
        if (normalizedSender.equals(normalizedReceiver, ignoreCase = true)) {
            return Result.failure(
                IllegalArgumentException("Tidak dapat mengirim Bear ke rekening sendiri.")
            )
        }
        if (!amount.isFinite() || amount <= 0.0 || amount > SupabaseConfig.MAX_SUPPLY_BEAR) {
            return Result.failure(
                IllegalArgumentException("Nominal Bear harus lebih dari 0 dan tidak melebihi suplai maksimum.")
            )
        }
        if (!CurrencyFormatter.isValidPin(pin)) {
            return Result.failure(IllegalArgumentException("PIN wajib terdiri dari 6 digit angka."))
        }

        return runSafeApiCall {
            api.transferBear(
                TransferBearRequest(
                    senderAccount = normalizedSender,
                    pin = pin,
                    receiverAccount = normalizedReceiver,
                    amount = amount,
                    note = note.trim().take(120)
                )
            )
        }
    }

    suspend fun lookupInvoice(rawCode: String): Result<BearInvoice> {
        val cleanCode = BearSupabaseApi.normalizePaymentCode(rawCode)
        if (cleanCode.length < 3) {
            return Result.failure(
                IllegalArgumentException("Kode pembayaran tidak valid. Contoh format: BP-A1B2C3.")
            )
        }
        return runSafeApiCall {
            api.getInvoiceByCode(cleanCode)
                ?: throw SupabaseApiException(
                    "Tagihan dengan kode $cleanCode tidak ditemukan.",
                    404
                )
        }
    }

    suspend fun payBearInvoice(
        rawPaymentCode: String,
        senderAccount: String,
        pin: String
    ): Result<PayInvoiceResponse> {
        val cleanCode = BearSupabaseApi.normalizePaymentCode(rawPaymentCode)
        val normalizedSender = CurrencyFormatter.normalizeAccountNumber(senderAccount)

        if (cleanCode.length < 3) {
            return Result.failure(
                IllegalArgumentException("Kode pembayaran tidak valid.")
            )
        }
        if (!CurrencyFormatter.isValidAccountNumber(normalizedSender)) {
            return Result.failure(
                IllegalArgumentException("Nomor rekening aktif tidak valid.")
            )
        }
        if (!CurrencyFormatter.isValidPin(pin)) {
            return Result.failure(
                IllegalArgumentException("PIN wajib terdiri dari 6 digit angka.")
            )
        }

        return runSafeApiCall {
            api.payBearInvoice(
                paymentCode = cleanCode,
                senderAccount = normalizedSender,
                pin = pin
            )
        }
    }

    suspend fun setBalanceHidden(hidden: Boolean) {
        sessionManager.setBalanceHidden(hidden)
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    private suspend fun <T> runSafeApiCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (apiError: SupabaseApiException) {
            Result.failure(apiError)
        } catch (_: IOException) {
            Result.failure(
                SupabaseApiException(
                    "Koneksi internet terputus. Pastikan perangkat terhubung ke jaringan.",
                    0
                )
            )
        } catch (unexpected: Exception) {
            Result.failure(
                SupabaseApiException(
                    unexpected.message?.takeIf { it.isNotBlank() }
                        ?: "Terjadi kendala saat menghubungi Bank Bear.",
                    -1
                )
            )
        }
    }
}
