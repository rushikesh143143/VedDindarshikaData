package com.marathi.vedcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.marathi.vedcalendar.ui.navigation.CalendarNavGraph
import com.marathi.vedcalendar.ui.theme.MarathiCalendarTheme
import com.marathi.vedcalendar.util.InAppUpdateManager

class MainActivity : ComponentActivity() {

    private lateinit var inAppUpdateManager: InAppUpdateManager
    private var isUpdateRequired by mutableStateOf(false)

    // Play Store Update Flow Result Launcher
    private val updateResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) {
            // युझरने अपडेट रद्द केले किंवा अयशस्वी झाले, तरीही सक्तीचे अपडेट असल्याने पुढे जाऊ नये
            isUpdateRequired = true
            // पुन्हा प्ले स्टोअर किंवा अपडेट फ्लो दाखवणे
            triggerUpdateCheck()
        } else {
            isUpdateRequired = false
        }
    }

    var onPermissionHandled: (() -> Unit)? = null

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        onPermissionHandled?.invoke()
        onPermissionHandled = null
    }

    fun requestNotificationPermission(onComplete: () -> Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                onPermissionHandled = onComplete
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        onComplete()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // स्क्रीनशॉट आणि स्क्रीन रेकॉर्डिंग पूर्णपणे ब्लॉक करणे (Anti-Screenshot Security in Release)
        val isDebuggable = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!isDebuggable) {
            window.setFlags(
                android.view.WindowManager.LayoutParams.FLAG_SECURE,
                android.view.WindowManager.LayoutParams.FLAG_SECURE
            )
        }
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        inAppUpdateManager = InAppUpdateManager(this)
        triggerUpdateCheck()

        val app = application as MarathiCalendarApp
        val container = app.container
        val targetDate = intent?.getStringExtra("selected_date")

        setContent {
            MarathiCalendarTheme {
                val navController = rememberNavController()
                CalendarNavGraph(
                    navController = navController,
                    container = container,
                    isUpdateBlocked = isUpdateRequired,
                    initialDate = targetDate,
                    onStartUpdateFlow = { triggerUpdateCheck() },
                    onRequestPermission = { onComplete ->
                        requestNotificationPermission(onComplete)
                    }
                )
            }
        }
    }

    private fun triggerUpdateCheck() {
        inAppUpdateManager.checkForImmediateUpdate(
            updateLauncher = updateResultLauncher,
            onUpdateRequired = {
                isUpdateRequired = true
            },
            onNoUpdate = {
                isUpdateRequired = false
            }
        )
    }

    override fun onResume() {
        super.onResume()
        // जर ॲप बॅकग्राउंडमधून पुन्हा सुरू झाले आणि अपडेट प्रक्रिया चालू असेल तर ती थांबवू नये
        inAppUpdateManager.checkResumeUpdate(updateResultLauncher)
        // होम स्क्रीन विजेट रिफ्रेश करणे
        com.marathi.vedcalendar.widget.CalendarWidgetProvider.updateAllWidgets(this)
        // दैनिक स्वयंचलित नोटिफिकेशन्स (५ AM, ६ AM, ७ AM, ९ AM) शेड्युल करणे
        com.marathi.vedcalendar.util.DailyNotificationManager(this).scheduleNextDailyNotification()
    }
}
