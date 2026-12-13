// File: app/src/main/java/com/ebanking/bear/ui/state/BearBankViewModel.kt
package com.ebanking.bear.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebanking.bear.data.model.AccountStats
import com.ebanking.bear.data.model.BearAccount
import com.ebanking.bear.data.model.BearInvoice
import com.ebanking.bear.data.model.BearTransaction
import com.ebanking.bear.data.model.EconomySnapshot
import com.ebanking.bear.data.model.TransactionFilter
import com.ebanking.bear.data.model.TransferReceipt
import com.ebanking.bear.data.remote.BearSupabaseApi
import com.ebanking.bear.data.repository.BearBankRepository
import com.ebanking.bear.util.CurrencyFormatter
import java.util.UUID
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Checking : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val accountNumber: String) : SessionState
}

enum class AuthMode {
    LOGIN,
    REGISTER
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fullName: String = "",
    val username: String = "",
    val pin: String = "",
    val isPinVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class DashboardUiState(
    val isLoading: Boolean = false,
    val isRefreshingRate: Boolean = false,
    val account: BearAccount? = null,
    val economy: EconomySnapshot? = null,
    val transactions: List<BearTransaction> = emptyList(),
    val selectedFilter: TransactionFilter = TransactionFilter.ALL,
    val selectedReceipt: TransferReceipt? = null,
    val isBalanceHidden: Boolean = false,
    val errorMessage: String? = null
) {
    val equivalentIdr: Double
        get() {
            val bal = account?.balance ?: 0.0
            val rate = economy?.currentRateIdr ?: 500.0
            return bal * rate
        }

    val filteredTransactions: List<BearTransaction>
        get() {
            val activeAcc = account?.accountNumber.orEmpty()
            return when (selectedFilter) {
                TransactionFilter.ALL -> transactions
                TransactionFilter.INCOMING -> transactions.filter { it.isIncomingFor(activeAcc) }
                TransactionFilter.OUTGOING -> transactions.filter { !it.isIncomingFor(activeAcc) }
            }
        }

    val accountStats: AccountStats
        get() {
            val activeAcc = account?.accountNumber.orEmpty()
            var inSum = 0.0
            var outSum = 0.0
            var inCount = 0
            var outCount = 0
            for (tx in transactions) {
                if (tx.isIncomingFor(activeAcc)) {
                    inSum += tx.amount
                    inCount++
                } else {
                    outSum += tx.amount
                    outCount++
                }
            }
            return AccountStats(
                totalIncomingBear = inSum,
                totalOutgoingBear = outSum,
                incomingCount = inCount,
                outgoingCount = outCount
            )
        }
}

data class AccountUiState(
    val isEditNameSheetVisible: Boolean = false,
    val editNameInput: String = "",
    val isUpdatingName: Boolean = false,
    val editNameError: String? = null,
    val isChangePinSheetVisible: Boolean = false,
    val currentPinInput: String = "",
    val newPinInput: String = "",
    val confirmNewPinInput: String = "",
    val isPinVisible: Boolean = false,
    val isUpdatingPin: Boolean = false,
    val changePinError: String? = null
)

sealed interface RecipientVerificationState {
    data object Idle : RecipientVerificationState
    data object Checking : RecipientVerificationState
    data class Verified(val account: BearAccount) : RecipientVerificationState
    data class Error(val message: String) : RecipientVerificationState
}

data class TransferUiState(
    val receiverAccountInput: String = "",
    val amountInput: String = "",
    val noteInput: String = "",
    val pinInput: String = "",
    val isPinVisible: Boolean = false,
    val recipientState: RecipientVerificationState = RecipientVerificationState.Idle,
    val isConfirmSheetVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val receipt: TransferReceipt? = null,
    val errorMessage: String? = null
) {
    val parsedAmount: Double?
        get() = CurrencyFormatter.parseBearAmount(amountInput)
}

data class BearPayUiState(
    val codeInput: String = "",
    val isLookingUp: Boolean = false,
    val activeInvoice: BearInvoice? = null,
    val lookupError: String? = null,
    val isConfirmSheetVisible: Boolean = false,
    val pinInput: String = "",
    val isPinVisible: Boolean = false,
    val isPayingInvoice: Boolean = false,
    val payError: String? = null,
    val paidInvoiceTransaction: BearTransaction? = null,
    val paidInvoiceReceipt: TransferReceipt? = null
)

sealed interface BearUiEvent {
    data class ShowSnackbar(val message: String) : BearUiEvent
}

class BearBankViewModel(
    private val repository: BearBankRepository
) : ViewModel() {

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Checking)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _dashboardState = MutableStateFlow(DashboardUiState())
    val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()

    private val _accountState = MutableStateFlow(AccountUiState())
    val accountState: StateFlow<AccountUiState> = _accountState.asStateFlow()

    private val _transferState = MutableStateFlow(TransferUiState())
    val transferState: StateFlow<TransferUiState> = _transferState.asStateFlow()

    private val _bearPayState = MutableStateFlow(BearPayUiState())
    val bearPayState: StateFlow<BearPayUiState> = _bearPayState.asStateFlow()

    private val _events = MutableSharedFlow<BearUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<BearUiEvent> = _events.asSharedFlow()

    init {
        observeSession()
        observeBalanceVisibility()
    }

    private fun observeSession() {
        viewModelScope.launch {
            repository.activeAccountNumberFlow.collectLatest { accountNumber ->
                if (accountNumber.isNullOrBlank()) {
                    _sessionState.value = SessionState.LoggedOut
                    _dashboardState.update {
                        it.copy(
                            isLoading = false,
                            account = null,
                            transactions = emptyList(),
                            selectedReceipt = null,
                            errorMessage = null
                        )
                    }
                    _accountState.value = AccountUiState()
                    _bearPayState.value = BearPayUiState()
                } else {
                    _sessionState.value = SessionState.LoggedIn(accountNumber)
                    loadDashboard(accountNumber)
                }
            }
        }
    }

    private fun observeBalanceVisibility() {
        viewModelScope.launch {
            repository.balanceHiddenFlow.collectLatest { hidden ->
                _dashboardState.update { it.copy(isBalanceHidden = hidden) }
            }
        }
    }

    // --- Auth Actions ---

    fun onAuthModeChanged(mode: AuthMode) {
        _authState.update { it.copy(mode = mode, errorMessage = null) }
    }

    fun onFullNameChanged(value: String) {
        _authState.update { it.copy(fullName = value.take(50), errorMessage = null) }
    }

    fun onUsernameChanged(value: String) {
        val cleaned = value.replace(" ", "").take(30)
        _authState.update { it.copy(username = cleaned, errorMessage = null) }
    }

    fun onAuthPinChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(6)
        _authState.update { it.copy(pin = digitsOnly, errorMessage = null) }
    }

    fun onToggleAuthPinVisibility() {
        _authState.update { it.copy(isPinVisible = !it.isPinVisible) }
    }

    fun submitAuth() {
        val current = _authState.value
        if (current.isLoading) return

        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = when (current.mode) {
                AuthMode.LOGIN -> repository.login(current.username, current.pin)
                AuthMode.REGISTER -> repository.register(
                    rawFullName = current.fullName,
                    rawUsername = current.username,
                    pin = current.pin
                )
            }

            result.fold(
                onSuccess = { account ->
                    _dashboardState.update { it.copy(account = account) }
                    _authState.value = AuthUiState(mode = current.mode)
                    val welcomeText = if (current.mode == AuthMode.REGISTER) {
                        "Rekening ${account.accountNumber} aktif! Selamat datang, ${account.fullName}."
                    } else {
                        "Selamat datang kembali, ${account.fullName}!"
                    }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(welcomeText))
                },
                onFailure = { error ->
                    val message = error.message ?: "Gagal memproses autentikasi."
                    _authState.update { it.copy(isLoading = false, errorMessage = message) }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(message))
                }
            )
        }
    }

    // --- Dashboard Actions ---

    fun refreshDashboard() {
        val activeAcc = (_sessionState.value as? SessionState.LoggedIn)?.accountNumber
            ?: _dashboardState.value.account?.accountNumber
            ?: return
        loadDashboard(activeAcc)
    }

    private fun loadDashboard(accountNumber: String) {
        viewModelScope.launch {
            _dashboardState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.fetchDashboardData(accountNumber).fold(
                onSuccess = { payload ->
                    _dashboardState.update {
                        it.copy(
                            isLoading = false,
                            account = payload.account,
                            economy = payload.economySnapshot,
                            transactions = payload.transactions,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    val message = error.message ?: "Gagal memuat data beranda."
                    _dashboardState.update { it.copy(isLoading = false, errorMessage = message) }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(message))
                }
            )
        }
    }

    fun refreshEconomyRateOnly() {
        if (_dashboardState.value.isRefreshingRate) return
        viewModelScope.launch {
            _dashboardState.update { it.copy(isRefreshingRate = true) }
            repository.fetchEconomySnapshot().fold(
                onSuccess = { snapshot ->
                    _dashboardState.update {
                        it.copy(isRefreshingRate = false, economy = snapshot)
                    }
                    _events.tryEmit(
                        BearUiEvent.ShowSnackbar(
                            "Kurs terbaru: 1 Bear = ${CurrencyFormatter.formatIdr(snapshot.currentRateIdr)}"
                        )
                    )
                },
                onFailure = { error ->
                    _dashboardState.update { it.copy(isRefreshingRate = false) }
                    _events.tryEmit(
                        BearUiEvent.ShowSnackbar(error.message ?: "Gagal memperbarui kurs Bear.")
                    )
                }
            )
        }
    }

    fun toggleBalanceVisibility() {
        val nextHidden = !_dashboardState.value.isBalanceHidden
        _dashboardState.update { it.copy(isBalanceHidden = nextHidden) }
        viewModelScope.launch {
            repository.setBalanceHidden(nextHidden)
        }
    }

    fun onSelectTransactionFilter(filter: TransactionFilter) {
        _dashboardState.update { it.copy(selectedFilter = filter) }
    }

    fun onOpenTransactionReceipt(transaction: BearTransaction) {
        val activeAccount = _dashboardState.value.account
        val activeAccNum = activeAccount?.accountNumber.orEmpty()
        val isIncoming = transaction.isIncomingFor(activeAccNum)
        val senderLabel = transaction.senderAccount?.takeIf { it.isNotBlank() } ?: "Bank Sentral Bear"
        val receiverLabel = transaction.receiverAccount?.takeIf { it.isNotBlank() } ?: activeAccNum
        val receiverDisplayName = if (isIncoming) {
            activeAccount?.fullName ?: "Rekening Anda"
        } else {
            receiverLabel
        }
        val cleanRefId = "BRX-${transaction.id.replace("-", "").take(10).uppercase()}"

        val receipt = TransferReceipt(
            referenceId = cleanRefId,
            timestampDisplay = CurrencyFormatter.formatIsoDate(transaction.createdAt),
            senderAccount = senderLabel,
            receiverAccount = receiverLabel,
            receiverName = receiverDisplayName,
            amountBear = transaction.amount,
            rateIdrAtTx = transaction.rateIdrAtTx,
            amountIdr = transaction.amount * transaction.rateIdrAtTx,
            note = transaction.note?.takeIf { it.isNotBlank() } ?: "Transaksi E-Banking Bear",
            newBalance = null,
            isIncoming = isIncoming,
            txType = transaction.txType
        )
        _dashboardState.update { it.copy(selectedReceipt = receipt) }
    }

    fun onDismissTransactionReceipt() {
        _dashboardState.update { it.copy(selectedReceipt = null) }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            resetTransferForm()
            resetBearPayForm()
            _events.tryEmit(BearUiEvent.ShowSnackbar("Anda telah keluar dari E-Banking Bear."))
        }
    }

    // --- Account Profile & PIN Actions ---

    fun openEditNameSheet() {
        val currentName = _dashboardState.value.account?.fullName.orEmpty()
        _accountState.update {
            it.copy(
                isEditNameSheetVisible = true,
                editNameInput = currentName,
                editNameError = null
            )
        }
    }

    fun dismissEditNameSheet() {
        if (_accountState.value.isUpdatingName) return
        _accountState.update { it.copy(isEditNameSheetVisible = false, editNameError = null) }
    }

    fun onEditNameInputChanged(value: String) {
        _accountState.update { it.copy(editNameInput = value.take(50), editNameError = null) }
    }

    fun submitUpdateFullName() {
        val current = _accountState.value
        val activeAcc = _dashboardState.value.account?.accountNumber ?: return
        if (current.isUpdatingName) return

        viewModelScope.launch {
            _accountState.update { it.copy(isUpdatingName = true, editNameError = null) }
            repository.updateFullName(activeAcc, current.editNameInput).fold(
                onSuccess = { updatedAccount ->
                    _dashboardState.update { it.copy(account = updatedAccount) }
                    _accountState.update {
                        it.copy(
                            isUpdatingName = false,
                            isEditNameSheetVisible = false,
                            editNameError = null
                        )
                    }
                    _events.tryEmit(
                        BearUiEvent.ShowSnackbar("Nama profil berhasil diubah menjadi ${updatedAccount.fullName}.")
                    )
                },
                onFailure = { error ->
                    val msg = error.message ?: "Gagal memperbarui nama profil."
                    _accountState.update { it.copy(isUpdatingName = false, editNameError = msg) }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
                }
            )
        }
    }

    fun openChangePinSheet() {
        _accountState.update {
            it.copy(
                isChangePinSheetVisible = true,
                currentPinInput = "",
                newPinInput = "",
                confirmNewPinInput = "",
                isPinVisible = false,
                changePinError = null
            )
        }
    }

    fun dismissChangePinSheet() {
        if (_accountState.value.isUpdatingPin) return
        _accountState.update {
            it.copy(
                isChangePinSheetVisible = false,
                currentPinInput = "",
                newPinInput = "",
                confirmNewPinInput = "",
                changePinError = null
            )
        }
    }

    fun onCurrentPinChanged(value: String) {
        _accountState.update {
            it.copy(currentPinInput = value.filter { ch -> ch.isDigit() }.take(6), changePinError = null)
        }
    }

    fun onNewPinChanged(value: String) {
        _accountState.update {
            it.copy(newPinInput = value.filter { ch -> ch.isDigit() }.take(6), changePinError = null)
        }
    }

    fun onConfirmNewPinChanged(value: String) {
        _accountState.update {
            it.copy(confirmNewPinInput = value.filter { ch -> ch.isDigit() }.take(6), changePinError = null)
        }
    }

    fun onToggleAccountPinVisibility() {
        _accountState.update { it.copy(isPinVisible = !it.isPinVisible) }
    }

    fun submitChangePin() {
        val current = _accountState.value
        val activeAcc = _dashboardState.value.account?.accountNumber ?: return
        if (current.isUpdatingPin) return

        viewModelScope.launch {
            _accountState.update { it.copy(isUpdatingPin = true, changePinError = null) }
            repository.changePin(
                accountNumber = activeAcc,
                currentPin = current.currentPinInput,
                newPin = current.newPinInput,
                confirmNewPin = current.confirmNewPinInput
            ).fold(
                onSuccess = {
                    _accountState.update {
                        it.copy(
                            isUpdatingPin = false,
                            isChangePinSheetVisible = false,
                            currentPinInput = "",
                            newPinInput = "",
                            confirmNewPinInput = "",
                            changePinError = null
                        )
                    }
                    _events.tryEmit(
                        BearUiEvent.ShowSnackbar("PIN 6 digit berhasil diperbarui dengan aman.")
                    )
                },
                onFailure = { error ->
                    val msg = error.message ?: "Gagal mengganti PIN."
                    _accountState.update { it.copy(isUpdatingPin = false, changePinError = msg) }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
                }
            )
        }
    }

    // --- Transfer Actions ---

    fun resetTransferForm() {
        _transferState.value = TransferUiState()
    }

    fun onReceiverAccountChanged(value: String) {
        val cleaned = value.uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
        _transferState.update {
            it.copy(
                receiverAccountInput = cleaned,
                recipientState = RecipientVerificationState.Idle,
                errorMessage = null
            )
        }
    }

    fun onTransferAmountChanged(value: String) {
        val filtered = buildString {
            var dotSeen = false
            for (ch in value.replace(',', '.')) {
                when {
                    ch.isDigit() -> append(ch)
                    ch == '.' && !dotSeen -> {
                        dotSeen = true
                        append(ch)
                    }
                }
            }
        }.take(10)
        _transferState.update { it.copy(amountInput = filtered, errorMessage = null) }
    }

    fun onSelectQuickAmount(amount: Double) {
        val display = if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()
        _transferState.update { it.copy(amountInput = display, errorMessage = null) }
    }

    fun onTransferNoteChanged(value: String) {
        _transferState.update { it.copy(noteInput = value.take(120), errorMessage = null) }
    }

    fun onTransferPinChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(6)
        _transferState.update { it.copy(pinInput = digitsOnly, errorMessage = null) }
    }

    fun onToggleTransferPinVisibility() {
        _transferState.update { it.copy(isPinVisible = !it.isPinVisible) }
    }

    fun verifyRecipientAccount() {
        val input = _transferState.value.receiverAccountInput
        val ownAccount = _dashboardState.value.account?.accountNumber
        val normalized = CurrencyFormatter.normalizeAccountNumber(input)

        if (ownAccount != null && normalized.equals(ownAccount, ignoreCase = true)) {
            _transferState.update {
                it.copy(
                    recipientState = RecipientVerificationState.Error(
                        "Tidak bisa transfer ke rekening sendiri."
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _transferState.update {
                it.copy(recipientState = RecipientVerificationState.Checking, errorMessage = null)
            }
            repository.verifyRecipient(normalized).fold(
                onSuccess = { account ->
                    _transferState.update {
                        it.copy(
                            receiverAccountInput = account.accountNumber,
                            recipientState = RecipientVerificationState.Verified(account)
                        )
                    }
                },
                onFailure = { error ->
                    val message = error.message ?: "Rekening tujuan tidak ditemukan."
                    _transferState.update {
                        it.copy(recipientState = RecipientVerificationState.Error(message))
                    }
                }
            )
        }
    }

    fun openTransferConfirmation() {
        val state = _transferState.value
        val sender = _dashboardState.value.account
        val normalizedReceiver = CurrencyFormatter.normalizeAccountNumber(state.receiverAccountInput)
        val amount = state.parsedAmount

        val validationError = when {
            sender == null -> "Sesi akun tidak ditemukan. Silakan muat ulang."
            !CurrencyFormatter.isValidAccountNumber(normalizedReceiver) ->
                "Masukkan nomor rekening tujuan dengan format BR-XXXX-XXXX."
            normalizedReceiver.equals(sender.accountNumber, ignoreCase = true) ->
                "Tidak dapat mengirim Bear ke rekening sendiri."
            amount == null || amount <= 0.0 -> "Masukkan nominal Bear yang valid."
            amount > sender.balance -> "Saldo Bear tidak mencukupi."
            else -> null
        }

        if (validationError != null) {
            _transferState.update { it.copy(errorMessage = validationError) }
            _events.tryEmit(BearUiEvent.ShowSnackbar(validationError))
            return
        }

        if (state.recipientState is RecipientVerificationState.Verified) {
            _transferState.update {
                it.copy(
                    isConfirmSheetVisible = true,
                    pinInput = "",
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _transferState.update {
                it.copy(recipientState = RecipientVerificationState.Checking, errorMessage = null)
            }
            repository.verifyRecipient(normalizedReceiver).fold(
                onSuccess = { recipient ->
                    _transferState.update {
                        it.copy(
                            receiverAccountInput = recipient.accountNumber,
                            recipientState = RecipientVerificationState.Verified(recipient),
                            isConfirmSheetVisible = true,
                            pinInput = "",
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    val msg = error.message ?: "Rekening tujuan tidak ditemukan."
                    _transferState.update {
                        it.copy(
                            recipientState = RecipientVerificationState.Error(msg),
                            errorMessage = msg
                        )
                    }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
                }
            )
        }
    }

    fun dismissTransferConfirmation() {
        if (_transferState.value.isSubmitting) return
        _transferState.update { it.copy(isConfirmSheetVisible = false, pinInput = "") }
    }

    fun executeTransfer() {
        val state = _transferState.value
        val sender = _dashboardState.value.account ?: return
        val amount = state.parsedAmount ?: return

        if (state.isSubmitting) return
        if (!CurrencyFormatter.isValidPin(state.pinInput)) {
            val msg = "Masukkan 6 digit PIN untuk mengonfirmasi transfer."
            _transferState.update { it.copy(errorMessage = msg) }
            _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
            return
        }

        viewModelScope.launch {
            _transferState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val normalizedReceiver = CurrencyFormatter.normalizeAccountNumber(state.receiverAccountInput)
            val cleanNote = state.noteInput.trim()

            repository.transferBear(
                senderAccount = sender.accountNumber,
                pin = state.pinInput,
                rawReceiverAccount = normalizedReceiver,
                amount = amount,
                note = cleanNote
            ).fold(
                onSuccess = { response ->
                    val refId = "BRX-${UUID.randomUUID().toString().take(8).uppercase()}"
                    val receipt = TransferReceipt(
                        referenceId = refId,
                        timestampDisplay = CurrencyFormatter.formatCurrentTimestamp(),
                        senderAccount = sender.accountNumber,
                        receiverAccount = normalizedReceiver,
                        receiverName = response.receiverName,
                        amountBear = amount,
                        rateIdrAtTx = response.rateIdrAtTx,
                        amountIdr = amount * response.rateIdrAtTx,
                        note = cleanNote.ifBlank { "Transfer Bear" },
                        newBalance = response.newBalance,
                        isIncoming = false
                    )
                    _dashboardState.update { current ->
                        current.copy(
                            account = current.account?.copy(balance = response.newBalance)
                        )
                    }
                    _transferState.update {
                        it.copy(
                            isSubmitting = false,
                            isConfirmSheetVisible = false,
                            pinInput = "",
                            receipt = receipt,
                            errorMessage = null
                        )
                    }
                    loadDashboard(sender.accountNumber)
                },
                onFailure = { error ->
                    val msg = error.message ?: "Transfer Bear gagal diproses."
                    _transferState.update { it.copy(isSubmitting = false, errorMessage = msg) }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
                }
            )
        }
    }

    fun dismissReceiptAndReset() {
        resetTransferForm()
    }

    // --- BearPay (QR / Merchant Invoice) Actions ---

    fun resetBearPayForm() {
        _bearPayState.value = BearPayUiState()
    }

    fun onBearPayCodeChanged(value: String) {
        val cleaned = value.trimStart().uppercase()
            .filter { it.isLetterOrDigit() || it == '-' || it == '_' || it == ':' }
            .take(40)
        _bearPayState.update {
            it.copy(
                codeInput = cleaned,
                lookupError = null
            )
        }
    }

    fun lookupInvoice(codeOrQr: String) {
        val cleanCode = BearSupabaseApi.normalizePaymentCode(codeOrQr)
        if (cleanCode.length < 3) {
            val msg = "Masukkan kode pembayaran yang valid (contoh: BP-A1B2C3)."
            _bearPayState.update {
                it.copy(
                    codeInput = cleanCode,
                    lookupError = msg
                )
            }
            _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
            return
        }

        if (_bearPayState.value.isLookingUp) return

        viewModelScope.launch {
            _bearPayState.update {
                it.copy(
                    codeInput = cleanCode,
                    isLookingUp = true,
                    lookupError = null,
                    payError = null
                )
            }
            repository.lookupInvoice(cleanCode).fold(
                onSuccess = { invoice ->
                    _bearPayState.update {
                        it.copy(
                            codeInput = invoice.paymentCode,
                            isLookingUp = false,
                            activeInvoice = invoice,
                            lookupError = null,
                            payError = null
                        )
                    }
                },
                onFailure = { error ->
                    val msg = error.message ?: "Tagihan tidak ditemukan."
                    _bearPayState.update {
                        it.copy(
                            isLookingUp = false,
                            activeInvoice = null,
                            lookupError = msg
                        )
                    }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
                }
            )
        }
    }

    fun openBearPayConfirmation() {
        val invoice = _bearPayState.value.activeInvoice ?: return
        val sender = _dashboardState.value.account
        val error = when {
            sender == null -> "Sesi akun tidak ditemukan. Silakan muat ulang."
            !invoice.isPending -> "Tagihan ini sudah tidak dapat dibayar."
            sender.balance < invoice.amountBear -> "Saldo Bear tidak mencukupi untuk tagihan ini."
            else -> null
        }
        if (error != null) {
            _bearPayState.update { it.copy(payError = error) }
            _events.tryEmit(BearUiEvent.ShowSnackbar(error))
            return
        }

        _bearPayState.update {
            it.copy(
                isConfirmSheetVisible = true,
                pinInput = "",
                isPinVisible = false,
                payError = null
            )
        }
    }

    fun dismissBearPayConfirmation() {
        if (_bearPayState.value.isPayingInvoice) return
        _bearPayState.update {
            it.copy(
                isConfirmSheetVisible = false,
                pinInput = "",
                payError = null
            )
        }
    }

    fun onBearPayPinChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(6)
        _bearPayState.update { it.copy(pinInput = digitsOnly, payError = null) }
    }

    fun onToggleBearPayPinVisibility() {
        _bearPayState.update { it.copy(isPinVisible = !it.isPinVisible) }
    }

    fun payActiveInvoice(pin: String = _bearPayState.value.pinInput) {
        val current = _bearPayState.value
        val invoice = current.activeInvoice ?: return
        val sender = _dashboardState.value.account ?: return
        if (current.isPayingInvoice) return

        if (!CurrencyFormatter.isValidPin(pin)) {
            val msg = "Masukkan 6 digit PIN untuk mengonfirmasi pembayaran."
            _bearPayState.update { it.copy(payError = msg) }
            _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
            return
        }

        viewModelScope.launch {
            _bearPayState.update { it.copy(isPayingInvoice = true, payError = null) }
            repository.payBearInvoice(
                rawPaymentCode = invoice.paymentCode,
                senderAccount = sender.accountNumber,
                pin = pin
            ).fold(
                onSuccess = { response ->
                    val tx = response.transaction
                    val paidInvoice = response.invoice
                    val cleanRefId = "BPY-${tx.id.replace("-", "").take(10).uppercase()}"
                    val receipt = TransferReceipt(
                        referenceId = cleanRefId,
                        timestampDisplay = CurrencyFormatter.formatIsoDate(
                            paidInvoice.paidAt ?: tx.createdAt
                        ),
                        senderAccount = sender.accountNumber,
                        receiverAccount = paidInvoice.merchantAccount,
                        receiverName = paidInvoice.merchantName,
                        amountBear = tx.amount,
                        rateIdrAtTx = tx.rateIdrAtTx,
                        amountIdr = tx.amount * tx.rateIdrAtTx,
                        note = tx.note?.takeIf { it.isNotBlank() }
                            ?: "${paidInvoice.productName} (${paidInvoice.paymentCode})",
                        newBalance = response.newBalance,
                        isIncoming = false,
                        txType = tx.txType.ifBlank { "MERCHANT_PAY" }
                    )

                    _dashboardState.update { dash ->
                        dash.copy(
                            account = dash.account?.copy(balance = response.newBalance)
                        )
                    }
                    _bearPayState.update {
                        it.copy(
                            isPayingInvoice = false,
                            isConfirmSheetVisible = false,
                            pinInput = "",
                            payError = null,
                            activeInvoice = paidInvoice,
                            paidInvoiceTransaction = tx,
                            paidInvoiceReceipt = receipt
                        )
                    }
                    _events.tryEmit(
                        BearUiEvent.ShowSnackbar(
                            "Pembayaran ${paidInvoice.merchantName} berhasil!"
                        )
                    )
                    refreshDashboard()
                },
                onFailure = { error ->
                    val msg = error.message ?: "Pembayaran BearPay gagal diproses."
                    _bearPayState.update { it.copy(isPayingInvoice = false, payError = msg) }
                    _events.tryEmit(BearUiEvent.ShowSnackbar(msg))
                }
            )
        }
    }

    fun clearActiveInvoice() {
        _bearPayState.update {
            it.copy(
                activeInvoice = null,
                lookupError = null,
                payError = null,
                isConfirmSheetVisible = false,
                pinInput = ""
            )
        }
    }

    fun clearPaidInvoiceTransaction() {
        _bearPayState.update {
            it.copy(
                paidInvoiceTransaction = null,
                paidInvoiceReceipt = null
            )
        }
    }
}
