// File: app/src/main/java/com/ebanking/bear/util/ReceiptImageSharer.kt
package com.ebanking.bear.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.ebanking.bear.data.model.TransferReceipt
import java.io.File
import java.io.FileOutputStream

object ReceiptImageSharer {

    fun shareReceiptImage(context: Context, receipt: TransferReceipt): Result<Unit> {
        return runCatching {
            val bitmap = renderReceiptBitmap(receipt)
            val receiptsDir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val safeRef = receipt.referenceId.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(receiptsDir, "struk_bear_${safeRef}.png")

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Bukti Transfer E-Banking Bear - ${receipt.referenceId}"
                )
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Bukti Transaksi E-Banking Bear\n" +
                        "ID: ${receipt.referenceId}\n" +
                        "Nominal: ${CurrencyFormatter.formatBear(receipt.amountBear)} " +
                        "(${CurrencyFormatter.formatIdr(receipt.amountIdr)})\n" +
                        "Tujuan: ${receipt.receiverName} (${receipt.receiverAccount})"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Bagikan Bukti Transfer Bear").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    private fun renderReceiptBitmap(receipt: TransferReceipt): Bitmap {
        val width = 1080
        val height = 1520
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Warm Cream background
        canvas.drawColor(Color.parseColor("#FFF8EF"))

        // Espresso header card
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), 440f,
                Color.parseColor("#3E2216"),
                Color.parseColor("#1D100B"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, 460f), 44f, 44f, headerPaint)

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4B852")
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("E-BANKING BEAR", width / 2f, 136f, goldPaint)

        val statusBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E7A4C")
        }
        canvas.drawRoundRect(RectF(width / 2f - 220f, 168f, width / 2f + 220f, 232f), 32f, 32f, statusBadgePaint)

        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("TRANSAKSI BERHASIL", width / 2f, 211f, badgeTextPaint)

        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF8EF")
            textSize = 86f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            CurrencyFormatter.formatBear(receipt.amountBear),
            width / 2f,
            344f,
            amountPaint
        )

        val idrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4B852")
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Ekuivalen ${CurrencyFormatter.formatIdr(receipt.amountIdr)}",
            width / 2f,
            408f,
            idrPaint
        )

        // Receipt details white surface card
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E3D3C3")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val detailCard = RectF(48f, 496f, width - 48f, 1340f)
        canvas.drawRoundRect(detailCard, 40f, 40f, cardPaint)
        canvas.drawRoundRect(detailCard, 40f, 40f, cardBorderPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D5B50")
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.LEFT
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#221A15")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EFE4D8")
            strokeWidth = 2f
        }

        val rows = listOf(
            "ID Transaksi" to receipt.referenceId,
            "Waktu" to receipt.timestampDisplay,
            "Pengirim" to receipt.senderAccount,
            "Penerima" to receipt.receiverName.take(26),
            "Rekening Tujuan" to receipt.receiverAccount,
            "Kurs Transaksi" to "1 Bear = ${CurrencyFormatter.formatIdr(receipt.rateIdrAtTx)}",
            "Catatan" to receipt.note.ifBlank { "-" }.take(28),
            "Status" to if (receipt.isIncoming) "Dana Masuk" else "Dana Keluar"
        )

        var y = 592f
        rows.forEachIndexed { index, (label, value) ->
            canvas.drawText(label, 96f, y, labelPaint)
            canvas.drawText(value, width - 96f, y, valuePaint)
            if (index < rows.lastIndex) {
                canvas.drawLine(96f, y + 36f, width - 96f, y + 36f, dividerPaint)
            }
            y += 92f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7D6B60")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Bukti transaksi resmi dari Bank Sentral Bear • Suplai Terkunci 4.000 Bear",
            width / 2f,
            1428f,
            footerPaint
        )

        return bitmap
    }
}
