package com.marathi.vedcalendar.util

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

object CustomToast {

    /**
     * हिरव्या रंगाचा फॅन्सी सक्सेस टोस्ट (Fancy Green Success Toast)
     */
    fun showSuccess(context: Context, message: String) {
        try {
            val toast = Toast(context.applicationContext)

            // गोल कोपरे असणारा हिरवा बॅकग्राउंड (Rounded Pill Shape Background)
            val bgDrawable = GradientDrawable().apply {
                setColor(AndroidColor.parseColor("#15803D")) // Deep Emerald Green
                cornerRadius = 50f
            }

            // कंटेनर लेआउट (Container Layout)
            val container = LinearLayout(context.applicationContext).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(44, 26, 44, 26)
                background = bgDrawable
                elevation = 12f
            }

            // टेक्स्ट आणि सेस आयकॉन (Success Text)
            val textView = TextView(context.applicationContext).apply {
                text = "✅  $message"
                setTextColor(AndroidColor.WHITE)
                textSize = 14.5f
                setPadding(0, 0, 0, 0)
            }

            container.addView(textView)

            toast.view = container
            toast.duration = Toast.LENGTH_SHORT
            toast.setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, 160)
            toast.show()
        } catch (e: Exception) {
            // फॉलबॅक स्टँडर्ड टोस्ट
            Toast.makeText(context, "✅ $message", Toast.LENGTH_SHORT).show()
        }
    }
}
