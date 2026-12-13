// File: app/src/main/java/com/ebanking/bear/data/remote/BearSupabaseApi.kt
package com.ebanking.bear.data.remote

import com.ebanking.bear.data.model.BearAccount
import com.ebanking.bear.data.model.BearInvoice
import com.ebanking.bear.data.model.BearTransaction
import com.ebanking.bear.data.model.EconomySnapshot
import com.ebanking.bear.data.model.PayInvoiceRequest
import com.ebanking.bear.data.model.PayInvoiceResponse
import com.ebanking.bear.data.model.RegisterBearAccountRequest
import com.ebanking.bear.data.model.SupabaseApiException
import com.ebanking.bear.data.model.SupabaseErrorResponse
import com.ebanking.bear.data.model.TransferBearRequest
import com.ebanking.bear.data.model.TransferBearResponse
import com.ebanking.bear.data.model.UpdateFullNameRequest
import com.ebanking.bear.data.model.UpdatePinRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

class BearSupabaseApi(
    private val httpClient: HttpClient,
    private val json: Json
) {

    suspend fun getEconomySnapshot(): EconomySnapshot {
        val response = httpClient.post("rpc/get_economy_snapshot") {
            contentType(ContentType.Application.Json)
            setBody("{}")
        }
        return parseSingleOrArrayResponse(response, EconomySnapshot.serializer())
    }

    suspend fun registerBearAccount(request: RegisterBearAccountRequest): BearAccount {
        val response = httpClient.post("rpc/register_bear_account") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return parseSingleOrArrayResponse(response, BearAccount.serializer())
    }

    suspend fun loginAccount(username: String, pin: String): BearAccount? {
        val response = httpClient.get("accounts") {
            url {
                parameters.append("username", "eq.$username")
                parameters.append("pin", "eq.$pin")
                parameters.append(
                    "select",
                    "id,account_number,full_name,username,balance,created_at"
                )
            }
        }
        val accounts = parseListResponse(response, BearAccount.serializer())
        return accounts.firstOrNull()
    }

    suspend fun getAccountByNumber(accountNumber: String): BearAccount? {
        val response = httpClient.get("accounts") {
            url {
                parameters.append("account_number", "eq.$accountNumber")
                parameters.append(
                    "select",
                    "id,account_number,full_name,username,balance,created_at"
                )
            }
        }
        val accounts = parseListResponse(response, BearAccount.serializer())
        return accounts.firstOrNull()
    }

    suspend fun updateAccountFullName(
        accountNumber: String,
        newFullName: String
    ): BearAccount {
        val response = httpClient.patch("accounts") {
            header("Prefer", "return=representation")
            contentType(ContentType.Application.Json)
            url {
                parameters.append("account_number", "eq.$accountNumber")
                parameters.append(
                    "select",
                    "id,account_number,full_name,username,balance,created_at"
                )
            }
            setBody(UpdateFullNameRequest(fullName = newFullName))
        }
        val updated = parseListResponse(response, BearAccount.serializer())
        return updated.firstOrNull()
            ?: throw SupabaseApiException(
                "Akun tidak ditemukan saat memperbarui nama.",
                404
            )
    }

    suspend fun updateAccountPin(
        accountNumber: String,
        currentPin: String,
        newPin: String
    ): BearAccount {
        val response = httpClient.patch("accounts") {
            header("Prefer", "return=representation")
            contentType(ContentType.Application.Json)
            url {
                parameters.append("account_number", "eq.$accountNumber")
                parameters.append("pin", "eq.$currentPin")
                parameters.append(
                    "select",
                    "id,account_number,full_name,username,balance,created_at"
                )
            }
            setBody(UpdatePinRequest(pin = newPin))
        }
        val updated = parseListResponse(response, BearAccount.serializer())
        return updated.firstOrNull()
            ?: throw SupabaseApiException("PIN lama salah. Perubahan dibatalkan.", 401)
    }

    suspend fun transferBear(request: TransferBearRequest): TransferBearResponse {
        val response = httpClient.post("rpc/transfer_bear") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return parseSingleOrArrayResponse(response, TransferBearResponse.serializer())
    }

    suspend fun getTransactions(accountNumber: String, limit: Int = 30): List<BearTransaction> {
        val response = httpClient.get("transactions") {
            url {
                parameters.append(
                    "or",
                    "(sender_account.eq.$accountNumber,receiver_account.eq.$accountNumber)"
                )
                parameters.append("order", "created_at.desc")
                parameters.append("limit", limit.toString())
            }
        }
        return parseListResponse(response, BearTransaction.serializer())
    }

    suspend fun getInvoiceByCode(rawCode: String): BearInvoice? {
        val cleanCode = normalizePaymentCode(rawCode)
        if (cleanCode.isBlank()) return null

        val response = httpClient.get("merchant_invoices") {
            url {
                parameters.append("payment_code", "eq.$cleanCode")
                parameters.append("select", "*")
            }
        }
        val invoices = parseListResponse(response, BearInvoice.serializer())
        return invoices.firstOrNull()
    }

    suspend fun payBearInvoice(
        paymentCode: String,
        senderAccount: String,
        pin: String
    ): PayInvoiceResponse {
        val cleanCode = normalizePaymentCode(paymentCode)
        val response = httpClient.post("rpc/pay_bear_invoice") {
            contentType(ContentType.Application.Json)
            setBody(
                PayInvoiceRequest(
                    paymentCode = cleanCode,
                    senderAccount = senderAccount,
                    pin = pin
                )
            )
        }
        return parseSingleOrArrayResponse(response, PayInvoiceResponse.serializer())
    }

    companion object {
        fun normalizePaymentCode(rawCode: String): String {
            val trimmed = rawCode.trim().uppercase()
            val withoutPrefix = if (trimmed.startsWith("BEARPAY:")) {
                trimmed.removePrefix("BEARPAY:").trim()
            } else {
                trimmed
            }
            return withoutPrefix.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(32)
        }
    }

    private suspend fun <T> parseSingleOrArrayResponse(
        response: HttpResponse,
        serializer: KSerializer<T>
    ): T {
        val rawBody = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw extractSupabaseError(rawBody, response.status.value)
        }
        val element = json.parseToJsonElement(rawBody)
        return when (element) {
            is JsonObject -> json.decodeFromJsonElement(serializer, element)
            is JsonArray -> {
                val first = element.firstOrNull()
                    ?: throw SupabaseApiException(
                        message = "Respon server kosong. Silakan coba lagi.",
                        statusCode = response.status.value
                    )
                json.decodeFromJsonElement(serializer, first)
            }
            else -> throw SupabaseApiException(
                message = "Format respon server tidak dikenali.",
                statusCode = response.status.value
            )
        }
    }

    private suspend fun <T> parseListResponse(
        response: HttpResponse,
        serializer: KSerializer<T>
    ): List<T> {
        val rawBody = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw extractSupabaseError(rawBody, response.status.value)
        }
        return json.decodeFromString(ListSerializer(serializer), rawBody)
    }

    private fun extractSupabaseError(rawBody: String, statusCode: Int): SupabaseApiException {
        val parsedMessage = runCatching {
            json.decodeFromString(SupabaseErrorResponse.serializer(), rawBody).message
        }.getOrNull()?.takeIf { it.isNotBlank() }

        val finalMessage = parsedMessage ?: when (statusCode) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang dimasukkan."
            401, 403 -> "Akses ditolak oleh server Bank Bear."
            404 -> "Data tidak ditemukan di Bank Bear."
            in 500..599 -> "Server Bank Sentral Bear sedang sibuk. Coba sesaat lagi."
            else -> "Terjadi kesalahan jaringan (HTTP $statusCode)."
        }
        return SupabaseApiException(message = finalMessage, statusCode = statusCode)
    }
}
