package com.example.marathicalendar.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

/**
 * Play Store Immediate (Force) Update व्यवस्थापक
 * ॲपचे Play Store वर नवीन व्हर्जन आले असल्यास वापरकर्त्याला तत्काळ अपडेट करण्यास भाग पाडते.
 * ॲप अपडेट झाल्याशिवाय मुख्य स्क्रीनवर जाऊ देत नाही.
 */
class InAppUpdateManager(private val activity: Activity) {

    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity)

    /**
     * स्प्लॅश दरम्यान त्वरित अपडेट उपलब्ध आहे का ते तपासते.
     * update उपलब्ध असल्यास [onUpdateRequired] कॉलबॅक कॉल होतो आणि Immediate Update सुरू केले जाते.
     * update उपलब्ध नसल्यास किंवा काही एरर आल्यास [onNoUpdate] कॉलबॅक द्वारे पुढील स्क्रीनवर जाण्याची परवानगी मिळते.
     */
    fun checkForImmediateUpdate(
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
        onUpdateRequired: () -> Unit,
        onNoUpdate: () -> Unit
    ) {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            val isUpdateAvailable = appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
            val isImmediateAllowed = appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

            if (isUpdateAvailable && isImmediateAllowed) {
                onUpdateRequired()
                startImmediateUpdate(appUpdateInfo, updateLauncher)
            } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                // आधीच अपडेट सुरू असल्यास वापरकर्त्याला अडवणे
                onUpdateRequired()
                startImmediateUpdate(appUpdateInfo, updateLauncher)
            } else {
                onNoUpdate()
            }
        }.addOnFailureListener { e ->
            Log.w("InAppUpdateManager", "Play Store Update check skipped: ${e.message}")
            // Debug/Sideload build किंवा Play Store कनेक्ट नसताना ॲप अडकून राहू नये म्हणून पुढे जाणे
            onNoUpdate()
        }
    }

    /**
     * गुगल प्ले स्टोअरची इमिजिएट अपडेट स्क्रीन उघडणे
     */
    fun startImmediateUpdate(
        appUpdateInfo: AppUpdateInfo,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        try {
            val updateOptions = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
            appUpdateManager.startUpdateFlowForResult(
                appUpdateInfo,
                updateLauncher,
                updateOptions
            )
        } catch (e: Exception) {
            Log.e("InAppUpdateManager", "Failed to start update flow", e)
            openPlayStoreFallback(activity)
        }
    }

    /**
     * ॲप Resume झाल्यावर जर अपडेट अजून अपूर्ण असेल तर पुन्हा Immediate Update सुरू ठेवणे
     */
    fun checkResumeUpdate(updateLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                startImmediateUpdate(appUpdateInfo, updateLauncher)
            }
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
