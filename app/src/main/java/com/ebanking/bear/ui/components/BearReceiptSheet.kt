// File: app/src/main/java/com/ebanking/bear/ui/components/BearReceiptSheet.kt
@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ebanking.bear.data.model.TransferReceipt
import com.ebanking.bear.ui.theme.BearNumericStyles
import com.ebanking.bear.ui.theme.BearTheme
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.ebanking.bear.util.CurrencyFormatter
import com.ebanking.bear.util.ReceiptImageSharer

@Composable
fun BearReceiptDialog(
    receipt: TransferReceipt,
    primaryButtonLabel: String,
    onCopyIdFeedback: (String) -> Unit,
    onShareError: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isFullScreenZoom by rememberSaveable { mutableStateOf(false) }

    val handleCopyId: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ID Transaksi Bear", receipt.referenceId))
        onCopyIdFeedback("ID Transaksi ${receipt.referenceId} disalin")
    }

    val handleShareImage: () -> Unit = {
        ReceiptImageSharer.shareReceiptImage(context, receipt).onFailure { err ->
            onShareError(err.message ?: "Gagal membagikan gambar struk.")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.62f))
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
                    .clickable(enabled = false, onClick = {}),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OfficialReceiptCard(
                    receipt = receipt,
                    isZoomedHintVisible = true,
                    onCardClick = { isFullScreenZoom = true },
                    onCopyIdClick = handleCopyId
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = { isFullScreenZoom = true },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("receipt_zoom_button")
                    ) {
                        BearKitIcon2(
                            asset = BearAsset2.ZOOM_RECEIPT,
                            contentDescription = null,
                            size = 24.dp,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Perbesar",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = handleShareImage,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("receipt_share_button")
                    ) {
                        BearKitIcon2(
                            asset = BearAsset2.SHARE_RECEIPT,
                            contentDescription = null,
                            size = 24.dp,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Bagikan",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("transfer_receipt_done_button")
                ) {
                    Text(
                        text = primaryButtonLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }

    if (isFullScreenZoom) {
        FullScreenZoomableReceiptDialog(
            receipt = receipt,
            onCopyIdClick = handleCopyId,
            onShareClick = handleShareImage,
            onDismiss = { isFullScreenZoom = false }
        )
    }
}

@Composable
fun OfficialReceiptCard(
    receipt: TransferReceipt,
    isZoomedHintVisible: Boolean,
    onCardClick: (() -> Unit)?,
    onCopyIdClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = BearTheme.extendedColors

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onCardClick != null) {
                    Modifier.clickable(onClick = onCardClick)
                } else {
                    Modifier
                }
            )
            .testTag("transfer_receipt_dialog"),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    BearKitIcon(
                        asset = BearAsset.RECEIPT_STRUK,
                        contentDescription = null,
                        size = 36.dp,
                        shape = RoundedCornerShape(10.dp)
                    )
                    Column {
                        Text(
                            text = "E-BANKING BEAR",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bukti Transaksi Resmi",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface
                        )
                    }
                }

                BearKitIcon2(
                    asset = BearAsset2.STAMP_SUCCESS,
                    contentDescription = "Stempel Berhasil",
                    size = 44.dp,
                    shape = CircleShape
                )
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (receipt.isIncoming) {
                    extended.incomingContainer.copy(alpha = 0.65f)
                } else {
                    colorScheme.primaryContainer.copy(alpha = 0.5f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = when {
                            receipt.isIncoming -> "DANA MASUK BERHASIL"
                            receipt.txType.equals("MERCHANT_PAY", ignoreCase = true) ->
                                "PEMBAYARAN BEARPAY BERHASIL"
                            else -> "TRANSFER BERHASIL"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (receipt.isIncoming) extended.incomingAmount else colorScheme.primary
                    )
                    BearAmountText(
                        amount = receipt.amountBear,
                        signed = true,
                        isIncoming = receipt.isIncoming,
                        style = BearNumericStyles.balancePrimary,
                        color = if (receipt.isIncoming) extended.incomingAmount else colorScheme.primary,
                        iconSize = 32.dp,
                        iconSpacing = 5.dp
                    )
                    Text(
                        text = "Ekuivalen ${CurrencyFormatter.formatIdr(receipt.amountIdr)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Surface(
                onClick = onCopyIdClick,
                shape = MaterialTheme.shapes.medium,
                color = colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("receipt_copy_id_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ID Transaksi (ketuk untuk salin)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = receipt.referenceId,
                            style = BearNumericStyles.accountNumberMono,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Salin ID Transaksi",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                ReceiptDetailLine(
                    icon = {
                        BearKitIcon2(
                            asset = BearAsset2.TX_CALENDAR,
                            contentDescription = null,
                            size = 20.dp,
                            shape = RoundedCornerShape(6.dp)
                        )
                    },
                    label = "Waktu",
                    value = receipt.timestampDisplay
                )
                ReceiptDetailLine(label = "Pengirim", value = receipt.senderAccount)
                ReceiptDetailLine(label = "Penerima", value = receipt.receiverName)
                ReceiptDetailLine(label = "Rek. Tujuan", value = receipt.receiverAccount)
                ReceiptDetailLine(
                    label = "Kurs Transaksi",
                    valueContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "1",
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            BearCurrencyIcon(size = 15.dp, contentDescription = null)
                            Text(
                                text = "= ${CurrencyFormatter.formatIdr(receipt.rateIdrAtTx)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )
                ReceiptDetailLine(
                    icon = {
                        BearKitIcon2(
                            asset = BearAsset2.TX_NOTE,
                            contentDescription = null,
                            size = 20.dp,
                            shape = RoundedCornerShape(6.dp)
                        )
                    },
                    label = "Catatan",
                    value = receipt.note
                )

                receipt.newBalance?.let { updatedBalance ->
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ReceiptDetailLine(
                        label = "Sisa Saldo Bear",
                        valueContent = {
                            BearAmountText(
                                amount = updatedBalance,
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                iconSize = 18.dp,
                                iconSpacing = 4.dp
                            )
                        }
                    )
                }
            }

            if (isZoomedHintVisible) {
                Text(
                    text = "Ketuk kartu struk untuk memperbesar layar penuh",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FullScreenZoomableReceiptDialog(
    receipt: TransferReceipt,
    onCopyIdClick: () -> Unit,
    onShareClick: () -> Unit,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val colorScheme = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.scrim.copy(alpha = 0.92f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 2.8f)
                        scale = nextScale
                        offset = if (nextScale > 1.02f) {
                            Offset(
                                x = (offset.x + pan.x).coerceIn(-360f, 360f),
                                y = (offset.y + pan.y).coerceIn(-480f, 480f)
                            )
                        } else {
                            Offset.Zero
                        }
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "Cubit untuk zoom • ${(scale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = onShareClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        BearKitIcon2(
                            asset = BearAsset2.SHARE_RECEIPT,
                            contentDescription = "Bagikan struk",
                            size = 28.dp,
                            shape = CircleShape
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("receipt_fullscreen_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup tampilan penuh"
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 72.dp),
                contentAlignment = Alignment.Center
            ) {
                OfficialReceiptCard(
                    receipt = receipt,
                    isZoomedHintVisible = false,
                    onCardClick = null,
                    onCopyIdClick = onCopyIdClick,
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }
        }
    }
}

@Composable
private fun ReceiptDetailLine(
    label: String,
    value: String? = null,
    highlight: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    valueContent: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon?.invoke()
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )
        }
        if (valueContent != null) {
            Box(modifier = Modifier.padding(start = 12.dp)) {
                valueContent()
            }
        } else {
            Text(
                text = value.orEmpty(),
                style = if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                color = if (highlight) colorScheme.primary else colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

private val previewReceipt = TransferReceipt(
    referenceId = "BRX-9F42A81C",
    timestampDisplay = "13 Des 2026, 21:15",
    senderAccount = "BR-8421-9042",
    receiverAccount = "BR-5510-7721",
    receiverName = "Dimas Madu",
    amountBear = 50.0,
    rateIdrAtTx = 625.0,
    amountIdr = 31250.0,
    note = "Traktir es kopi beruang",
    newBalance = 100.0,
    isIncoming = false
)

@Preview(name = "Receipt Card Light", showBackground = true)
@Composable
private fun OfficialReceiptCardLightPreview() {
    EBankingBearTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.padding(16.dp)) {
            OfficialReceiptCard(
                receipt = previewReceipt,
                isZoomedHintVisible = true,
                onCardClick = {},
                onCopyIdClick = {}
            )
        }
    }
}

@Preview(name = "Receipt Card Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OfficialReceiptCardDarkPreview() {
    EBankingBearTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.padding(16.dp)) {
            OfficialReceiptCard(
                receipt = previewReceipt.copy(isIncoming = true),
                isZoomedHintVisible = true,
                onCardClick = {},
                onCopyIdClick = {}
            )
        }
    }
}
