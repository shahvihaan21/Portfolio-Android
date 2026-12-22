package com.vihaan.portfolio.utils

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Safely opens validated external HTTPS, mailto, and tel destinations using native Android intents.
 */
object IntentLauncher {

    fun openExternalUrl(context: Context, rawUrl: String): Boolean {
        if (!UrlValidator.isValidDestination(rawUrl)) {
            Toast.makeText(context, "Invalid destination link", Toast.LENGTH_SHORT).show()
            return false
        }

        val uri = Uri.parse(rawUrl.trim())
        val intent = when (uri.scheme?.lowercase()) {
            "mailto" -> Intent(Intent.ACTION_SENDTO, uri)
            "tel" -> Intent(Intent.ACTION_DIAL, uri)
            else -> Intent(Intent.ACTION_VIEW, uri).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
            }
        }

        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No app available to open this link", Toast.LENGTH_SHORT).show()
            false
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun shareText(context: Context, subject: String, message: String): Boolean {
        return try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share portfolio"))
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No app available to share this portfolio", Toast.LENGTH_SHORT).show()
            false
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to share portfolio", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String): Boolean {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        return true
    }
}
