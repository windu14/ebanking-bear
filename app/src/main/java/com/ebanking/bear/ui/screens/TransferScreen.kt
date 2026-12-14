// File: app/src/main/java/com/ebanking/bear/ui/screens/TransferScreen.kt
@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.screens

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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PersonSearch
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ebanking.bear.data.model.BearAccount
import com.ebanking.bear.ui.components.BearAmountText
import com.ebanking.bear.ui.components.BearAsset
import com.ebanking.bear.ui.components.BearAsset2
import com.ebanking.bear.ui.components.BearCurrencyIcon
import com.ebanking.bear.ui.components.BearKitIcon
import com.ebanking.bear.ui.components.BearKitIcon2
import com.ebanking.bear.ui.components.BearReceiptDialog
import com.ebanking.bear.ui.state.BearBankViewModel
import com.ebanking.bear.ui.state.RecipientVerificationState
import com.ebanking.bear.ui.state.TransferUiState
import com.ebanking.bear.ui.theme.BearNumericStyles
import com.ebanking.bear.ui.theme.BearTheme
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.ebanking.bear.util.CurrencyFormatter
import com.example.R
import kotlinx.coroutines.launch

@Composable
fun TransferScreen(
    viewModel: BearBankViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transferState by viewModel.transferState.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    TransferScreenContent(
        state = transferState,
        senderBalance = dashboardState.account?.balance ?: 0.0,
        currentRateIdr = dashboardState.economy?.currentRateIdr ?: 500.0,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onReceiverAccountChanged = viewModel::onReceiverAccountChanged,
        onVerifyRecipient = viewModel::verifyRecipientAccount,
        onAmountChanged = viewModel::onTransferAmountChanged,
        onQuickAmountSelected = viewModel::onSelectQuickAmount,
        onNoteChanged = viewModel::onTransferNoteChanged,
        onContinueTransfer = viewModel::openTransferConfirmation,
        onDismissConfirmation = viewModel::dismissTransferConfirmation,
        onPinChanged = viewModel::onTransferPinChanged,
        onTogglePinVisibility = viewModel::onToggleTransferPinVisibility,
        onConfirmTransfer = viewModel::executeTransfer,
        onSnackbarMessage = { msg ->
            scope.launch { snackbarHostState.showSnackbar(msg) }
        },
        onReceiptDone = {
            viewModel.dismissReceiptAndReset()
            onNavigateBack()
        },
        modifier = modifier
    )
}

@Composable
fun TransferScreenContent(
    state: TransferUiState,
    senderBalance: Double,
    currentRateIdr: Double,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onReceiverAccountChanged: (String) -> Unit,
    onVerifyRecipient: () -> Unit,
    onAmountChanged: (String) -> Unit,
    onQuickAmountSelected: (Double) -> Unit,
    onNoteChanged: (String) -> Unit,
    onContinueTransfer: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onPinChanged: (String) -> Unit,
    onTogglePinVisibility: () -> Unit,
    onConfirmTransfer: () -> Unit,
    onSnackbarMessage: (String) -> Unit,
    onReceiptDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val scrollState = rememberScrollState()
    val parsedAmount = state.parsedAmount ?: 0.0
    val liveIdrPreview = parsedAmount * currentRateIdr
    val quickAmounts = remember { listOf(10.0, 50.0, 100.0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.transfer_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("transfer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.transfer_back_cd)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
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
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BearKitIcon(
                                asset = BearAsset.VAULT_SAFE,
                                contentDescription = null,
                                size = 38.dp,
                                shape = CircleShape
                            )
                            Column {
                                Text(
                                    text = "Saldo Tersedia",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                BearAmountText(
                                    amount = senderBalance,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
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
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                BearCurrencyIcon(size = 14.dp, contentDescription = null)
                                Text(
                                    text = "= ${CurrencyFormatter.formatIdr(currentRateIdr)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Rekening Tujuan",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = state.receiverAccountInput,
                                    onValueChange = onReceiverAccountChanged,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("transfer_receiver_input"),
                                    label = { Text(stringResource(id = R.string.transfer_receiver_label)) },
                                    placeholder = { Text("BR-XXXX-XXXX") },
                                    singleLine = true,
                                    textStyle = BearNumericStyles.accountNumberMono,
                                    shape = MaterialTheme.shapes.medium,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Search
                                    ),
                                    keyboardActions = KeyboardActions(onSearch = { onVerifyRecipient() })
                                )

                                FilledTonalButton(
                                    onClick = onVerifyRecipient,
                                    enabled = state.recipientState !is RecipientVerificationState.Checking &&
                                        state.receiverAccountInput.isNotBlank(),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("transfer_check_recipient_button")
                                ) {
                                    if (state.recipientState is RecipientVerificationState.Checking) {
                                        LoadingIndicator(modifier = Modifier.size(22.dp))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.PersonSearch,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(text = "Cek")
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = state.recipientState is RecipientVerificationState.Verified ||
                                    state.recipientState is RecipientVerificationState.Error,
                                enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                                    expandVertically(motionScheme.defaultSpatialSpec()),
                                exit = fadeOut(motionScheme.fastEffectsSpec()) +
                                    shrinkVertically(motionScheme.fastSpatialSpec())
                            ) {
                                when (val recipientState = state.recipientState) {
                                    is RecipientVerificationState.Verified -> {
                                        val extended = BearTheme.extendedColors
                                        Surface(
                                            shape = MaterialTheme.shapes.medium,
                                            color = extended.verifiedContainer,
                                            border = BorderStroke(
                                                1.dp,
                                                extended.verifiedBadge.copy(alpha = 0.45f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("transfer_verified_recipient_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                BearKitIcon(
                                                    asset = BearAsset.VERIFIED_BADGE,
                                                    contentDescription = "Rekening terverifikasi",
                                                    size = 36.dp,
                                                    shape = CircleShape
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = recipientState.account.fullName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "@${recipientState.account.username} • ${recipientState.account.accountNumber}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    is RecipientVerificationState.Error -> {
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
                                                    text = recipientState.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colorScheme.onErrorContainer
                                                )
                                            }
                                        }
                                    }

                                    else -> Unit
                                }
                            }
                        }

                        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Nominal Transfer",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface
                            )

                            OutlinedTextField(
                                value = state.amountInput,
                                onValueChange = onAmountChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("transfer_amount_input"),
                                label = { Text(stringResource(id = R.string.transfer_amount_label)) },
                                placeholder = { Text("0") },
                                prefix = {
                                    BearCurrencyIcon(
                                        size = 24.dp,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                },
                                textStyle = MaterialTheme.typography.headlineMedium,
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next
                                )
                            )

                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Konversi Live Rupiah",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "≈ ${CurrencyFormatter.formatIdr(liveIdrPreview)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                quickAmounts.forEach { preset ->
                                    val isSelected = parsedAmount == preset
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onQuickAmountSelected(preset) },
                                        label = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                BearCurrencyIcon(size = 15.dp, contentDescription = null)
                                                Text(
                                                    text = "${preset.toLong()}",
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            }
                                        },
                                        shape = CircleShape,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colorScheme.secondary,
                                            selectedLabelColor = colorScheme.onSecondary
                                        ),
                                        modifier = Modifier
                                            .height(44.dp)
                                            .testTag("transfer_quick_chip_${preset.toLong()}")
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = state.noteInput,
                            onValueChange = onNoteChanged,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transfer_note_input"),
                            label = { Text(stringResource(id = R.string.transfer_note_label)) },
                            placeholder = { Text("Contoh: Traktir makan malam") },
                            leadingIcon = {
                                BearKitIcon2(
                                    asset = BearAsset2.TX_NOTE,
                                    contentDescription = null,
                                    size = 26.dp,
                                    shape = RoundedCornerShape(8.dp)
                                )
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onContinueTransfer() })
                        )

                        Button(
                            onClick = onContinueTransfer,
                            enabled = state.recipientState !is RecipientVerificationState.Checking &&
                                !state.isSubmitting,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("transfer_continue_button")
                        ) {
                            BearKitIcon(
                                asset = BearAsset.TRANSFER_SEND,
                                contentDescription = null,
                                size = 28.dp,
                                shape = CircleShape
                            )
                            Spacer(modifier = Modifier.size(10.dp))
                            Text(
                                text = stringResource(id = R.string.transfer_continue_button),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isConfirmSheetVisible) {
        TransferConfirmationBottomSheet(
            state = state,
            currentRateIdr = currentRateIdr,
            onPinChanged = onPinChanged,
            onTogglePinVisibility = onTogglePinVisibility,
            onConfirm = onConfirmTransfer,
            onDismiss = onDismissConfirmation
        )
    }

    state.receipt?.let { receipt ->
        BearReceiptDialog(
            receipt = receipt,
            primaryButtonLabel = stringResource(id = R.string.transfer_receipt_done),
            onCopyIdFeedback = onSnackbarMessage,
            onShareError = onSnackbarMessage,
            onDismiss = onReceiptDone
        )
    }
}

@Composable
private fun TransferConfirmationBottomSheet(
    state: TransferUiState,
    currentRateIdr: Double,
    onPinChanged: (String) -> Unit,
    onTogglePinVisibility: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val verifiedAccount = (state.recipientState as? RecipientVerificationState.Verified)?.account
    val amount = state.parsedAmount ?: 0.0
    val estimatedIdr = amount * currentRateIdr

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
                Text(
                    text = stringResource(id = R.string.transfer_confirm_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onSurface
                )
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
                    ConfirmationDetailRow(
                        label = "Penerima",
                        value = verifiedAccount?.fullName ?: state.receiverAccountInput
                    )
                    ConfirmationDetailRow(
                        label = "Rekening Tujuan",
                        value = verifiedAccount?.accountNumber ?: state.receiverAccountInput
                    )
                    ConfirmationDetailRow(
                        label = "Nominal Bear",
                        valueContent = {
                            BearAmountText(
                                amount = amount,
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                iconSize = 18.dp,
                                iconSpacing = 4.dp
                            )
                        }
                    )
                    ConfirmationDetailRow(
                        label = "Estimasi Rupiah",
                        value = CurrencyFormatter.formatIdr(estimatedIdr)
                    )
                    ConfirmationDetailRow(
                        label = "Catatan",
                        value = state.noteInput.trim().ifBlank { "-" }
                    )
                }
            }

            OutlinedTextField(
                value = state.pinInput,
                onValueChange = onPinChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transfer_confirm_pin_input"),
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
                            imageVector = if (state.isPinVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = "Tampilkan PIN"
                        )
                    }
                },
                visualTransformation = if (state.isPinVisible) {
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

            if (!state.errorMessage.isNullOrBlank()) {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.error
                )
            }

            Button(
                onClick = onConfirm,
                enabled = !state.isSubmitting && state.pinInput.length == 6,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("transfer_confirm_submit_button")
            ) {
                if (state.isSubmitting) {
                    LoadingIndicator(
                        modifier = Modifier.size(28.dp),
                        color = colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.transfer_confirm_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ConfirmationDetailRow(
    label: String,
    value: String? = null,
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
            valueContent()
        } else {
            Text(
                text = value.orEmpty(),
                style = if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                color = if (highlight) colorScheme.primary else colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private val previewTransferState = TransferUiState(
    receiverAccountInput = "BR-5510-7721",
    amountInput = "50",
    noteInput = "Hadiah jajan beruang",
    recipientState = RecipientVerificationState.Verified(
        BearAccount(
            id = "acc-2",
            accountNumber = "BR-5510-7721",
            fullName = "Dimas Madu",
            username = "dimasmadu",
            balance = 240.0,
            createdAt = "2026-12-09T09:00:00Z"
        )
    )
)

@Preview(name = "Transfer Light", showBackground = true)
@Composable
private fun TransferLightPreview() {
    EBankingBearTheme(darkTheme = false) {
        TransferScreenContent(
            state = previewTransferState,
            senderBalance = 150.0,
            currentRateIdr = 625.0,
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onReceiverAccountChanged = {},
            onVerifyRecipient = {},
            onAmountChanged = {},
            onQuickAmountSelected = {},
            onNoteChanged = {},
            onContinueTransfer = {},
            onDismissConfirmation = {},
            onPinChanged = {},
            onTogglePinVisibility = {},
            onConfirmTransfer = {},
            onSnackbarMessage = {},
            onReceiptDone = {}
        )
    }
}

@Preview(name = "Transfer Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransferDarkPreview() {
    EBankingBearTheme(darkTheme = true) {
        TransferScreenContent(
            state = previewTransferState,
            senderBalance = 150.0,
            currentRateIdr = 625.0,
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onReceiverAccountChanged = {},
            onVerifyRecipient = {},
            onAmountChanged = {},
            onQuickAmountSelected = {},
            onNoteChanged = {},
            onContinueTransfer = {},
            onDismissConfirmation = {},
            onPinChanged = {},
            onTogglePinVisibility = {},
            onConfirmTransfer = {},
            onSnackbarMessage = {},
            onReceiptDone = {}
        )
    }
}
