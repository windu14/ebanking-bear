// File: app/src/main/java/com/ebanking/bear/ui/components/BearSpriteKit.kt
@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.components

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ebanking.bear.ui.theme.BearTheme
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.example.R
import kotlin.math.roundToInt

private const val SPRITE_GRID_COLUMNS = 4
private const val SPRITE_GRID_ROWS = 4

enum class BearAsset(val col: Int, val row: Int) {
    // Row 0
    BEAR_AVATAR(0, 0),
    BEAR_PRIORITY(1, 0),
    EYE_BALANCE(2, 0),
    COPY_CARD(3, 0),

    // Row 1
    TRANSFER_SEND(0, 1),
    REFRESH_RATE(1, 1),
    CENTRAL_BANK(2, 1),
    LOGOUT(3, 1),

    // Row 2
    LIVE_CHART(0, 2),
    TX_INCOMING(1, 2),
    TX_OUTGOING(2, 2),
    VAULT_SAFE(3, 2),

    // Row 3
    PIN_LOCK(0, 3),
    VERIFIED_BADGE(1, 3),
    RECEIPT_STRUK(2, 3),
    WELCOME_GIFT(3, 3)
}

enum class BearAsset2(val col: Int, val row: Int) {
    // Row 0
    NAV_HOME(0, 0),
    NAV_ACCOUNT(1, 0),
    VIRTUAL_CARD(2, 0),
    QR_CODE(3, 0),

    // Row 1
    EDIT_PROFILE(0, 1),
    CHANGE_PIN(1, 1),
    SETTINGS(2, 1),
    SAVED_CONTACTS(3, 1),

    // Row 2
    FILTER_TX(0, 2),
    SHARE_RECEIPT(1, 2),
    SAVE_RECEIPT(2, 2),
    STAMP_SUCCESS(3, 2),

    // Row 3
    TX_CALENDAR(0, 3),
    TX_NOTE(1, 3),
    HELP_SUPPORT(2, 3),
    ZOOM_RECEIPT(3, 3)
}

@Composable
fun BearKitIcon(
    asset: BearAsset,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    shape: Shape = RoundedCornerShape(12.dp),
    cropInsetFraction: Float = 0.08f,
    @DrawableRes spriteRes: Int = R.drawable.bear_element_kit
) {
    BearSpriteCellCanvas(
        assetCol = asset.col,
        assetRow = asset.row,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        shape = shape,
        cropInsetFraction = cropInsetFraction,
        spriteRes = spriteRes
    )
}

@Composable
fun BearKitIcon2(
    asset: BearAsset2,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    shape: Shape = RoundedCornerShape(12.dp),
    cropInsetFraction: Float = 0.08f,
    @DrawableRes spriteRes: Int = R.drawable.bear_element_kit_2
) {
    BearSpriteCellCanvas(
        assetCol = asset.col,
        assetRow = asset.row,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        shape = shape,
        cropInsetFraction = cropInsetFraction,
        spriteRes = spriteRes
    )
}

@Composable
private fun BearSpriteCellCanvas(
    assetCol: Int,
    assetRow: Int,
    contentDescription: String?,
    modifier: Modifier,
    size: Dp,
    shape: Shape,
    cropInsetFraction: Float,
    @DrawableRes spriteRes: Int
) {
    val bitmap = ImageBitmap.imageResource(id = spriteRes)

    // Aspect-ratio safe 1:1 square slicing prevents stretching on 16:9 or non-square sprite sheets
    val slice = remember(bitmap, assetCol, assetRow, cropInsetFraction) {
        val cellW = (bitmap.width / SPRITE_GRID_COLUMNS).coerceAtLeast(1)
        val cellH = (bitmap.height / SPRITE_GRID_ROWS).coerceAtLeast(1)
        val clampedInset = cropInsetFraction.coerceIn(0f, 0.35f)
        val squareSide = minOf(cellW, cellH)
        val inset = (squareSide * clampedInset).toInt()
        val cropSide = (squareSide - inset * 2).coerceAtLeast(1)
        val srcX = (assetCol * cellW + (cellW - cropSide) / 2)
            .coerceIn(0, (bitmap.width - cropSide).coerceAtLeast(0))
        val srcY = (assetRow * cellH + (cellH - cropSide) / 2)
            .coerceIn(0, (bitmap.height - cropSide).coerceAtLeast(0))

        SpriteSliceRect(
            offset = IntOffset(srcX, srcY),
            size = IntSize(cropSide, cropSide)
        )
    }

    val accessibilityModifier = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            this.role = Role.Image
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(accessibilityModifier)
    ) {
        val dstWidth = this.size.width.roundToInt().coerceAtLeast(1)
        val dstHeight = this.size.height.roundToInt().coerceAtLeast(1)

        drawImage(
            image = bitmap,
            srcOffset = slice.offset,
            srcSize = slice.size,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(dstWidth, dstHeight),
            filterQuality = FilterQuality.High
        )
    }
}

@Composable
fun BearVirtualCardBackdrop(
    modifier: Modifier = Modifier,
    imageAlpha: Float = 0.78f
) {
    val extended = BearTheme.extendedColors
    val context = LocalContext.current
    val optionalCardBgId = remember(context) {
        context.resources.getIdentifier("bear_card_bg", "drawable", context.packageName)
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(extended.debitCardStart, extended.debitCardEnd)
            )
        )
    ) {
        if (optionalCardBgId != 0) {
            Image(
                painter = painterResource(id = optionalCardBgId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = imageAlpha,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                extended.debitCardEnd.copy(alpha = 0.72f),
                                extended.debitCardStart.copy(alpha = 0.32f),
                                extended.debitCardEnd.copy(alpha = 0.28f)
                            )
                        )
                    )
            )
        } else {
            val goldStroke = extended.debitCardGold.copy(alpha = 0.22f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (wave in 0..5) {
                    val offsetY = size.height * (0.18f + wave * 0.14f)
                    val path = Path().apply {
                        moveTo(0f, offsetY)
                        cubicTo(
                            size.width * 0.30f,
                            offsetY - 38f + wave * 8f,
                            size.width * 0.65f,
                            offsetY + 42f - wave * 6f,
                            size.width,
                            offsetY - 12f
                        )
                    }
                    drawPath(
                        path = path,
                        color = goldStroke,
                        style = Stroke(width = 1.6f)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            extended.debitCardGold.copy(alpha = 0.18f),
                            extended.debitCardEnd.copy(alpha = 0f)
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.22f),
                        radius = size.maxDimension * 0.5f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.22f),
                    radius = size.maxDimension * 0.5f
                )
            }
        }
    }
}

private data class SpriteSliceRect(
    val offset: IntOffset,
    val size: IntSize
)

@Composable
private fun BearSpriteKit1Gallery() {
    val colorScheme = MaterialTheme.colorScheme
    val rows = remember { BearAsset.entries.chunked(4) }

    Surface(color = colorScheme.background, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Bear Element Kit #1 (4×4 Anti-Stretch)",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onBackground
            )
            rows.forEach { rowAssets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowAssets.forEach { asset ->
                        SpritePreviewTile(
                            label = asset.name.replace('_', ' '),
                            modifier = Modifier.weight(1f)
                        ) {
                            BearKitIcon(
                                asset = asset,
                                contentDescription = asset.name,
                                size = 42.dp,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BearSpriteKit2Gallery() {
    val colorScheme = MaterialTheme.colorScheme
    val rows = remember { BearAsset2.entries.chunked(4) }

    Surface(color = colorScheme.background, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Bear Element Kit #2 (4×4 Anti-Stretch)",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onBackground
            )
            rows.forEach { rowAssets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowAssets.forEach { asset ->
                        SpritePreviewTile(
                            label = asset.name.replace('_', ' '),
                            modifier = Modifier.weight(1f)
                        ) {
                            BearKitIcon2(
                                asset = asset,
                                contentDescription = asset.name,
                                size = 42.dp,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpritePreviewTile(
    label: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "BearSpriteKit #1 Light", showBackground = true)
@Composable
private fun BearSpriteKit1LightPreview() {
    EBankingBearTheme(darkTheme = false) { BearSpriteKit1Gallery() }
}

@Preview(name = "BearSpriteKit #1 Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BearSpriteKit1DarkPreview() {
    EBankingBearTheme(darkTheme = true) { BearSpriteKit1Gallery() }
}

@Preview(name = "BearSpriteKit #2 Light", showBackground = true)
@Composable
private fun BearSpriteKit2LightPreview() {
    EBankingBearTheme(darkTheme = false) { BearSpriteKit2Gallery() }
}

@Preview(name = "BearSpriteKit #2 Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BearSpriteKit2DarkPreview() {
    EBankingBearTheme(darkTheme = true) { BearSpriteKit2Gallery() }
}
