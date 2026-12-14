// File: app/src/main/java/com/ebanking/bear/ui/screens/DashboardScreen.kt
@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ebanking.bear.data.model.BearAccount
import com.ebanking.bear.data.model.BearTransaction
import com.ebanking.bear.data.model.EconomySnapshot
import com.ebanking.bear.data.model.TransactionFilter
import com.ebanking.bear.ui.components.BearAmountText
import com.ebanking.bear.ui.components.BearAsset
import com.ebanking.bear.ui.components.BearAsset2
import com.ebanking.bear.ui.components.BearCurrencyIcon
import com.ebanking.bear.ui.components.BearKitIcon
import com.ebanking.bear.ui.components.BearKitIcon2
import com.ebanking.bear.ui.components.BearReceiptDialog
import com.ebanking.bear.ui.components.BearVirtualCardBackdrop
import com.ebanking.bear.ui.state.BearBankViewModel
import com.ebanking.bear.ui.state.DashboardUiState
import com.ebanking.bear.ui.theme.BearNumericStyles
import com.ebanking.bear.ui.theme.BearTheme
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.ebanking.bear.util.CurrencyFormatter
import com.example.R
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: BearBankViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateToTransfer: () -> Unit,
    onNavigateToBearPay: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.dashboardState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    DashboardScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        bottomBar = bottomBar,
        onRefreshAll = viewModel::refreshDashboard,
        onRefreshRate = viewModel::refreshEconomyRateOnly,
        onToggleBalanceVisibility = viewModel::toggleBalanceVisibility,
        onCopyAccountNumber = { accountNumber ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Nomor Rekening Bear", accountNumber))
            scope.launch {
                snackbarHostState.showSnackbar("Nomor rekening $accountNumber disalin")
            }
        },
        onSelectFilter = viewModel::onSelectTransactionFilter,
        onTransactionClick = viewModel::onOpenTransactionReceipt,
        onDismissReceipt = viewModel::onDismissTransactionReceipt,
        onSnackbarMessage = { msg ->
            scope.launch { snackbarHostState.showSnackbar(msg) }
        },
        onNavigateToTransfer = onNavigateToTransfer,
        onNavigateToBearPay = onNavigateToBearPay,
        onLogout = viewModel::logout,
        modifier = modifier
    )
}

@Composable
fun DashboardScreenContent(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    bottomBar: @Composable () -> Unit,
    onRefreshAll: () -> Unit,
    onRefreshRate: () -> Unit,
    onToggleBalanceVisibility: () -> Unit,
    onCopyAccountNumber: (String) -> Unit,
    onSelectFilter: (TransactionFilter) -> Unit,
    onTransactionClick: (BearTransaction) -> Unit,
    onDismissReceipt: () -> Unit,
    onSnackbarMessage: (String) -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToBearPay: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var showCentralBankSheet by rememberSaveable { mutableStateOf(false) }
    val filteredList = state.filteredTransactions

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = bottomBar
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item(key = "header") {
                    DashboardHeader(
                        fullName = state.account?.fullName ?: "Nasabah Bear",
                        username = state.account?.username,
                        isLoading = state.isLoading,
                        onRefresh = onRefreshAll,
                        onLogout = onLogout
                    )
                }

                if (state.isLoading && state.account == null) {
                    item(key = "initial_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ContainedLoadingIndicator()
                                Text(
                                    text = "Menghubungkan ke Bank Sentral Bear...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    item(key = "debit_card") {
                        PremiumBearDebitCard(
                            account = state.account,
                            equivalentIdr = state.equivalentIdr,
                            isBalanceHidden = state.isBalanceHidden,
                            onToggleVisibility = onToggleBalanceVisibility,
                            onCopyAccountNumber = onCopyAccountNumber
                        )
                    }

                    item(key = "quick_actions") {
                        ExpressiveQuickActionsDock(
                            isRefreshingRate = state.isRefreshingRate,
                            onBearPayClick = onNavigateToBearPay,
                            onTransferClick = onNavigateToTransfer,
                            onRefreshRateClick = onRefreshRate,
                            onCentralBankInfoClick = { showCentralBankSheet = true }
                        )
                    }

                    item(key = "central_bank_card") {
                        CentralBankLiveCard(
                            economy = state.economy,
                            isRefreshing = state.isRefreshingRate || state.isLoading,
                            onOpenDetails = { showCentralBankSheet = true }
                        )
                    }

                    item(key = "transactions_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(id = R.string.dashboard_transactions_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colorScheme.onBackground
                                )
                                if (state.isLoading) {
                                    LoadingIndicator(modifier = Modifier.size(26.dp))
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = "${filteredList.size} transaksi • ketuk struk",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            TransactionFilterBar(
                                selectedFilter = state.selectedFilter,
                                onSelectFilter = onSelectFilter
                            )
                        }
                    }

                    if (filteredList.isEmpty() && !state.isLoading) {
                        item(key = "transactions_empty") {
                            EmptyTransactionsCard(selectedFilter = state.selectedFilter)
                        }
                    } else {
                        val activeAccountNumber = state.account?.accountNumber.orEmpty()
                        items(
                            items = filteredList,
                            key = { tx -> tx.id }
                        ) { tx ->
                            TransactionItemCard(
                                transaction = tx,
                                activeAccountNumber = activeAccountNumber,
                                onClick = { onTransactionClick(tx) }
                            )
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    if (showCentralBankSheet) {
        CentralBankInfoBottomSheet(
            economy = state.economy,
            onDismiss = { showCentralBankSheet = false }
        )
    }

    state.selectedReceipt?.let { receipt ->
        BearReceiptDialog(
            receipt = receipt,
            primaryButtonLabel = "Tutup Bukti Transaksi",
            onCopyIdFeedback = onSnackbarMessage,
            onShareError = onSnackbarMessage,
            onDismiss = onDismissReceipt
        )
    }
}

@Composable
private fun TransactionFilterBar(
    selectedFilter: TransactionFilter,
    onSelectFilter: (TransactionFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BearKitIcon2(
            asset = BearAsset2.FILTER_TX,
            contentDescription = "Filter mutasi",
            size = 28.dp,
            shape = RoundedCornerShape(8.dp)
        )
        listOf(
            TransactionFilter.ALL to "Semua",
            TransactionFilter.INCOMING to "Masuk",
            TransactionFilter.OUTGOING to "Keluar"
        ).forEach { (filter, label) ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onSelectFilter(filter) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colorScheme.primary,
                    selectedLabelColor = colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("dashboard_filter_${filter.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun DashboardHeader(
    fullName: String,
    username: String?,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(1.5.dp, colorScheme.secondary.copy(alpha = 0.7f)),
                shadowElevation = 2.dp,
                modifier = Modifier.size(48.dp)
            ) {
                BearKitIcon(
                    asset = BearAsset.BEAR_AVATAR,
                    contentDescription = "Avatar Nasabah Bear",
                    size = 48.dp,
                    shape = CircleShape
                )
            }
            Column {
                Text(
                    text = stringResource(id = R.string.dashboard_greeting, fullName),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (!username.isNullOrBlank()) "@$username • E-Banking Bear" else "E-Banking Bear",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                onClick = onRefresh,
                enabled = !isLoading,
                shape = CircleShape,
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dashboard_refresh_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isLoading) {
                        LoadingIndicator(modifier = Modifier.size(22.dp))
                    } else {
                        BearKitIcon(
                            asset = BearAsset.REFRESH_RATE,
                            contentDescription = stringResource(id = R.string.dashboard_refresh_cd),
                            size = 34.dp,
                            shape = CircleShape
                        )
                    }
                }
            }

            Surface(
                onClick = onLogout,
                shape = CircleShape,
                color = colorScheme.errorContainer.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.25f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dashboard_logout_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BearKitIcon(
                        asset = BearAsset.LOGOUT,
                        contentDescription = stringResource(id = R.string.dashboard_logout_cd),
                        size = 34.dp,
                        shape = CircleShape
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumBearDebitCard(
    account: BearAccount?,
    equivalentIdr: Double,
    isBalanceHidden: Boolean,
    onToggleVisibility: () -> Unit,
    onCopyAccountNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = BearTheme.extendedColors
    val motionScheme = MaterialTheme.motionScheme
    val accountNumber = account?.accountNumber ?: "BR-0000-0000"
    val balanceBear = account?.balance ?: 0.0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_debit_card"),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, extended.debitCardGold.copy(alpha = 0.42f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            BearVirtualCardBackdrop(
                modifier = Modifier.matchParentSize(),
                imageAlpha = 0.85f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = extended.debitCardGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, extended.debitCardGold.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BearKitIcon(
                                asset = BearAsset.BEAR_PRIORITY,
                                contentDescription = null,
                                size = 24.dp,
                                shape = CircleShape
                            )
                            Text(
                                text = "BEAR PRIORITY",
                                style = MaterialTheme.typography.labelSmall,
                                color = extended.debitCardGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleVisibility,
                        shape = CircleShape,
                        color = extended.debitCardTextPrimary.copy(alpha = if (isBalanceHidden) 0.10f else 0.18f),
                        border = BorderStroke(
                            1.dp,
                            extended.debitCardGold.copy(alpha = if (isBalanceHidden) 0.25f else 0.5f)
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dashboard_toggle_balance_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            BearKitIcon(
                                asset = BearAsset.EYE_BALANCE,
                                contentDescription = stringResource(id = R.string.dashboard_toggle_balance_cd),
                                size = 34.dp,
                                shape = CircleShape,
                                modifier = Modifier.alpha(if (isBalanceHidden) 0.5f else 1f)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isBalanceHidden) "Saldo Bear (Disembunyikan)" else "Saldo Bear Tersedia",
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.debitCardTextSecondary
                    )
                    AnimatedContent(
                        targetState = isBalanceHidden,
                        transitionSpec = {
                            fadeIn(motionScheme.fastEffectsSpec()) togetherWith
                                fadeOut(motionScheme.fastEffectsSpec())
                        },
                        label = "balance_visibility_anim"
                    ) { hidden ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BearAmountText(
                                amount = balanceBear,
                                hidden = hidden,
                                style = BearNumericStyles.balancePrimary,
                                color = extended.debitCardTextPrimary,
                                iconSize = 32.dp,
                                iconSpacing = 6.dp
                            )
                            Surface(
                                shape = CircleShape,
                                color = extended.debitCardTextPrimary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (hidden) {
                                        "≈ Rp •••••••"
                                    } else {
                                        "≈ ${CurrencyFormatter.formatIdr(equivalentIdr)} (live)"
                                    },
                                    style = BearNumericStyles.balanceEquivalentIdr,
                                    color = extended.debitCardGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = extended.debitCardTextPrimary.copy(alpha = 0.14f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "NOMOR REKENING",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.debitCardTextSecondary.copy(alpha = 0.85f)
                        )
                        Text(
                            text = accountNumber,
                            style = BearNumericStyles.accountNumberMono,
                            color = extended.debitCardTextPrimary
                        )
                    }

                    Surface(
                        onClick = { onCopyAccountNumber(accountNumber) },
                        shape = CircleShape,
                        color = extended.debitCardGold,
                        contentColor = extended.debitCardEnd,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("dashboard_copy_account_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 8.dp, end = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BearKitIcon(
                                asset = BearAsset.COPY_CARD,
                                contentDescription = stringResource(id = R.string.dashboard_copy_account_cd),
                                size = 30.dp,
                                shape = CircleShape
                            )
                            Text(
                                text = "Salin",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveQuickActionsDock(
    isRefreshingRate: Boolean,
    onBearPayClick: () -> Unit,
    onTransferClick: () -> Unit,
    onRefreshRateClick: () -> Unit,
    onCentralBankInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_quick_actions_group"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickActionTile(
            label = stringResource(id = R.string.dashboard_action_bearpay),
            highlighted = true,
            isLoading = false,
            onClick = onBearPayClick,
            icon = {
                BearKitIcon2(
                    asset = BearAsset2.QR_CODE,
                    contentDescription = null,
                    size = 38.dp,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_action_bearpay")
        )
        QuickActionTile(
            label = "Transfer",
            highlighted = false,
            isLoading = false,
            onClick = onTransferClick,
            icon = {
                BearKitIcon(
                    asset = BearAsset.TRANSFER_SEND,
                    contentDescription = null,
                    size = 38.dp,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_action_transfer")
        )
        QuickActionTile(
            label = "Kurs",
            highlighted = false,
            isLoading = isRefreshingRate,
            onClick = onRefreshRateClick,
            icon = {
                BearKitIcon(
                    asset = BearAsset.REFRESH_RATE,
                    contentDescription = null,
                    size = 38.dp,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_action_refresh_rate")
        )
        QuickActionTile(
            label = "Sentral",
            highlighted = false,
            isLoading = false,
            onClick = onCentralBankInfoClick,
            icon = {
                BearKitIcon(
                    asset = BearAsset.CENTRAL_BANK,
                    contentDescription = null,
                    size = 38.dp,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_action_central_bank")
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    highlighted: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "quick_action_scale_$label"
    )

    val containerColor = if (highlighted) {
        colorScheme.primaryContainer
    } else {
        colorScheme.surfaceContainerLow
    }
    val borderColor = if (highlighted) {
        colorScheme.secondary.copy(alpha = 0.7f)
    } else {
        colorScheme.outlineVariant.copy(alpha = 0.55f)
    }
    val titleColor = if (highlighted) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        enabled = !isLoading,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        tonalElevation = if (highlighted) 4.dp else 1.dp,
        shadowElevation = if (highlighted) 3.dp else 0.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(92.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    LoadingIndicator(modifier = Modifier.size(26.dp))
                } else {
                    icon()
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CentralBankLiveCard(
    economy: EconomySnapshot?,
    isRefreshing: Boolean,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    val maxSupply = economy?.maxSupply ?: 4000.0
    val circulating = economy?.circulatingSupply ?: 0.0
    val vaultBalance = economy?.vaultBalance ?: maxSupply
    val currentRate = economy?.currentRateIdr ?: 500.0
    val targetProgress = economy?.circulationRatio ?: 0f

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "circulation_progress"
    )

    Card(
        onClick = onOpenDetails,
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_central_bank_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                    BearKitIcon(
                        asset = BearAsset.CENTRAL_BANK,
                        contentDescription = null,
                        size = 40.dp,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Column {
                        Text(
                            text = "Live Bank Sentral Bear",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Hard Cap Terkunci • Kurs Dinamis",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isRefreshing) {
                    LoadingIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Surface(
                        shape = CircleShape,
                        color = BearTheme.extendedColors.verifiedContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            BearKitIcon(
                                asset = BearAsset.LIVE_CHART,
                                contentDescription = null,
                                size = 20.dp,
                                shape = CircleShape
                            )
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BearTheme.extendedColors.verifiedBadge
                            )
                        }
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kurs Saat Ini",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onPrimaryContainer
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "1",
                            style = MaterialTheme.typography.titleLarge,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        BearCurrencyIcon(size = 20.dp, contentDescription = null)
                        Text(
                            text = "= ${CurrencyFormatter.formatIdr(currentRate)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${CurrencyFormatter.formatBearWhole(circulating)} / ${CurrencyFormatter.formatBearWhole(maxSupply)} Bear beredar",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "${(animatedProgress * 100f).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.secondary
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape),
                    color = colorScheme.secondary,
                    trackColor = colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BearKitIcon(
                            asset = BearAsset.VAULT_SAFE,
                            contentDescription = null,
                            size = 22.dp,
                            shape = CircleShape
                        )
                        Text(
                            text = "Brankas:",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        BearAmountText(
                            amount = vaultBalance,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            iconSize = 14.dp,
                            iconSpacing = 2.dp
                        )
                    }
                    Text(
                        text = "Ketuk untuk rumus",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionItemCard(
    transaction: BearTransaction,
    activeAccountNumber: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = BearTheme.extendedColors
    val isMerchantPay = transaction.txType.equals("MERCHANT_PAY", ignoreCase = true)
    val isIncoming = transaction.isIncomingFor(activeAccountNumber)
    val accentColor = if (isIncoming) extended.incomingAmount else extended.outgoingAmount
    val counterparty = if (isIncoming) {
        transaction.senderAccount?.takeIf { it.isNotBlank() } ?: "Bank Sentral Bear"
    } else {
        transaction.receiverAccount?.takeIf { it.isNotBlank() } ?: "Rekening Bear"
    }
    val titleText = transaction.note?.takeIf { it.isNotBlank() }
        ?: when {
            isMerchantPay -> "BearPay • $counterparty"
            isIncoming -> "Terima Bear dari $counterparty"
            else -> "Transfer ke $counterparty"
        }

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_item_${transaction.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isMerchantPay) {
                BearKitIcon2(
                    asset = BearAsset2.QR_CODE,
                    contentDescription = "Pembayaran BearPay",
                    size = 44.dp,
                    shape = RoundedCornerShape(14.dp)
                )
            } else {
                BearKitIcon(
                    asset = if (isIncoming) BearAsset.TX_INCOMING else BearAsset.TX_OUTGOING,
                    contentDescription = if (isIncoming) "Transaksi masuk" else "Transaksi keluar",
                    size = 44.dp,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isMerchantPay) {
                        "BearPay • $counterparty • ${CurrencyFormatter.formatIsoDate(transaction.createdAt)}"
                    } else {
                        "$counterparty • ${CurrencyFormatter.formatIsoDate(transaction.createdAt)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Kurs: ${CurrencyFormatter.formatIdr(transaction.rateIdrAtTx)}/B • Ketuk lihat struk",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                BearAmountText(
                    amount = transaction.amount,
                    signed = true,
                    isIncoming = isIncoming,
                    style = BearNumericStyles.transactionAmount,
                    color = accentColor,
                    iconSize = 16.dp,
                    iconSpacing = 2.dp
                )
                Text(
                    text = CurrencyFormatter.formatIdr(transaction.amount * transaction.rateIdrAtTx),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyTransactionsCard(
    selectedFilter: TransactionFilter,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BearKitIcon(
                asset = BearAsset.RECEIPT_STRUK,
                contentDescription = null,
                size = 56.dp,
                shape = RoundedCornerShape(18.dp)
            )
            Text(
                text = when (selectedFilter) {
                    TransactionFilter.ALL -> stringResource(id = R.string.dashboard_transactions_empty_title)
                    TransactionFilter.INCOMING -> "Belum ada dana masuk"
                    TransactionFilter.OUTGOING -> "Belum ada transfer keluar"
                },
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface
            )
            Text(
                text = stringResource(id = R.string.dashboard_transactions_empty_body),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CentralBankInfoBottomSheet(
    economy: EconomySnapshot?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val maxSupply = economy?.maxSupply ?: 4000.0
    val circulating = economy?.circulatingSupply ?: 0.0
    val vault = economy?.vaultBalance ?: maxSupply
    val currentRate = economy?.currentRateIdr ?: 500.0
    val circulatingIdr = economy?.circulatingIdrValue ?: (circulating * currentRate)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BearKitIcon(
                    asset = BearAsset.CENTRAL_BANK,
                    contentDescription = null,
                    size = 52.dp,
                    shape = RoundedCornerShape(16.dp)
                )
                Column {
                    Text(
                        text = "Bank Sentral Bear",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Kebijakan Moneter & Hard Cap 4.000 Bear",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colorScheme.secondaryContainer.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BearKitIcon(
                            asset = BearAsset.LIVE_CHART,
                            contentDescription = null,
                            size = 24.dp,
                            shape = RoundedCornerShape(8.dp)
                        )
                        Text(
                            text = "Rumus Kurs Dinamis Bear → Rupiah",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSecondaryContainer
                        )
                    }
                    Text(
                        text = "Kurs IDR = 500 × (1 + (Beredar / 4.000))",
                        style = BearNumericStyles.accountNumberMono,
                        color = colorScheme.primary
                    )
                    Text(
                        text = "Semakin banyak Bear beredar dari brankas Bank Sentral ke tangan nasabah, semakin langka dan tinggi nilai tukarnya dari Rp 500 hingga Rp 1.000 per Bear.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EconomyMetricRow(label = "Suplai Maksimal (Hard Cap)") {
                    BearAmountText(
                        amount = maxSupply,
                        wholeNumberOnly = true,
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        iconSize = 16.dp,
                        iconSpacing = 3.dp
                    )
                }
                EconomyMetricRow(label = "Bear Beredar di Nasabah") {
                    BearAmountText(
                        amount = circulating,
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        iconSize = 16.dp,
                        iconSpacing = 3.dp
                    )
                }
                EconomyMetricRow(label = "Sisa Brankas Bank Sentral") {
                    BearAmountText(
                        amount = vault,
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        iconSize = 16.dp,
                        iconSpacing = 3.dp
                    )
                }
                EconomyMetricRow(label = "Kurs Live Saat Ini") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "1",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        BearCurrencyIcon(size = 15.dp, contentDescription = null)
                        Text(
                            text = "= ${CurrencyFormatter.formatIdr(currentRate)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                EconomyMetricRow(
                    label = "Kapitalisasi Beredar",
                    value = CurrencyFormatter.formatIdr(circulatingIdr)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun EconomyMetricRow(
    label: String,
    value: String? = null,
    valueContent: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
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
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private val previewDashboardState = DashboardUiState(
    isLoading = false,
    account = BearAccount(
        id = "acc-1",
        accountNumber = "BR-8421-9042",
        fullName = "Nabila Bear",
        username = "nabila.bear",
        balance = 150.0,
        createdAt = "2026-12-10T10:15:00Z"
    ),
    economy = EconomySnapshot(
        maxSupply = 4000.0,
        vaultBalance = 3000.0,
        circulatingSupply = 1000.0,
        currentRateIdr = 625.0,
        circulatingIdrValue = 625000.0
    ),
    transactions = listOf(
        BearTransaction(
            id = "tx-1",
            senderAccount = "BR-1122-3344",
            receiverAccount = "BR-8421-9042",
            amount = 50.0,
            rateIdrAtTx = 625.0,
            txType = "TRANSFER",
            note = "Traktir kopi susu beruang",
            createdAt = "2026-12-13T12:30:00Z"
        ),
        BearTransaction(
            id = "tx-2",
            senderAccount = "BR-8421-9042",
            receiverAccount = "BR-9900-1122",
            amount = 45.0,
            rateIdrAtTx = 625.0,
            txType = "MERCHANT_PAY",
            note = "Dita Shop - Boneka Beruang Madu (BP-A1B2C3)",
            createdAt = "2026-12-12T18:10:00Z"
        )
    )
)

@Preview(name = "Dashboard Light", showBackground = true)
@Composable
private fun DashboardLightPreview() {
    EBankingBearTheme(darkTheme = false) {
        DashboardScreenContent(
            state = previewDashboardState,
            snackbarHostState = remember { SnackbarHostState() },
            bottomBar = {},
            onRefreshAll = {},
            onRefreshRate = {},
            onToggleBalanceVisibility = {},
            onCopyAccountNumber = {},
            onSelectFilter = {},
            onTransactionClick = {},
            onDismissReceipt = {},
            onSnackbarMessage = {},
            onNavigateToTransfer = {},
            onNavigateToBearPay = {},
            onLogout = {}
        )
    }
}

@Preview(name = "Dashboard Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DashboardDarkPreview() {
    EBankingBearTheme(darkTheme = true) {
        DashboardScreenContent(
            state = previewDashboardState,
            snackbarHostState = remember { SnackbarHostState() },
            bottomBar = {},
            onRefreshAll = {},
            onRefreshRate = {},
            onToggleBalanceVisibility = {},
            onCopyAccountNumber = {},
            onSelectFilter = {},
            onTransactionClick = {},
            onDismissReceipt = {},
            onSnackbarMessage = {},
            onNavigateToTransfer = {},
            onNavigateToBearPay = {},
            onLogout = {}
        )
    }
}
