package com.vihaan.portfolio.core.sharing

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.vihaan.portfolio.data.models.QrEntry
import java.io.File
import java.io.FileOutputStream

/**
 * Handles saving QR images via MediaStore and sharing them securely via FileProvider.
 */
object QrShareManager {

    fun saveQrToGallery(context: Context, bitmap: Bitmap, entry: QrEntry): Result<String> {
        val fileName = "vihaan_${entry.id}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/VihaanPortfolio"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return Result.failure(IllegalStateException("Unable to create MediaStore entry"))

        return try {
            resolver.openOutputStream(uri)?.use { stream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                    throw IllegalStateException("Failed to encode PNG")
                }
            } ?: throw IllegalStateException("Unable to open output stream")

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            Result.success(fileName)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            Result.failure(e)
        }
    }

    fun shareQrImage(context: Context, bitmap: Bitmap, entry: QrEntry): Result<Unit> {
        return try {
            val shareDir = File(context.cacheDir, "qr_share").apply { mkdirs() }
            val imageFile = File(shareDir, "${entry.id}.png")
            FileOutputStream(imageFile).use { stream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                    throw IllegalStateException("Failed to write shareable PNG")
                }
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "${entry.displayName} — ${entry.destinationUrl}"
                )
                putExtra(Intent.EXTRA_SUBJECT, "Vihaan Shah · ${entry.displayName}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Share ${entry.displayName} QR")
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
