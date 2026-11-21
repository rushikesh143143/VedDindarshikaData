package com.example.marathicalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.example.marathicalendar.ui.navigation.CalendarNavGraph
import com.example.marathicalendar.ui.theme.MarathiCalendarTheme
import com.example.marathicalendar.util.InAppUpdateManager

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

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Notification permission result */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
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
                    onStartUpdateFlow = { triggerUpdateCheck() }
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
        com.example.marathicalendar.widget.CalendarWidgetProvider.updateAllWidgets(this)
        // दैनिक स्वयंचलित नोटिफिकेशन्स (५ AM, ६ AM, ७ AM, ९ AM) शेड्युल करणे
        com.example.marathicalendar.util.DailyNotificationManager(this).scheduleNextDailyNotification()
    }
}
