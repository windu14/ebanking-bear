// File: app/src/main/java/com/ebanking/bear/ui/screens/BearPayScreen.kt
@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ebanking.bear.data.model.BearInvoice
import com.ebanking.bear.data.remote.BearSupabaseApi
import com.ebanking.bear.ui.components.BearAmountText
import com.ebanking.bear.ui.components.BearAsset
import com.ebanking.bear.ui.components.BearAsset2
import com.ebanking.bear.ui.components.BearCurrencyIcon
import com.ebanking.bear.ui.components.BearKitIcon
import com.ebanking.bear.ui.components.BearKitIcon2
import com.ebanking.bear.ui.components.BearReceiptDialog
import com.ebanking.bear.ui.components.BearVirtualCardBackdrop
import com.ebanking.bear.ui.state.BearBankViewModel
import com.ebanking.bear.ui.state.BearPayUiState
import com.ebanking.bear.ui.theme.BearNumericStyles
import com.ebanking.bear.ui.theme.BearTheme
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.ebanking.bear.util.CurrencyFormatter
import com.example.R
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.launch

@Composable
fun BearPayScreen(
    viewModel: BearBankViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val payState by viewModel.bearPayState.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manualInputFocusRequester = remember { FocusRequester() }

    val launchQrScanner: () -> Unit = {
        try {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .enableAutoZoom()
                .build()
            val scanner = GmsBarcodeScanning.getClient(context, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val raw = barcode.rawValue?.trim().orEmpty()
                    val clean = BearSupabaseApi.normalizePaymentCode(raw)
                    if (clean.length >= 3) {
                        viewModel.lookupInvoice(raw)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "QR tidak berisi kode BearPay yang valid. Silakan masukkan kode manual."
                            )
                        }
                        runCatching { manualInputFocusRequester.requestFocus() }
                    }
                }
                .addOnCanceledListener {
                    // User closed scanner voluntarily
                }
                .addOnFailureListener {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Scanner QR tidak tersedia di perangkat/emulator ini. Gunakan input kode manual di bawah."
                        )
                    }
                    runCatching { manualInputFocusRequester.requestFocus() }
                }
        } catch (_: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Layanan kamera/scanner tidak tersedia. Silakan tempel atau ketik kode pembayaran manual."
                )
            }
            runCatching { manualInputFocusRequester.requestFocus() }
        }
    }

    val handlePasteFromClipboard: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val pastedText = clipboard.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(context)
            ?.toString()
            ?.trim()
            .orEmpty()

        if (pastedText.isBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar("Clipboard kosong. Salin kode pembayaran terlebih dahulu.")
            }
        } else {
            val clean = BearSupabaseApi.normalizePaymentCode(pastedText)
            if (clean.length >= 3) {
                viewModel.lookupInvoice(pastedText)
            } else {
                viewModel.onBearPayCodeChanged(pastedText)
                scope.launch {
                    snackbarHostState.showSnackbar("Teks ditempel. Periksa format kode (contoh: BP-A1B2C3).")
                }
            }
        }
    }

    BearPayScreenContent(
        state = payState,
        userBalanceBear = dashboardState.account?.balance ?: 0.0,
        currentRateIdr = dashboardState.economy?.currentRateIdr ?: 500.0,
        snackbarHostState = snackbarHostState,
        manualInputFocusRequester = manualInputFocusRequester,
        onNavigateBack = onNavigateBack,
        onScanQrClick = launchQrScanner,
        onCodeInputChanged = viewModel::onBearPayCodeChanged,
        onPasteCodeClick = handlePasteFromClipboard,
        onLookupInvoice = { viewModel.lookupInvoice(payState.codeInput) },
        onClearInvoice = viewModel::clearActiveInvoice,
        onOpenPayConfirmation = viewModel::openBearPayConfirmation,
        onDismissPayConfirmation = viewModel::dismissBearPayConfirmation,
        onPinChanged = viewModel::onBearPayPinChanged,
        onTogglePinVisibility = viewModel::onToggleBearPayPinVisibility,
        onConfirmPay = { viewModel.payActiveInvoice(payState.pinInput) },
        onSnackbarMessage = { msg ->
            scope.launch { snackbarHostState.showSnackbar(msg) }
        },
        onReceiptDismiss = {
            viewModel.clearPaidInvoiceTransaction()
            viewModel.clearActiveInvoice()
            onNavigateBack()
        },
        modifier = modifier
    )
}

@Composable
fun BearPayScreenContent(
    state: BearPayUiState,
    userBalanceBear: Double,
    currentRateIdr: Double,
    snackbarHostState: SnackbarHostState,
    manualInputFocusRequester: FocusRequester,
    onNavigateBack: () -> Unit,
    onScanQrClick: () -> Unit,
    onCodeInputChanged: (String) -> Unit,
    onPasteCodeClick: () -> Unit,
    onLookupInvoice: () -> Unit,
    onClearInvoice: () -> Unit,
    onOpenPayConfirmation: () -> Unit,
    onDismissPayConfirmation: () -> Unit,
    onPinChanged: (String) -> Unit,
    onTogglePinVisibility: () -> Unit,
    onConfirmPay: () -> Unit,
    onSnackbarMessage: (String) -> Unit,
    onReceiptDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.bearpay_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bearpay_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.bearpay_back_cd)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Balance strip
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BearKitIcon(
                                asset = BearAsset.VAULT_SAFE,
                                contentDescription = null,
                                size = 34.dp,
                                shape = CircleShape
                            )
                            Column {
                                Text(
                                    text = "Saldo Bear Aktif",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                BearAmountText(
                                    amount = userBalanceBear,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimaryContainer,
                                    iconSize = 18.dp,
                                    iconSpacing = 4.dp
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "1",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary
                                )
                                BearCurrencyIcon(size = 14.dp, contentDescription = null)
                                Text(
                                    text = "= ${CurrencyFormatter.formatIdr(currentRateIdr)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // A. Hero Card Scan QR BearPay
                BearPayQrHeroCard(onScanQrClick = onScanQrClick)

                // B. Input Kode Pembayaran Manual
                BearPayManualCodeCard(
                    codeInput = state.codeInput,
                    isLookingUp = state.isLookingUp,
                    lookupError = state.lookupError,
                    focusRequester = manualInputFocusRequester,
                    onCodeChanged = onCodeInputChanged,
                    onPasteClick = onPasteCodeClick,
                    onCheckClick = onLookupInvoice
                )

                // C. Kartu Detail Tagihan (animated with Expressive spring physics)
                AnimatedVisibility(
                    visible = state.activeInvoice != null,
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        expandVertically(motionScheme.defaultSpatialSpec()),
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        shrinkVertically(motionScheme.fastSpatialSpec())
                ) {
                    state.activeInvoice?.let { invoice ->
                        BearInvoiceDetailCard(
                            invoice = invoice,
                            userBalanceBear = userBalanceBear,
                            currentRateIdr = currentRateIdr,
                            onPayClick = onOpenPayConfirmation,
                            onClearClick = onClearInvoice
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // PIN Confirmation ModalBottomSheet
    val activeInvoice = state.activeInvoice
    if (state.isConfirmSheetVisible && activeInvoice != null) {
        BearPayPinConfirmationSheet(
            invoice = activeInvoice,
            currentRateIdr = currentRateIdr,
            pinInput = state.pinInput,
            isPinVisible = state.isPinVisible,
            isSubmitting = state.isPayingInvoice,
            errorMessage = state.payError,
            onPinChanged = onPinChanged,
            onTogglePinVisibility = onTogglePinVisibility,
            onConfirm = onConfirmPay,
            onDismiss = onDismissPayConfirmation
        )
    }

    // D. Bukti Bayar Interaktif Pasca-Sukses
    val paidReceipt = state.paidInvoiceReceipt
    if (state.paidInvoiceTransaction != null && paidReceipt != null) {
        BearReceiptDialog(
            receipt = paidReceipt,
            primaryButtonLabel = stringResource(id = R.string.bearpay_receipt_done),
            onCopyIdFeedback = onSnackbarMessage,
            onShareError = onSnackbarMessage,
            onDismiss = onReceiptDismiss
        )
    }
}

@Composable
private fun BearPayQrHeroCard(
    onScanQrClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = BearTheme.extendedColors

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bearpay_hero_card"),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.2.dp, extended.debitCardGold.copy(alpha = 0.52f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            BearVirtualCardBackdrop(
                modifier = Modifier.matchParentSize(),
                imageAlpha = 0.82f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = extended.debitCardGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, extended.debitCardGold.copy(alpha = 0.65f)),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        BearKitIcon2(
                            asset = BearAsset2.QR_CODE,
                            contentDescription = "Ikon QR BearPay",
                            size = 56.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.bearpay_hero_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = extended.debitCardTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(id = R.string.bearpay_hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.debitCardTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onScanQrClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extended.debitCardGold,
                        contentColor = extended.debitCardEnd
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("bearpay_scan_qr_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = stringResource(id = R.string.bearpay_scan_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BearPayManualCodeCard(
    codeInput: String,
    isLookingUp: Boolean,
    lookupError: String?,
    focusRequester: FocusRequester,
    onCodeChanged: (String) -> Unit,
    onPasteClick: () -> Unit,
    onCheckClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.52f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(id = R.string.bearpay_manual_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface
                )
                Text(
                    text = "Salin kode dari halaman checkout toko web, lalu tempel di sini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = codeInput,
                onValueChange = onCodeChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .testTag("bearpay_code_input"),
                label = { Text(stringResource(id = R.string.bearpay_code_label)) },
                placeholder = { Text(stringResource(id = R.string.bearpay_code_placeholder)) },
                textStyle = BearNumericStyles.accountNumberMono,
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = { onCheckClick() })
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPasteClick,
                    enabled = !isLookingUp,
                    shape = CircleShape,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("bearpay_paste_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(id = R.string.bearpay_paste_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                FilledTonalButton(
                    onClick = onCheckClick,
                    enabled = !isLookingUp && codeInput.isNotBlank(),
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("bearpay_check_button")
                ) {
                    if (isLookingUp) {
                        LoadingIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(id = R.string.bearpay_check_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = !lookupError.isNullOrBlank(),
                enter = fadeIn(motionScheme.fastEffectsSpec()) +
                    expandVertically(motionScheme.fastSpatialSpec()),
                exit = fadeOut(motionScheme.fastEffectsSpec()) +
                    shrinkVertically(motionScheme.fastSpatialSpec())
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = lookupError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BearInvoiceDetailCard(
    invoice: BearInvoice,
    userBalanceBear: Double,
    currentRateIdr: Double,
    onPayClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = BearTheme.extendedColors
    val liveIdrAmount = invoice.amountBear * currentRateIdr
    val hasEnoughBalance = userBalanceBear >= invoice.amountBear
    val remainingAfterPay = (userBalanceBear - invoice.amountBear).coerceAtLeast(0.0)
    val shortfallBear = (invoice.amountBear - userBalanceBear).coerceAtLeast(0.0)

    val statusBgColor = when {
        invoice.isPaid -> extended.verifiedContainer
        invoice.isPending -> colorScheme.secondaryContainer
        else -> colorScheme.errorContainer
    }
    val statusTextColor = when {
        invoice.isPaid -> extended.verifiedBadge
        invoice.isPending -> colorScheme.onSecondaryContainer
        else -> colorScheme.onErrorContainer
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bearpay_invoice_detail_card"),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (invoice.isPaid) {
                extended.verifiedBadge.copy(alpha = 0.5f)
            } else {
                colorScheme.secondary.copy(alpha = 0.55f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Merchant Header & Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = invoice.merchantName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            BearKitIcon(
                                asset = BearAsset.VERIFIED_BADGE,
                                contentDescription = "Merchant Terverifikasi",
                                size = 18.dp,
                                shape = CircleShape
                            )
                        }
                        Text(
                            text = invoice.merchantAccount,
                            style = BearNumericStyles.accountNumberMono,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = statusBgColor,
                    border = BorderStroke(1.dp, statusTextColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = invoice.status.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusTextColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Amount Highlight Box
            Surface(
                shape = MaterialTheme.shapes.large,
                color = colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "TOTAL TAGIHAN BEARPAY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    BearAmountText(
                        amount = invoice.amountBear,
                        style = BearNumericStyles.balancePrimary,
                        color = colorScheme.primary,
                        iconSize = 32.dp,
                        iconSpacing = 6.dp
                    )
                    Text(
                        text = "≈ ${CurrencyFormatter.formatIdr(liveIdrAmount)} (kurs live)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.secondary
                    )
                }
            }

            // Product & Payment Metadata
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InvoiceDetailRow(label = "Produk / Pesanan", value = invoice.productName)
                InvoiceDetailRow(label = "Kode Pembayaran", value = invoice.paymentCode, mono = true)
                InvoiceDetailRow(label = "Saldo Bear Anda") {
                    BearAmountText(
                        amount = userBalanceBear,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                        iconSize = 16.dp,
                        iconSpacing = 3.dp
                    )
                }
                if (invoice.isPending && hasEnoughBalance) {
                    InvoiceDetailRow(label = "Sisa Saldo Setelah Bayar") {
                        BearAmountText(
                            amount = remainingAfterPay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                            iconSize = 18.dp,
                            iconSpacing = 4.dp
                        )
                    }
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))

            // Action Area Based on Status & Balance
            when {
                invoice.isPaid -> {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = extended.verifiedContainer,
                        border = BorderStroke(1.dp, extended.verifiedBadge.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bearpay_paid_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BearKitIcon2(
                                asset = BearAsset2.STAMP_SUCCESS,
                                contentDescription = "Lunas",
                                size = 38.dp,
                                shape = CircleShape
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.bearpay_already_paid_banner),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = extended.verifiedBadge
                                )
                                invoice.paidAt?.takeIf { it.isNotBlank() }?.let { paidTimestamp ->
                                    Text(
                                        text = "Dibayar pada ${CurrencyFormatter.formatIsoDate(paidTimestamp)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onClearClick,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(text = "Cek Tagihan Lain", style = MaterialTheme.typography.labelLarge)
                    }
                }

                invoice.isPending && !hasEnoughBalance -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bearpay_insufficient_balance_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Saldo Bear tidak mencukupi. Anda masih membutuhkan ${CurrencyFormatter.formatBear(shortfallBear)} lagi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onErrorContainer
                            )
                        }
                    }

                    Button(
                        onClick = {},
                        enabled = false,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("bearpay_pay_now_button")
                    ) {
                        Text(
                            text = stringResource(id = R.string.bearpay_pay_now_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                invoice.isPending -> {
                    Button(
                        onClick = onPayClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.debitCardGold,
                            contentColor = extended.debitCardEnd
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("bearpay_pay_now_button")
                    ) {
                        BearKitIcon(
                            asset = BearAsset.PIN_LOCK,
                            contentDescription = null,
                            size = 26.dp,
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = stringResource(id = R.string.bearpay_pay_now_button),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                else -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Status tagihan (${invoice.status}) tidak dapat diproses untuk pembayaran.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceDetailRow(
    label: String,
    value: String? = null,
    mono: Boolean = false,
    highlight: Boolean = false,
    valueContent: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant
        )
        if (valueContent != null) {
            Box(modifier = Modifier.padding(start = 12.dp)) {
                valueContent()
            }
        } else {
            Text(
                text = value.orEmpty(),
                style = when {
                    mono -> BearNumericStyles.accountNumberMono
                    highlight -> MaterialTheme.typography.titleMedium
                    else -> MaterialTheme.typography.titleSmall
                },
                fontWeight = FontWeight.SemiBold,
                color = if (highlight) colorScheme.primary else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

@Composable
private fun BearPayPinConfirmationSheet(
    invoice: BearInvoice,
    currentRateIdr: Double,
    pinInput: String,
    isPinVisible: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onPinChanged: (String) -> Unit,
    onTogglePinVisibility: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val extended = BearTheme.extendedColors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BearKitIcon(
                    asset = BearAsset.PIN_LOCK,
                    contentDescription = null,
                    size = 42.dp,
                    shape = RoundedCornerShape(14.dp)
                )
                Column {
                    Text(
                        text = stringResource(id = R.string.bearpay_confirm_pin_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Otorisasi pembayaran ${invoice.merchantName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InvoiceDetailRow(label = "Toko / Merchant", value = invoice.merchantName)
                    InvoiceDetailRow(label = "Produk", value = invoice.productName)
                    InvoiceDetailRow(label = "Kode Tagihan", value = invoice.paymentCode, mono = true)
                    InvoiceDetailRow(label = "Total Bayar") {
                        BearAmountText(
                            amount = invoice.amountBear,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                            iconSize = 18.dp,
                            iconSpacing = 4.dp
                        )
                    }
                    InvoiceDetailRow(
                        label = "Estimasi Rupiah",
                        value = CurrencyFormatter.formatIdr(invoice.amountBear * currentRateIdr)
                    )
                }
            }

            OutlinedTextField(
                value = pinInput,
                onValueChange = onPinChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bearpay_confirm_pin_input"),
                label = { Text("Masukkan PIN 6 Digit") },
                placeholder = { Text("••••••") },
                leadingIcon = {
                    BearKitIcon(
                        asset = BearAsset.PIN_LOCK,
                        contentDescription = null,
                        size = 26.dp,
                        shape = RoundedCornerShape(8.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = onTogglePinVisibility) {
                        Icon(
                            imageVector = if (isPinVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = "Tampilkan atau sembunyikan PIN"
                        )
                    }
                },
                visualTransformation = if (isPinVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onConfirm() })
            )

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.error
                )
            }

            Button(
                onClick = onConfirm,
                enabled = !isSubmitting && pinInput.length == 6,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.debitCardGold,
                    contentColor = extended.debitCardEnd
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("bearpay_confirm_submit_button")
            ) {
                if (isSubmitting) {
                    LoadingIndicator(
                        modifier = Modifier.size(28.dp),
                        color = extended.debitCardEnd
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.bearpay_confirm_pay_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private val previewPendingInvoice = BearInvoice(
    id = "inv-1",
    paymentCode = "BP-A1B2C3",
    merchantAccount = "BR-9900-1122",
    merchantName = "Dita Shop",
    productId = "prod-01",
    productName = "Boneka Beruang Madu Edisi Spesial",
    amountBear = 45.0,
    rateIdrAtCreate = 625.0,
    status = "PENDING",
    createdAt = "2026-12-13T15:00:00Z"
)

@Preview(name = "BearPay Light", showBackground = true)
@Composable
private fun BearPayLightPreview() {
    EBankingBearTheme(darkTheme = false) {
        BearPayScreenContent(
            state = BearPayUiState(
                codeInput = "BP-A1B2C3",
                activeInvoice = previewPendingInvoice
            ),
            userBalanceBear = 150.0,
            currentRateIdr = 625.0,
            snackbarHostState = remember { SnackbarHostState() },
            manualInputFocusRequester = remember { FocusRequester() },
            onNavigateBack = {},
            onScanQrClick = {},
            onCodeInputChanged = {},
            onPasteCodeClick = {},
            onLookupInvoice = {},
            onClearInvoice = {},
            onOpenPayConfirmation = {},
            onDismissPayConfirmation = {},
            onPinChanged = {},
            onTogglePinVisibility = {},
            onConfirmPay = {},
            onSnackbarMessage = {},
            onReceiptDismiss = {}
        )
    }
}

@Preview(name = "BearPay Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BearPayDarkPreview() {
    EBankingBearTheme(darkTheme = true) {
        BearPayScreenContent(
            state = BearPayUiState(
                codeInput = "BP-A1B2C3",
                activeInvoice = previewPendingInvoice
            ),
            userBalanceBear = 150.0,
            currentRateIdr = 625.0,
            snackbarHostState = remember { SnackbarHostState() },
            manualInputFocusRequester = remember { FocusRequester() },
            onNavigateBack = {},
            onScanQrClick = {},
            onCodeInputChanged = {},
            onPasteCodeClick = {},
            onLookupInvoice = {},
            onClearInvoice = {},
            onOpenPayConfirmation = {},
            onDismissPayConfirmation = {},
            onPinChanged = {},
            onTogglePinVisibility = {},
            onConfirmPay = {},
            onSnackbarMessage = {},
            onReceiptDismiss = {}
        )
    }
}
