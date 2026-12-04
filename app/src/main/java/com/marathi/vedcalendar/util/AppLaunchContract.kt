package com.marathi.vedcalendar.util

data class AppLaunchRequest(
    val id: Long,
    val action: String?,
    val date: String?
)

/**
 * विजेट बटणे व App Icon Long-Press Shortcuts साठी नेव्हिगेशन कॉन्ट्रॅक्ट.
 */
object AppLaunchContract {
    const val EXTRA_SELECTED_DATE = "selected_date"

    const val ACTION_OPEN_TODAY = "com.marathi.vedcalendar.ACTION_OPEN_TODAY"
    const val ACTION_OPEN_DATE = "com.marathi.vedcalendar.ACTION_OPEN_DATE"
    const val ACTION_OPEN_SEARCH = "com.marathi.vedcalendar.ACTION_OPEN_SEARCH"
    const val ACTION_OPEN_NOTES = "com.marathi.vedcalendar.ACTION_OPEN_NOTES"
    const val ACTION_OPEN_BACKPAGE = "com.marathi.vedcalendar.ACTION_OPEN_BACKPAGE"
    const val ACTION_OPEN_PANCHANG = "com.marathi.vedcalendar.ACTION_OPEN_PANCHANG"

    fun isDeepLinkAction(action: String?): Boolean = action in setOf(
        ACTION_OPEN_TODAY,
        ACTION_OPEN_DATE,
        ACTION_OPEN_SEARCH,
        ACTION_OPEN_NOTES,
        ACTION_OPEN_BACKPAGE,
        ACTION_OPEN_PANCHANG
    )
}
