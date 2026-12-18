package com.vihaan.portfolio.core.qr

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.vihaan.portfolio.data.PortfolioConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class QrGeneratorJvmTest {

    @Test
    fun everyQrCatalogueEntryEncodesAndDecodesAccurately() {
        val writer = QRCodeWriter()
        val reader = QRCodeReader()
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2
        )

        PortfolioConfig.data.qrEntries.forEach { entry ->
            val matrix = writer.encode(entry.destinationUrl, BarcodeFormat.QR_CODE, 512, 512, hints)
            val decoded = reader.decode(BinaryBitmap(HybridBinarizer(BitMatrixLuminanceSource(matrix))))
            assertEquals(
                "Decoded QR mismatch for ${entry.id}",
                entry.destinationUrl,
                decoded.text
            )
        }
    }

    private class BitMatrixLuminanceSource(private val matrix: BitMatrix) :
        LuminanceSource(matrix.width, matrix.height) {

        override fun getRow(y: Int, row: ByteArray?): ByteArray {
            val out = if (row == null || row.size < width) ByteArray(width) else row
            for (x in 0 until width) {
                out[x] = if (matrix.get(x, y)) 0 else 255.toByte()
            }
            return out
        }

        override fun getMatrix(): ByteArray {
            val out = ByteArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    out[offset + x] = if (matrix.get(x, y)) 0 else 255.toByte()
                }
            }
            return out
        }
    }
}
