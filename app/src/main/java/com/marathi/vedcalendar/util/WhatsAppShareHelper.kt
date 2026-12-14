package com.marathi.vedcalendar.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.marathi.vedcalendar.R

object WhatsAppShareHelper {

    /**
     * व्हॉट्सॲपवर डायरेक्ट शेअर करा (Standard Share to WhatsApp / Chooser fallback)
     */
    fun shareTextToWhatsApp(context: Context, shareText: String, chooserTitle: String? = null) {
        val lCtx = LanguageManager.wrapContext(context)
        val title = chooserTitle?.takeIf { it.isNotBlank() } ?: lCtx.getString(R.string.whatsapp_chooser_default)
        try {
            val pm = context.packageManager
            val hasNormalWa = try { pm.getPackageInfo("com.whatsapp", 0); true } catch (_: Exception) { false }
            val hasBusinessWa = try { pm.getPackageInfo("com.whatsapp.w4b", 0); true } catch (_: Exception) { false }

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
                if (hasNormalWa) {
                    setPackage("com.whatsapp")
                } else if (hasBusinessWa) {
                    setPackage("com.whatsapp.w4b")
                }
            }

            val chooser = Intent.createChooser(intent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            android.util.Log.e("WhatsAppShare", "Failed to share text to WhatsApp", e)
            Toast.makeText(lCtx, lCtx.getString(R.string.whatsapp_share_error), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * सेव्ह न केलेल्या नंबरवर थेट व्हॉट्सॲप मेसेज पाठवा (Official WhatsApp Deep Link)
     */
    fun shareTextToUnsavedNumber(context: Context, mobileNumber: String, shareText: String) {
        val lCtx = LanguageManager.wrapContext(context)
        val cleanDigits = mobileNumber.replace(Regex("[^0-9]"), "")
        if (cleanDigits.length < 10) {
            Toast.makeText(lCtx, lCtx.getString(R.string.whatsapp_invalid_mobile), Toast.LENGTH_SHORT).show()
            return
        }

        val formattedNumber = when {
            cleanDigits.length == 10 -> "91$cleanDigits"
            cleanDigits.startsWith("91") && cleanDigits.length == 12 -> cleanDigits
            else -> cleanDigits
        }

        val url = "https://api.whatsapp.com/send?phone=$formattedNumber&text=${Uri.encode(shareText)}"

        try {
            val pm = context.packageManager
            val hasNormalWa = try { pm.getPackageInfo("com.whatsapp", 0); true } catch (_: Exception) { false }
            val hasBusinessWa = try { pm.getPackageInfo("com.whatsapp.w4b", 0); true } catch (_: Exception) { false }

            val targetPackage = when {
                hasNormalWa -> "com.whatsapp"
                hasBusinessWa -> "com.whatsapp.w4b"
                else -> null
            }

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                if (targetPackage != null) {
                    setPackage(targetPackage)
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            android.util.Log.e("WhatsAppShare", "Failed to share to unsaved number", e)
            try {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            } catch (ex: Exception) {
                Toast.makeText(lCtx, lCtx.getString(R.string.whatsapp_open_error), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
