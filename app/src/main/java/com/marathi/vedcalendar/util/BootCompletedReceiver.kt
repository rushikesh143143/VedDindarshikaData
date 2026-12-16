package com.marathi.vedcalendar.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.marathi.vedcalendar.data.datasource.UserNoteDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * डिव्हाइस रीस्टार्ट (BOOT_COMPLETED) किंवा ॲप अपडेट (MY_PACKAGE_REPLACED) झाल्यानंतर
 * सर्व रिमाइंडर्स व दैनिक पंचांग अलर्ट्स सुरक्षितपणे पुन्हा शेड्युल करणारा रिसीव्हर.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val lCtx = LanguageManager.wrapContext(context)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // ०. निवडलेल्या भाषेनुसार लाँचर आयकॉन सिंक ठेवणे (App Update नंतरही योग्य आयकॉन दिसेल)
                if (LanguageManager.hasChosenLanguage(context)) {
                    AppIconManager.syncLauncherIcon(context, LanguageManager.getSelectedLanguage(context))
                }

                // १. दैनिक पंचांग व सण अलर्ट्स शेड्युल करणे
                DailyNotificationManager(lCtx).scheduleNextDailyNotification()

                // २. युझरच्या सेव्ह केलेल्या नोंदींचे रिमाइंडर अलार्म्स पुन्हा शेड्युल करणे
                val noteDataSource = UserNoteDataSource(context)
                val reminderManager = ReminderNotificationManager(context)
                noteDataSource.getAllNotes().forEach { note ->
                    reminderManager.scheduleReminder(note)
                }

                // ३. होम स्क्रीन विजेट्स व डायनॅमिक शॉर्टकट्स अपडेट करणे
                com.marathi.vedcalendar.widget.CalendarWidgetProvider.updateAllWidgets(context)
                com.marathi.vedcalendar.widget.UpcomingFestivalsWidgetProvider.updateAllWidgets(context)
                DynamicShortcutHelper.updateDynamicShortcuts(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
