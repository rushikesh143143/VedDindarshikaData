package com.marathi.vedcalendar.data.remote

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * गॅरंटीड बॅकग्राउंड डेटा सिंक वर्कर (WorkManager).
 * युजरने ॲप किल (बंद) केले तरीही Android OS स्वतःच्या सिस्टीम सर्व्हिसमधून
 * हा डेटा डाऊनलोड व डेटाबेस अपडेट पूर्ण करतो.
 */
class CalendarSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "CalendarSyncWorker"
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting guaranteed background data sync via WorkManager...")
        return try {
            val syncManager = CalendarSyncManager(applicationContext)
            if (!syncManager.isNetworkAvailable()) {
                Log.d(TAG, "Network not available right now, WorkManager will retry when online.")
                return Result.retry()
            }

            val result = syncManager.syncData(forceDownload = false) { prog, status ->
                Log.d(TAG, "Background sync: ${(prog * 100).toInt()}% - $status")
            }

            if (result.isSuccess) {
                Log.d(TAG, "Background data sync completed successfully!")
                Result.success()
            } else {
                val err = result.exceptionOrNull()?.message
                Log.e(TAG, "Background sync failed: $err")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during background sync", e)
            Result.retry()
        }
    }
}
