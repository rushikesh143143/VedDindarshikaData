package com.marathi.vedcalendar.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppShareHelper {

    /**
     * व्हॉट्सॲपवर डायरेक्ट शेअर करा (Standard Share to WhatsApp / Chooser fallback)
     */
    fun shareTextToWhatsApp(context: Context, shareText: String, chooserTitle: String = "शेअर करा") {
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

            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            android.util.Log.e("WhatsAppShare", "Failed to share text to WhatsApp", e)
            Toast.makeText(context, "शेअर करताना त्रुटी आली!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * सेव्ह न केलेल्या नंबरवर थेट व्हॉट्सॲप मेसेज पाठवा
     */
    fun shareTextToUnsavedNumber(context: Context, mobileNumber: String, shareText: String) {
        val cleanDigits = mobileNumber.replace(Regex("[^0-9]"), "")
        if (cleanDigits.isEmpty()) {
            Toast.makeText(context, "कृपया योग्य मोबाईल नंबर टाका!", Toast.LENGTH_SHORT).show()
            return
        }

        val formattedNumber = when {
            cleanDigits.length == 10 -> "91$cleanDigits"
            cleanDigits.startsWith("91") && cleanDigits.length == 12 -> cleanDigits
            else -> "91$cleanDigits"
        }

        val jid = "$formattedNumber@s.whatsapp.net"

        try {
            val pm = context.packageManager
            val hasNormalWa = try { pm.getPackageInfo("com.whatsapp", 0); true } catch (_: Exception) { false }
            val hasBusinessWa = try { pm.getPackageInfo("com.whatsapp.w4b", 0); true } catch (_: Exception) { false }

            val targetPackage = when {
                hasNormalWa -> "com.whatsapp"
                hasBusinessWa -> "com.whatsapp.w4b"
                else -> null
            }

            if (targetPackage != null) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    putExtra("jid", jid)
                    setPackage(targetPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } else {
                // व्हॉट्सॲप इन्स्टॉल नसल्यास वेब युआरएल द्वारे फॉलबॅक
                val url = "https://api.whatsapp.com/send?phone=$formattedNumber&text=${Uri.encode(shareText)}"
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            }
        } catch (e: Exception) {
            android.util.Log.e("WhatsAppShare", "Failed to share to unsaved number", e)
            // फॉलबॅक व्हॉट्सॲप वेब डायरेक्ट लिंक
            try {
                val url = "https://api.whatsapp.com/send?phone=$formattedNumber&text=${Uri.encode(shareText)}"
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            } catch (ex: Exception) {
                Toast.makeText(context, "व्हॉट्सॲप उघडता आले नाही!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
