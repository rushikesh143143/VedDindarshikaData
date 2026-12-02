package com.marathi.vedcalendar.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

/**
 * Play Store In-App Update व्यवस्थापक
 * ॲपचे Play Store वर नवीन व्हर्जन आल्यास आकर्षक नॉन-कॅन्सल डायलॉग दाखवून
 * बॅकग्राउंडला डाऊनलोड करणे आणि डाऊनलोड होताच आपोआप री-स्टार्ट करणे.
 */
class InAppUpdateManager(private val activity: Activity) {

    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity)
    private var cachedAppUpdateInfo: AppUpdateInfo? = null

    // Compose Reactive States - डायलॉगला तात्काळ रिॲक्टिव्ह करण्यासाठी
    var isUpdateAvailable by mutableStateOf(false)
        private set

    var isDownloading by mutableStateOf(false)
        private set

    var downloadProgress by mutableFloatStateOf(0f)
        private set

    var isDownloaded by mutableStateOf(false)
        private set

    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                isDownloading = true
                val bytes = state.bytesDownloaded()
                val total = state.totalBytesToDownload()
                if (total > 0) {
                    downloadProgress = (bytes.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                }
                Log.d("InAppUpdateManager", "Downloading update: $bytes / $total ($downloadProgress)")
            }
            InstallStatus.DOWNLOADED -> {
                isDownloading = false
                isDownloaded = true
                downloadProgress = 1f
                Log.d("InAppUpdateManager", "Update downloaded! Calling completeUpdate to restart app...")
                // डाऊनलोड पूर्ण होताच ॲप आपोआप री-स्टार्ट होईल
                completeUpdate()
            }
            InstallStatus.FAILED, InstallStatus.CANCELED -> {
                isDownloading = false
                Log.w("InAppUpdateManager", "Update install state: ${state.installStatus()}")
            }
            else -> {}
        }
    }

    init {
        try {
            appUpdateManager.registerListener(installListener)
        } catch (e: Exception) {
            Log.w("InAppUpdateManager", "Could not register install listener: ${e.message}")
        }
    }

    /**
     * नवीन अपडेट उपलब्ध आहे का ते तपासणे
     */
    fun checkForImmediateUpdate(
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
        onUpdateRequired: () -> Unit,
        onNoUpdate: () -> Unit
    ) {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            cachedAppUpdateInfo = appUpdateInfo
            val isAvailable = appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
            val inProgress = appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

            if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                isDownloaded = true
                isUpdateAvailable = true
                onUpdateRequired()
                completeUpdate()
                return@addOnSuccessListener
            }

            if (isAvailable || inProgress) {
                isUpdateAvailable = true
                onUpdateRequired()
            } else {
                isUpdateAvailable = false
                onNoUpdate()
            }
        }.addOnFailureListener { e ->
            Log.w("InAppUpdateManager", "Play Store Update check skipped: ${e.message}")
            isUpdateAvailable = false
            onNoUpdate()
        }
    }

    /**
     * युझरने 'अपडेट करा' बटणावर क्लिक केल्यावर ॲपमध्येच बॅकग्राउंड डाऊनलोड सुरू करणे
     */
    fun startUpdate(updateLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        val info = cachedAppUpdateInfo
        if (info == null) {
            openPlayStoreFallback(activity)
            return
        }

        try {
            // Flexible अपडेट आधी ट्राय करा (बॅकग्राउंड डाऊनलोडसाठी)
            if (info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                appUpdateManager.startUpdateFlowForResult(info, updateLauncher, options)
            } else if (info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                // Flexible नसेल तर Immediate
                val options = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                appUpdateManager.startUpdateFlowForResult(info, updateLauncher, options)
            } else {
                openPlayStoreFallback(activity)
            }
        } catch (e: Exception) {
            isDownloading = false
            Log.e("InAppUpdateManager", "Failed to start update flow", e)
            openPlayStoreFallback(activity)
        }
    }

    fun resetDownloadingState() {
        isDownloading = false
    }

    /**
     * डाऊनलोड पूर्ण झाल्यावर ॲप आपोआप रीस्टार्ट करणे
     */
    fun completeUpdate() {
        try {
            appUpdateManager.completeUpdate()
        } catch (e: Exception) {
            Log.e("InAppUpdateManager", "Error completing update", e)
            openPlayStoreFallback(activity)
        }
    }

    /**
     * ॲप Resume झाल्यावर जर अपडेट डाऊनलोड पूर्ण झाले असेल तर री-स्टार्ट करणे
     */
    fun checkResumeUpdate(updateLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            cachedAppUpdateInfo = appUpdateInfo
            if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                completeUpdate()
            } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                if (appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                    isDownloading = true
                } else if (appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                    val options = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                    appUpdateManager.startUpdateFlowForResult(appUpdateInfo, updateLauncher, options)
                }
            }
        }
    }

    fun onDestroy() {
        try {
            appUpdateManager.unregisterListener(installListener)
        } catch (e: Exception) {
            // Ignore
        }
    }

    companion object {
        /**
         * गुगल प्ले स्टोअर ॲप पेज उघडणे (Fallback)
         */
        fun openPlayStoreFallback(context: Context) {
            val packageName = context.packageName
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            }
        }
    }
}
