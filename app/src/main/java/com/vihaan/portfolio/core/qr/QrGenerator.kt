package com.vihaan.portfolio.core.qr

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.vihaan.portfolio.data.models.QrEntry

/**
 * Generates high-contrast local QR bitmaps using ZXing and decodes QR bitmaps for verification.
 */
object QrGenerator {

    /**
     * Generates a scannable black-on-white QR [Bitmap] for [content] at [sizePx] x [sizePx].
     */
    fun generateQrBitmap(content: String, sizePx: Int = 1024): Bitmap {
        require(content.isNotBlank()) { "QR content must not be blank" }
        require(sizePx >= 128) { "QR size must be at least 128px" }

        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2
        )

        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)

        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                pixels[rowOffset + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
            }
        }

        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    /**
     * Renders a clean, high-contrast shareable card image containing the QR code, title, and category
     * without any overlays obstructing the QR quiet zone.
     */
    fun createShareableCardBitmap(entry: QrEntry, qrSizePx: Int = 900): Bitmap {
        val qrBitmap = generateQrBitmap(entry.destinationUrl, qrSizePx)
        val width = 1080
        val height = 1320
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)

        val categoryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5B21B6")
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#06060A")
            textSize = 52f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5563")
            textSize = 32f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6B7280")
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(entry.category.displayTitle.uppercase(), width / 2f, 96f, categoryPaint)
        canvas.drawText(entry.displayName, width / 2f, 162f, titlePaint)
        canvas.drawText(entry.subtitle, width / 2f, 212f, subtitlePaint)

        val qrLeft = (width - qrBitmap.width) / 2f
        val qrTop = 260f
        canvas.drawBitmap(qrBitmap, qrLeft, qrTop, null)

        canvas.drawText("Vihaan Shah · Scan to open", width / 2f, 1245f, footerPaint)
        return out
    }

    /**
     * Decodes a QR [Bitmap] back into its raw string payload, or returns null if unreadable.
     */
    fun decodeQrBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val source = RGBLuminanceSource(width, height, pixels)
        val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
        return try {
            QRCodeReader().decode(binaryBitmap).text
        } catch (_: Exception) {
            null
        }
    }
}
