package com.marathi.vedcalendar

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import com.marathi.vedcalendar.ui.navigation.CalendarNavGraph
import com.marathi.vedcalendar.ui.theme.MarathiCalendarTheme
import com.marathi.vedcalendar.util.FeatureFlags
import com.marathi.vedcalendar.util.InAppUpdateManager
import com.marathi.vedcalendar.util.LanguageManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageManager.wrapContext(newBase))
    }

    private lateinit var inAppUpdateManager: InAppUpdateManager
    private var isUpdateRequired by mutableStateOf(false)
    private var pendingLaunchRequest by mutableStateOf<com.marathi.vedcalendar.util.AppLaunchRequest?>(null)

    // Play Store Update Flow Result Launcher
    private val updateResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) {
            // युझरने अपडेट रद्द केले किंवा अयशस्वी झाले, तरीही सक्तीचे अपडेट असल्याने पुढे जाऊ नये
            inAppUpdateManager.resetDownloadingState()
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
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        LanguageManager.init(this)
        // स्क्रीनशॉट आणि स्क्रीन रेकॉर्डिंग पूर्णपणे ब्लॉक करणे (Anti-Screenshot Security फक्त Release मध्ये; Debug मध्ये स्क्रीनशॉट सुरू)
        val isDebugBuild = BuildConfig.DEBUG ||
            (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!isDebugBuild) {
            window.setFlags(
                android.view.WindowManager.LayoutParams.FLAG_SECURE,
                android.view.WindowManager.LayoutParams.FLAG_SECURE
            )
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        inAppUpdateManager = InAppUpdateManager(this)
        triggerUpdateCheck()

        // ॲप स्क्रीनवर ॲक्टिव्ह असताना दर ५ मिनिटांनी रिमोट फ्लॅग्स व डेटा स्वयंचलितपणे तपासणे
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    delay(300_000L) // ५ मिनिटे (बॅटरी व डेटा वाचवण्यासाठी)
                    withContext(Dispatchers.IO) {
                        if (LanguageManager.hasChosenLanguage(this@MainActivity)) {
                            val syncManager = com.marathi.vedcalendar.data.remote.CalendarSyncManager(this@MainActivity)
                            if (!syncManager.isDatabaseEmpty() && syncManager.hasNewDataVersion()) {
                                syncManager.syncData(forceDownload = false) { _, _ -> }
                            }
                        }
                    }
                }
            }
        }

        val app = application as MarathiCalendarApp
        val container = app.container
        pendingLaunchRequest = parseLaunchRequest(intent)
        val targetDate = intent?.getStringExtra("selected_date")

        setContent {
            val activeLang = LanguageManager.currentLangState
            val syncTick = LanguageManager.resourceSyncTick
            val isEnglishEnabled = FeatureFlags.isEnglishLanguageEnabled
            val isHindiEnabled = FeatureFlags.isHindiLanguageEnabled
            val localizedContext = remember(activeLang, syncTick) {
                LanguageManager.wrapActivityContextForLang(this@MainActivity, activeLang)
            }
            val localizedConfig = remember(localizedContext, activeLang, syncTick) {
                LanguageManager.createLocalizedConfig(localizedContext, activeLang)
            }

            LaunchedEffect(isEnglishEnabled, isHindiEnabled, activeLang) {
                val isCurrentDisabled = (!isEnglishEnabled && activeLang == LanguageManager.LANG_ENGLISH) ||
                        (!isHindiEnabled && activeLang == LanguageManager.LANG_HINDI)
                if (isCurrentDisabled) {
                    val syncManager = com.marathi.vedcalendar.data.remote.CalendarSyncManager(this@MainActivity)
                    val marathiReady = withContext(Dispatchers.IO) {
                        val empty = syncManager.isDatabaseEmpty(lang = LanguageManager.LANG_MARATHI)
                        if (!empty) {
                            true
                        } else {
                            syncManager.syncData(forceDownload = false, lang = LanguageManager.LANG_MARATHI) { _, _ -> }.isSuccess
                        }
                    }
                    if (marathiReady) {
                        LanguageManager.setSelectedLanguage(
                            this@MainActivity,
                            LanguageManager.LANG_MARATHI,
                            markChosen = true
                        )
                        handleLanguageChanged(container)
                    }
                }
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig,
                androidx.compose.ui.platform.LocalResources provides localizedContext.resources
            ) {
                MarathiCalendarTheme {
                    val navController = rememberNavController()
                    CalendarNavGraph(
                        navController = navController,
                        container = container,
                        isUpdateBlocked = isUpdateRequired,
                        initialDate = targetDate,
                        launchRequest = pendingLaunchRequest,
                        onStartUpdateFlow = { triggerUpdateCheck() },
                        onRequestPermission = { onComplete ->
                            requestNotificationPermission(onComplete)
                        },
                        onLanguageChanged = { handleLanguageChanged(container) }
                    )

                    if (inAppUpdateManager.isUpdateAvailable || isUpdateRequired) {
                        com.marathi.vedcalendar.ui.components.AppUpdateDialog(
                            isDownloading = inAppUpdateManager.isDownloading,
                            downloadProgress = inAppUpdateManager.downloadProgress,
                            isDownloaded = inAppUpdateManager.isDownloaded,
                            onUpdateClick = {
                                inAppUpdateManager.startUpdate(updateResultLauncher)
                            }
                        )
                    }
                }
            }
        }
    }

    private fun handleLanguageChanged(container: com.marathi.vedcalendar.di.AppContainer) {
        LanguageManager.applyLanguageToContextResources(
            this@MainActivity,
            LanguageManager.currentLangState
        )
        com.marathi.vedcalendar.util.CrashReporter.syncAppContextKeys(this@MainActivity)
        com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource.clearCache()
        com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource.clearCache()
        com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.clearCache()
        container.localDataSource.clearCache()
        com.marathi.vedcalendar.widget.CalendarWidgetProvider.updateAllWidgets(this@MainActivity)
        com.marathi.vedcalendar.widget.UpcomingFestivalsWidgetProvider.updateAllWidgets(this@MainActivity)
        com.marathi.vedcalendar.util.DailyNotificationManager(this@MainActivity).scheduleNextDailyNotification()
        lifecycleScope.launch(Dispatchers.IO) {
            com.marathi.vedcalendar.util.DynamicShortcutHelper.updateDynamicShortcuts(this@MainActivity)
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

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseLaunchRequest(intent)?.let { req ->
            pendingLaunchRequest = req
        }
    }

    private fun parseLaunchRequest(intent: android.content.Intent?): com.marathi.vedcalendar.util.AppLaunchRequest? {
        intent ?: return null
        val action = intent.action
        val date = intent.getStringExtra(com.marathi.vedcalendar.util.AppLaunchContract.EXTRA_SELECTED_DATE)
        return if (com.marathi.vedcalendar.util.AppLaunchContract.isDeepLinkAction(action) || !date.isNullOrBlank()) {
            com.marathi.vedcalendar.util.AppLaunchRequest(
                id = System.nanoTime(),
                action = action,
                date = date
            )
        } else {
            null
        }
    }

    override fun onResume() {
        super.onResume()
        // जर ॲप बॅकग्राउंडमधून पुन्हा सुरू झाले आणि अपडेट प्रक्रिया चालू असेल तर ती थांबवू नये
        inAppUpdateManager.checkResumeUpdate(updateResultLauncher)
        // होम स्क्रीन विजेट्स व App Shortcuts रिफ्रेश करणे
        com.marathi.vedcalendar.widget.CalendarWidgetProvider.updateAllWidgets(this)
        com.marathi.vedcalendar.widget.UpcomingFestivalsWidgetProvider.updateAllWidgets(this)
        com.marathi.vedcalendar.util.DailyNotificationManager(this).scheduleNextDailyNotification()
        // रिमोट फिचर फ्लॅग्स व नवीन डेटा बॅकग्राउंडमध्ये तात्काळ तपासणे (युझर परत आल्यावर स्वयंचलित अपडेट)
        lifecycleScope.launch(Dispatchers.IO) {
            com.marathi.vedcalendar.util.DynamicShortcutHelper.updateDynamicShortcuts(this@MainActivity)
            if (LanguageManager.hasChosenLanguage(this@MainActivity)) {
                val syncManager = com.marathi.vedcalendar.data.remote.CalendarSyncManager(this@MainActivity)
                if (!syncManager.isDatabaseEmpty() && syncManager.hasNewDataVersion()) {
                    syncManager.syncData(forceDownload = false) { _, _ -> }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && LanguageManager.hasChosenLanguage(this)) {
            com.marathi.vedcalendar.util.AppIconManager.syncLauncherIcon(
                this,
                LanguageManager.getSelectedLanguage(this)
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        inAppUpdateManager.onDestroy()
    }
}
