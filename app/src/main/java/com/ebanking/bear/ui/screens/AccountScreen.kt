// File: app/src/main/java/com/ebanking/bear/ui/screens/AccountScreen.kt
@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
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
import com.ebanking.bear.data.model.AccountStats
import com.ebanking.bear.data.model.BearAccount
import com.ebanking.bear.data.model.BearTransaction
import com.ebanking.bear.data.model.EconomySnapshot
import com.ebanking.bear.ui.components.BearAmountText
import com.ebanking.bear.ui.components.BearAsset
import com.ebanking.bear.ui.components.BearAsset2
import com.ebanking.bear.ui.components.BearKitIcon
import com.ebanking.bear.ui.components.BearKitIcon2
import com.ebanking.bear.ui.components.BearVirtualCardBackdrop
import com.ebanking.bear.ui.state.AccountUiState
import com.ebanking.bear.ui.state.BearBankViewModel
import com.ebanking.bear.ui.state.DashboardUiState
import com.ebanking.bear.ui.theme.BearNumericStyles
import com.ebanking.bear.ui.theme.BearTheme
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.ebanking.bear.util.CurrencyFormatter
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    viewModel: BearBankViewModel,
    snackbarHostState: SnackbarHostState,
    bottomBar: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val accountState by viewModel.accountState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AccountScreenContent(
        dashboardState = dashboardState,
        accountState = accountState,
        snackbarHostState = snackbarHostState,
        bottomBar = bottomBar,
        onCopyAccountNumber = { accountNumber ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Nomor Rekening Bear", accountNumber))
            scope.launch {
                snackbarHostState.showSnackbar("Nomor rekening $accountNumber disalin")
            }
        },
        onOpenEditName = viewModel::openEditNameSheet,
        onDismissEditName = viewModel::dismissEditNameSheet,
        onEditNameChanged = viewModel::onEditNameInputChanged,
        onSubmitEditName = viewModel::submitUpdateFullName,
        onOpenChangePin = viewModel::openChangePinSheet,
        onDismissChangePin = viewModel::dismissChangePinSheet,
        onCurrentPinChanged = viewModel::onCurrentPinChanged,
        onNewPinChanged = viewModel::onNewPinChanged,
        onConfirmNewPinChanged = viewModel::onConfirmNewPinChanged,
        onTogglePinVisibility = viewModel::onToggleAccountPinVisibility,
        onSubmitChangePin = viewModel::submitChangePin,
        onLogout = viewModel::logout,
        modifier = modifier
    )
}

@Composable
fun AccountScreenContent(
    dashboardState: DashboardUiState,
    accountState: AccountUiState,
    snackbarHostState: SnackbarHostState,
    bottomBar: @Composable () -> Unit,
    onCopyAccountNumber: (String) -> Unit,
    onOpenEditName: () -> Unit,
    onDismissEditName: () -> Unit,
    onEditNameChanged: (String) -> Unit,
    onSubmitEditName: () -> Unit,
    onOpenChangePin: () -> Unit,
    onDismissChangePin: () -> Unit,
    onCurrentPinChanged: (String) -> Unit,
    onNewPinChanged: (String) -> Unit,
    onConfirmNewPinChanged: (String) -> Unit,
    onTogglePinVisibility: () -> Unit,
    onSubmitChangePin: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val account = dashboardState.account
    val stats = dashboardState.accountStats
    var showQrSheet by rememberSaveable { mutableStateOf(false) }
    var showHelpSheet by rememberSaveable { mutableStateOf(false) }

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
                item(key = "account_header") {
                    AccountProfileHeader(account = account)
                }

                item(key = "virtual_card_interactive") {
                    InteractiveVirtualBearCard(
                        account = account,
                        equivalentIdr = dashboardState.equivalentIdr,
                        isBalanceHidden = dashboardState.isBalanceHidden,
                        onCopyAccountNumber = onCopyAccountNumber
                    )
                }

                item(key = "qr_and_copy_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { showQrSheet = true },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("account_qr_button")
                        ) {
                            BearKitIcon2(
                                asset = BearAsset2.QR_CODE,
                                contentDescription = null,
                                size = 26.dp,
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "QR Rekening",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                account?.accountNumber?.let(onCopyAccountNumber)
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("account_copy_number_button")
                        ) {
                            BearKitIcon(
                                asset = BearAsset.COPY_CARD,
                                contentDescription = null,
                                size = 26.dp,
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Salin Rekening",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                item(key = "account_statistics") {
                    AccountStatisticsSection(
                        stats = stats,
                        equivalentIdr = dashboardState.equivalentIdr
                    )
                }

                item(key = "account_settings_card") {
                    AccountSettingsSection(
                        onEditName = onOpenEditName,
                        onChangePin = onOpenChangePin,
                        onOpenHelp = { showHelpSheet = true },
                        onLogout = onLogout
                    )
                }

                item(key = "account_bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (showQrSheet && account != null) {
        AccountQrBottomSheet(
            account = account,
            onCopyAccountNumber = onCopyAccountNumber,
            onDismiss = { showQrSheet = false }
        )
    }

    if (accountState.isEditNameSheetVisible) {
        EditFullNameBottomSheet(
            state = accountState,
            onNameChanged = onEditNameChanged,
            onSubmit = onSubmitEditName,
            onDismiss = onDismissEditName
        )
    }

    if (accountState.isChangePinSheetVisible) {
        ChangePinBottomSheet(
            state = accountState,
            onCurrentPinChanged = onCurrentPinChanged,
            onNewPinChanged = onNewPinChanged,
            onConfirmNewPinChanged = onConfirmNewPinChanged,
            onTogglePinVisibility = onTogglePinVisibility,
            onSubmit = onSubmitChangePin,
            onDismiss = onDismissChangePin
        )
    }

    if (showHelpSheet) {
        AccountHelpBottomSheet(onDismiss = { showHelpSheet = false })
    }
}

@Composable
private fun AccountProfileHeader(
    account: BearAccount?,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            border = BorderStroke(2.dp, colorScheme.secondary.copy(alpha = 0.75f)),
            shadowElevation = 4.dp,
            modifier = Modifier.size(64.dp)
        ) {
            BearKitIcon2(
                asset = BearAsset2.NAV_ACCOUNT,
                contentDescription = "Profil Akun Bear",
                size = 64.dp,
                shape = CircleShape
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = account?.fullName ?: "Nasabah Bear",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BearKitIcon(
                    asset = BearAsset.VERIFIED_BADGE,
                    contentDescription = "Terverifikasi",
                    size = 22.dp,
                    shape = CircleShape
                )
            }
            Text(
                text = "@${account?.username ?: "nasabah"} • Bergabung ${CurrencyFormatter.formatIsoDate(account?.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InteractiveVirtualBearCard(
    account: BearAccount?,
    equivalentIdr: Double,
    isBalanceHidden: Boolean,
    onCopyAccountNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = BearTheme.extendedColors
    val motionScheme = MaterialTheme.motionScheme
    val density = LocalDensity.current.density
    var isFlipped by rememberSaveable { mutableStateOf(false) }

    val rotationY by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "virtual_card_flip"
    )
    val accountNumber = account?.accountNumber ?: "BR-0000-0000"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9.4f)
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 14f * density
            }
            .clickable { isFlipped = !isFlipped }
            .testTag("account_virtual_card"),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        border = BorderStroke(1.2.dp, extended.debitCardGold.copy(alpha = 0.48f))
    ) {
        if (rotationY <= 90f) {
            // Front Face — Luxury Virtual Bear Debit Card
            Box(modifier = Modifier.fillMaxSize()) {
                BearVirtualCardBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    imageAlpha = 0.88f
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BearKitIcon2(
                                asset = BearAsset2.VIRTUAL_CARD,
                                contentDescription = null,
                                size = 34.dp,
                                shape = RoundedCornerShape(10.dp)
                            )
                            Column {
                                Text(
                                    text = "BEAR VIRTUAL CARD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.debitCardGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Ketuk kartu untuk QR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.debitCardTextSecondary.copy(alpha = 0.8f)
                                )
                            }
                        }

                        BearKitIcon(
                            asset = BearAsset.BEAR_PRIORITY,
                            contentDescription = null,
                            size = 32.dp,
                            shape = CircleShape
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BearAmountText(
                            amount = account?.balance ?: 0.0,
                            hidden = isBalanceHidden,
                            style = MaterialTheme.typography.headlineMedium,
                            color = extended.debitCardTextPrimary,
                            fontWeight = FontWeight.Bold,
                            iconSize = 26.dp,
                            iconSpacing = 5.dp
                        )
                        Text(
                            text = if (isBalanceHidden) {
                                "≈ Rp •••••••"
                            } else {
                                "≈ ${CurrencyFormatter.formatIdr(equivalentIdr)}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.debitCardGold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = (account?.fullName ?: "NASABAH BEAR").uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.debitCardTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = accountNumber,
                                style = BearNumericStyles.accountNumberMono,
                                color = extended.debitCardTextSecondary
                            )
                        }
                        BearKitIcon2(
                            asset = BearAsset2.QR_CODE,
                            contentDescription = "Tampilkan QR",
                            size = 30.dp,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        } else {
            // Back Face — Flipped QR Code & Instant Copy
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { this.rotationY = 180f }
            ) {
                BearVirtualCardBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    imageAlpha = 0.35f
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = Color(0xFFFFF8EE),
                        border = BorderStroke(2.dp, extended.debitCardGold),
                        modifier = Modifier.size(126.dp)
                    ) {
                        BearAccountQrCanvas(
                            payload = accountNumber,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "QR REKENING BEAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.debitCardGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = accountNumber,
                            style = BearNumericStyles.accountNumberMono,
                            color = extended.debitCardTextPrimary
                        )
                        Text(
                            text = "Bagikan ke pasangan atau teman untuk menerima transfer Bear instan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.debitCardTextSecondary
                        )
                        Surface(
                            onClick = { onCopyAccountNumber(accountNumber) },
                            shape = CircleShape,
                            color = extended.debitCardGold,
                            contentColor = extended.debitCardEnd
                        ) {
                            Text(
                                text = "Salin Nomor",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountStatisticsSection(
    stats: AccountStats,
    equivalentIdr: Double,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = BearTheme.extendedColors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Statistik Akun",
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMetricCard(
                label = "Total Masuk",
                subLabel = "${stats.incomingCount} transaksi",
                valueColor = extended.incomingAmount,
                icon = {
                    BearKitIcon(
                        asset = BearAsset.TX_INCOMING,
                        contentDescription = null,
                        size = 34.dp,
                        shape = RoundedCornerShape(10.dp)
                    )
                },
                valueContent = {
                    BearAmountText(
                        amount = stats.totalIncomingBear,
                        signed = true,
                        isIncoming = true,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.incomingAmount,
                        iconSize = 16.dp,
                        iconSpacing = 2.dp
                    )
                },
                modifier = Modifier.weight(1f)
            )
            StatMetricCard(
                label = "Total Keluar",
                subLabel = "${stats.outgoingCount} transaksi",
                valueColor = extended.outgoingAmount,
                icon = {
                    BearKitIcon(
                        asset = BearAsset.TX_OUTGOING,
                        contentDescription = null,
                        size = 34.dp,
                        shape = RoundedCornerShape(10.dp)
                    )
                },
                valueContent = {
                    BearAmountText(
                        amount = stats.totalOutgoingBear,
                        signed = true,
                        isIncoming = false,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.outgoingAmount,
                        iconSize = 16.dp,
                        iconSpacing = 2.dp
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMetricCard(
                label = "Aktivitas Mutasi",
                value = "${stats.totalTxCount} Transaksi",
                subLabel = "30 mutasi terakhir",
                valueColor = colorScheme.onSurface,
                icon = {
                    BearKitIcon2(
                        asset = BearAsset2.TX_CALENDAR,
                        contentDescription = null,
                        size = 34.dp,
                        shape = RoundedCornerShape(10.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
            StatMetricCard(
                label = "Estimasi Rupiah",
                value = CurrencyFormatter.formatIdr(equivalentIdr),
                subLabel = "Berdasarkan kurs live",
                valueColor = colorScheme.primary,
                icon = {
                    BearKitIcon(
                        asset = BearAsset.VAULT_SAFE,
                        contentDescription = null,
                        size = 34.dp,
                        shape = RoundedCornerShape(10.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatMetricCard(
    label: String,
    subLabel: String,
    valueColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    valueContent: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                icon()
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (valueContent != null) {
                valueContent()
            } else {
                Text(
                    text = value.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AccountSettingsSection(
    onEditName: () -> Unit,
    onChangePin: () -> Unit,
    onOpenHelp: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Pengaturan & Keamanan",
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onBackground
        )

        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AccountActionRow(
                    title = "Edit Nama Lengkap",
                    subtitle = "Perbarui nama nasabah pada profil & kartu",
                    icon = {
                        BearKitIcon2(
                            asset = BearAsset2.EDIT_PROFILE,
                            contentDescription = null,
                            size = 40.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                    },
                    onClick = onEditName,
                    modifier = Modifier.testTag("account_edit_name_row")
                )
                HorizontalDivider(
                    color = colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                AccountActionRow(
                    title = "Ganti PIN 6 Digit",
                    subtitle = "Verifikasi PIN lama dan amankan transaksi Bear",
                    icon = {
                        BearKitIcon2(
                            asset = BearAsset2.CHANGE_PIN,
                            contentDescription = null,
                            size = 40.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                    },
                    onClick = onChangePin,
                    modifier = Modifier.testTag("account_change_pin_row")
                )
                HorizontalDivider(
                    color = colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                AccountActionRow(
                    title = "Bantuan E-Banking Bear",
                    subtitle = "Panduan rekening, kurs dinamis & keamanan",
                    icon = {
                        BearKitIcon2(
                            asset = BearAsset2.HELP_SUPPORT,
                            contentDescription = null,
                            size = 40.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                    },
                    onClick = onOpenHelp,
                    modifier = Modifier.testTag("account_help_row")
                )
                HorizontalDivider(
                    color = colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                AccountActionRow(
                    title = "Keluar dari Akun",
                    subtitle = "Akhiri sesi pada perangkat ini",
                    titleColor = colorScheme.error,
                    icon = {
                        BearKitIcon(
                            asset = BearAsset.LOGOUT,
                            contentDescription = null,
                            size = 40.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                    },
                    onClick = onLogout,
                    modifier = Modifier.testTag("account_logout_row")
                )
            }
        }
    }
}

@Composable
private fun AccountActionRow(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        icon()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun BearAccountQrCanvas(
    payload: String,
    modifier: Modifier = Modifier
) {
    val darkColor = Color(0xFF2B160C)
    val goldAccent = Color(0xFFB57211)
    val matrixSize = 21

    val modules = remember(payload) {
        val grid = Array(matrixSize) { BooleanArray(matrixSize) }
        fun drawFinder(startRow: Int, startCol: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    grid[startRow + r][startCol + c] = isBorder || isCenter
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, matrixSize - 7)
        drawFinder(matrixSize - 7, 0)

        var seed = payload.fold(2166136261L) { acc, ch ->
            ((acc xor ch.code.toLong()) * 16777619L) and 0x7FFFFFFFL
        }
        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= matrixSize - 8
                val inBottomLeft = r >= matrixSize - 8 && c < 8
                val inCenterEmblem = r in 8..12 && c in 8..12
                if (!inTopLeft && !inTopRight && !inBottomLeft && !inCenterEmblem) {
                    seed = (seed * 1103515245L + 12345L) and 0x7FFFFFFFL
                    grid[r][c] = ((seed shr 16) and 1L) == 1L
                }
            }
        }
        grid
    }

    Canvas(modifier = modifier) {
        val cell = size.minDimension / matrixSize
        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (modules[r][c]) {
                    drawRoundRect(
                        color = darkColor,
                        topLeft = Offset(c * cell + cell * 0.08f, r * cell + cell * 0.08f),
                        size = Size(cell * 0.84f, cell * 0.84f),
                        cornerRadius = CornerRadius(cell * 0.22f, cell * 0.22f)
                    )
                }
            }
        }
        // Center Bear Gold Seal
        val centerStart = 8.4f * cell
        val centerSize = 4.2f * cell
        drawRoundRect(
            color = goldAccent,
            topLeft = Offset(centerStart, centerStart),
            size = Size(centerSize, centerSize),
            cornerRadius = CornerRadius(cell * 0.8f, cell * 0.8f)
        )
        drawCircle(
            color = Color(0xFFFFF8EE),
            radius = cell * 1.1f,
            center = Offset(size.width / 2f, size.height / 2f)
        )
        drawCircle(
            color = darkColor,
            radius = cell * 0.55f,
            center = Offset(size.width / 2f, size.height / 2f)
        )
    }
}

@Composable
private fun AccountQrBottomSheet(
    account: BearAccount,
    onCopyAccountNumber: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "QR Rekening Bear",
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onSurface
            )
            Text(
                text = "${account.fullName} (@${account.username})",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )

            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = Color(0xFFFFF8EE),
                border = BorderStroke(2.dp, colorScheme.secondary),
                shadowElevation = 6.dp,
                modifier = Modifier.size(224.dp)
            ) {
                BearAccountQrCanvas(
                    payload = account.accountNumber,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                )
            }

            Surface(
                shape = CircleShape,
                color = colorScheme.primaryContainer.copy(alpha = 0.6f)
            ) {
                Text(
                    text = account.accountNumber,
                    style = BearNumericStyles.accountNumberMono,
                    color = colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            Button(
                onClick = { onCopyAccountNumber(account.accountNumber) },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                BearKitIcon(
                    asset = BearAsset.COPY_CARD,
                    contentDescription = null,
                    size = 24.dp,
                    shape = CircleShape
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = "Salin Nomor Rekening", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun EditFullNameBottomSheet(
    state: AccountUiState,
    onNameChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme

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
                BearKitIcon2(
                    asset = BearAsset2.EDIT_PROFILE,
                    contentDescription = null,
                    size = 42.dp,
                    shape = RoundedCornerShape(12.dp)
                )
                Text(
                    text = "Edit Nama Lengkap",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onSurface
                )
            }

            OutlinedTextField(
                value = state.editNameInput,
                onValueChange = onNameChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_edit_name_input"),
                label = { Text("Nama Lengkap Baru") },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Badge, contentDescription = null)
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() })
            )

            if (!state.editNameError.isNullOrBlank()) {
                Text(
                    text = state.editNameError,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.error
                )
            }

            Button(
                onClick = onSubmit,
                enabled = !state.isUpdatingName && state.editNameInput.trim().length >= 2,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("account_edit_name_submit")
            ) {
                if (state.isUpdatingName) {
                    LoadingIndicator(modifier = Modifier.size(26.dp), color = colorScheme.onPrimary)
                } else {
                    Text(text = "Simpan Perubahan", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ChangePinBottomSheet(
    state: AccountUiState,
    onCurrentPinChanged: (String) -> Unit,
    onNewPinChanged: (String) -> Unit,
    onConfirmNewPinChanged: (String) -> Unit,
    onTogglePinVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val visualTransform = if (state.isPinVisible) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BearKitIcon2(
                    asset = BearAsset2.CHANGE_PIN,
                    contentDescription = null,
                    size = 42.dp,
                    shape = RoundedCornerShape(12.dp)
                )
                Column {
                    Text(
                        text = "Ganti PIN 6 Digit",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "PIN lama diverifikasi langsung di server Supabase",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = state.currentPinInput,
                onValueChange = onCurrentPinChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_current_pin_input"),
                label = { Text("PIN Lama (6 Digit)") },
                visualTransformation = visualTransform,
                trailingIcon = {
                    IconButton(onClick = onTogglePinVisibility) {
                        Icon(
                            imageVector = if (state.isPinVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = "Intip PIN"
                        )
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Next
                )
            )

            OutlinedTextField(
                value = state.newPinInput,
                onValueChange = onNewPinChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_new_pin_input"),
                label = { Text("PIN Baru (6 Digit)") },
                visualTransformation = visualTransform,
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Next
                )
            )

            OutlinedTextField(
                value = state.confirmNewPinInput,
                onValueChange = onConfirmNewPinChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_confirm_pin_input"),
                label = { Text("Konfirmasi PIN Baru") },
                visualTransformation = visualTransform,
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() })
            )

            if (!state.changePinError.isNullOrBlank()) {
                Text(
                    text = state.changePinError,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.error
                )
            }

            Button(
                onClick = onSubmit,
                enabled = !state.isUpdatingPin &&
                    state.currentPinInput.length == 6 &&
                    state.newPinInput.length == 6 &&
                    state.confirmNewPinInput.length == 6,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("account_change_pin_submit")
            ) {
                if (state.isUpdatingPin) {
                    LoadingIndicator(modifier = Modifier.size(26.dp), color = colorScheme.onPrimary)
                } else {
                    Text(text = "Perbarui PIN", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AccountHelpBottomSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BearKitIcon2(
                    asset = BearAsset2.HELP_SUPPORT,
                    contentDescription = null,
                    size = 46.dp,
                    shape = CircleShape
                )
                Column {
                    Text(
                        text = "Pusat Bantuan Bear",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "E-Banking Bear • Suplai Terkunci 4.000 Bear",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "• Ketuk Kartu Virtual Bear untuk membalik kartu dan menampilkan QR Rekening.\n" +
                    "• Ketuk setiap item di Mutasi Transaksi untuk membuka Bukti Transfer resmi yang dapat diperbesar & dibagikan sebagai gambar PNG.\n" +
                    "• Seluruh saldo, transfer atomik, edit nama, dan ganti PIN tersimpan aman secara real-time di Supabase.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private val previewAccountDashboardState = DashboardUiState(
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
            amount = 100.0,
            rateIdrAtTx = 625.0,
            note = "Bonus awal",
            createdAt = "2026-12-13T12:30:00Z"
        ),
        BearTransaction(
            id = "tx-2",
            senderAccount = "BR-8421-9042",
            receiverAccount = "BR-5566-7788",
            amount = 35.0,
            rateIdrAtTx = 620.0,
            note = "Kopi susu",
            createdAt = "2026-12-12T18:10:00Z"
        )
    )
)

@Preview(name = "Account Light", showBackground = true)
@Composable
private fun AccountScreenLightPreview() {
    EBankingBearTheme(darkTheme = false) {
        AccountScreenContent(
            dashboardState = previewAccountDashboardState,
            accountState = AccountUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            bottomBar = {},
            onCopyAccountNumber = {},
            onOpenEditName = {},
            onDismissEditName = {},
            onEditNameChanged = {},
            onSubmitEditName = {},
            onOpenChangePin = {},
            onDismissChangePin = {},
            onCurrentPinChanged = {},
            onNewPinChanged = {},
            onConfirmNewPinChanged = {},
            onTogglePinVisibility = {},
            onSubmitChangePin = {},
            onLogout = {}
        )
    }
}

@Preview(name = "Account Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountScreenDarkPreview() {
    EBankingBearTheme(darkTheme = true) {
        AccountScreenContent(
            dashboardState = previewAccountDashboardState,
            accountState = AccountUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            bottomBar = {},
            onCopyAccountNumber = {},
            onOpenEditName = {},
            onDismissEditName = {},
            onEditNameChanged = {},
            onSubmitEditName = {},
            onOpenChangePin = {},
            onDismissChangePin = {},
            onCurrentPinChanged = {},
            onNewPinChanged = {},
            onConfirmNewPinChanged = {},
            onTogglePinVisibility = {},
            onSubmitChangePin = {},
            onLogout = {}
        )
    }
}
