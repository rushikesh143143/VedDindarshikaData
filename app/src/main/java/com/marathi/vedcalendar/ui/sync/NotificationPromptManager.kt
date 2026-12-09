package com.marathi.vedcalendar.ui.sync

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit

object NotificationPromptManager {
    private const val PREF_NAME = "notification_prompt_prefs"
    private const val KEY_LAST_DISMISSED_TIME = "last_dismissed_time"
    private const val FIVE_DAYS_IN_MILLIS = 5 * 24 * 60 * 60 * 1000L

    /**
     * तापासते की नोटिफिकेशन सध्या सिस्टीममध्ये बंद आहेत का आणि शेवटच्या वेळेनंतर ५ दिवस पूर्ण झाले आहेत का.
     */
    fun shouldShowPrompt(context: Context): Boolean {
        val isEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (isEnabled) {
            return false // जर नोटिफिकेशन ऑन असतील तर डायलॉग दाखवायचा नाही
        }

        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val lastDismissed = prefs.getLong(KEY_LAST_DISMISSED_TIME, 0L)
        if (lastDismissed == 0L) {
            return true // पहिल्यांदा ॲप उघडल्यावर विचारणे
        }

        val currentTime = System.currentTimeMillis()
        return (currentTime - lastDismissed) >= FIVE_DAYS_IN_MILLIS
    }

    /**
     * युझरने 'नंतर आठवण करून द्या' वर क्लिक केल्यास वेळ जतन करतो (५ दिवसांच्या कुलडाऊनसाठी).
     */
    fun recordPromptDismissed(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putLong(KEY_LAST_DISMISSED_TIME, System.currentTimeMillis()) }
    }
}
