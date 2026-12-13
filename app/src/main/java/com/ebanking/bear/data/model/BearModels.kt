// File: app/src/main/java/com/ebanking/bear/data/model/BearModels.kt
package com.ebanking.bear.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EconomySnapshot(
    @SerialName("max_supply") val maxSupply: Double = 4000.0,
    @SerialName("vault_balance") val vaultBalance: Double = 4000.0,
    @SerialName("circulating_supply") val circulatingSupply: Double = 0.0,
    @SerialName("current_rate_idr") val currentRateIdr: Double = 500.0,
    @SerialName("circulating_idr_value") val circulatingIdrValue: Double = 0.0
) {
    val circulationRatio: Float
        get() = if (maxSupply > 0.0) {
            (circulatingSupply / maxSupply).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
}

@Serializable
data class RegisterBearAccountRequest(
    @SerialName("p_full_name") val fullName: String,
    @SerialName("p_username") val username: String,
    @SerialName("p_pin") val pin: String,
    @SerialName("p_welcome_grant") val welcomeGrant: Double = 100.0
)

@Serializable
data class BearAccount(
    @SerialName("id") val id: String,
    @SerialName("account_number") val accountNumber: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("username") val username: String,
    @SerialName("balance") val balance: Double,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class UpdateFullNameRequest(
    @SerialName("full_name") val fullName: String
)

@Serializable
data class UpdatePinRequest(
    @SerialName("pin") val pin: String
)

@Serializable
data class TransferBearRequest(
    @SerialName("p_sender_account") val senderAccount: String,
    @SerialName("p_pin") val pin: String,
    @SerialName("p_receiver_account") val receiverAccount: String,
    @SerialName("p_amount") val amount: Double,
    @SerialName("p_note") val note: String
)

@Serializable
data class TransferBearResponse(
    @SerialName("status") val status: String,
    @SerialName("new_balance") val newBalance: Double,
    @SerialName("receiver_name") val receiverName: String,
    @SerialName("rate_idr_at_tx") val rateIdrAtTx: Double
)

@Serializable
data class BearTransaction(
    @SerialName("id") val id: String,
    @SerialName("sender_account") val senderAccount: String? = null,
    @SerialName("receiver_account") val receiverAccount: String? = null,
    @SerialName("amount") val amount: Double,
    @SerialName("rate_idr_at_tx") val rateIdrAtTx: Double,
    @SerialName("tx_type") val txType: String = "TRANSFER",
    @SerialName("note") val note: String? = null,
    @SerialName("created_at") val createdAt: String
) {
    fun isIncomingFor(accountNumber: String): Boolean =
        receiverAccount.equals(accountNumber, ignoreCase = true)
}

@Serializable
data class SupabaseErrorResponse(
    @SerialName("message") val message: String? = null,
    @SerialName("details") val details: String? = null,
    @SerialName("hint") val hint: String? = null,
    @SerialName("code") val code: String? = null
)

enum class TransactionFilter {
    ALL,
    INCOMING,
    OUTGOING
}

data class AccountStats(
    val totalIncomingBear: Double = 0.0,
    val totalOutgoingBear: Double = 0.0,
    val incomingCount: Int = 0,
    val outgoingCount: Int = 0
) {
    val totalTxCount: Int get() = incomingCount + outgoingCount
}

data class DashboardPayload(
    val account: BearAccount,
    val economySnapshot: EconomySnapshot,
    val transactions: List<BearTransaction>
)

data class TransferReceipt(
    val referenceId: String,
    val timestampDisplay: String,
    val senderAccount: String,
    val receiverAccount: String,
    val receiverName: String,
    val amountBear: Double,
    val rateIdrAtTx: Double,
    val amountIdr: Double,
    val note: String,
    val newBalance: Double? = null,
    val isIncoming: Boolean = false,
    val txType: String = "TRANSFER"
)

@Serializable
data class BearInvoice(
    @SerialName("id") val id: String,
    @SerialName("payment_code") val paymentCode: String,
    @SerialName("merchant_account") val merchantAccount: String,
    @SerialName("merchant_name") val merchantName: String,
    @SerialName("product_id") val productId: String? = null,
    @SerialName("product_name") val productName: String,
    @SerialName("amount_bear") val amountBear: Double,
    @SerialName("rate_idr_at_create") val rateIdrAtCreate: Double = 500.0,
    @SerialName("status") val status: String = "PENDING",
    @SerialName("payer_account") val payerAccount: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("created_at") val createdAt: String = ""
) {
    val isPending: Boolean
        get() = status.equals("PENDING", ignoreCase = true)

    val isPaid: Boolean
        get() = status.equals("PAID", ignoreCase = true)
}

@Serializable
data class PayInvoiceRequest(
    @SerialName("p_payment_code") val paymentCode: String,
    @SerialName("p_sender_account") val senderAccount: String,
    @SerialName("p_pin") val pin: String
)

@Serializable
data class PayInvoiceResponse(
    @SerialName("status") val status: String,
    @SerialName("new_balance") val newBalance: Double,
    @SerialName("invoice") val invoice: BearInvoice,
    @SerialName("transaction") val transaction: BearTransaction
)

class SupabaseApiException(
    override val message: String,
    val statusCode: Int
) : Exception(message)
