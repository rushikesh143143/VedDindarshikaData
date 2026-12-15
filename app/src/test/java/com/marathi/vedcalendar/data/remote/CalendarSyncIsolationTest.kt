package com.marathi.vedcalendar.data.remote

import com.marathi.vedcalendar.util.LanguageManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CalendarSyncIsolationTest {

    @Test
    fun resolveLanguageBundle_separatesEnglishAndMarathiPathsAndFiles() {
        val sampleJson = """
            {
              "version": 12,
              "active_years": [2026, 2027],
              "aarti_version": 4,
              "aarti_file": "aarti_data.enc",
              "status_photos_version": 3,
              "status_photos_file": "status_photos_manifest.json",
              "status_titles_version": 2,
              "status_titles_file": "status_titles.json",
              "years": {
                "2026": { "version": 5, "calendar_file": "calendar_data_2026.enc" }
              },
              "languages": {
                "en": {
                  "enabled": true,
                  "name": "English",
                  "base_path": "english/",
                  "version": 7,
                  "active_years": [2026, 2027],
                  "aarti_version": 2,
                  "aarti_file": "aarti_data.enc",
                  "status_photos_version": 5,
                  "status_photos_file": "status_photos_manifest.json",
                  "status_titles_version": 3,
                  "status_titles_file": "status_titles.json",
                  "years": {
                    "2026": { "version": 3, "calendar_file": "calendar_data_2026.enc" }
                  }
                }
              }
            }
        """.trimIndent()

        val parsed = CalendarSyncManager.parseVersionResponse(sampleJson)

        val enBundle = CalendarSyncManager.resolveLanguageBundle(parsed, LanguageManager.LANG_ENGLISH)
        val mrBundle = CalendarSyncManager.resolveLanguageBundle(parsed, LanguageManager.LANG_MARATHI)

        assertEquals(LanguageManager.LANG_ENGLISH, enBundle.lang)
        assertEquals("english/", enBundle.basePath)
        assertEquals(7, enBundle.version)
        assertEquals(3, enBundle.years["2026"]?.version)

        assertEquals(LanguageManager.LANG_MARATHI, mrBundle.lang)
        assertEquals("", mrBundle.basePath)
        assertEquals(12, mrBundle.version)
        assertEquals(5, mrBundle.years["2026"]?.version)
    }

    @Test
    fun prefKeysAndAartiFiles_areStrictlyIsolatedPerLanguage() {
        val mrKey = CalendarSyncManager.prefKey("pref_local_data_version", LanguageManager.LANG_MARATHI)
        val enKey = CalendarSyncManager.prefKey("pref_local_data_version", LanguageManager.LANG_ENGLISH)
        assertNotEquals(mrKey, enKey)
        assertEquals("pref_local_data_version", mrKey)
        assertEquals("pref_local_data_version_en", enKey)

        val mrAarti = CalendarSyncManager.getAartiLocalFileName(LanguageManager.LANG_MARATHI)
        val enAarti = CalendarSyncManager.getAartiLocalFileName(LanguageManager.LANG_ENGLISH)
        assertNotEquals(mrAarti, enAarti)
        assertEquals("aarti_data_synced.json", mrAarti)
        assertEquals("aarti_data_synced_en.json", enAarti)
    }

    @Test
    fun resolveEnglishEnabled_respectsJsonFlagAndDefaultsSafelyToTrue() {
        val enTrue = CalendarSyncManager.parseVersionResponse(
            """{"version": 10, "languages": {"en": {"enabled": true}}}"""
        )
        val enFalse = CalendarSyncManager.parseVersionResponse(
            """{"version": 10, "languages": {"en": {"enabled": false}}}"""
        )
        val enOmittedEnabled = CalendarSyncManager.parseVersionResponse(
            """{"version": 10, "languages": {"en": {"version": 5}}}"""
        )
        val noLanguages = CalendarSyncManager.parseVersionResponse(
            """{"version": 10}"""
        )

        assertEquals(true, CalendarSyncManager.resolveEnglishEnabled(enTrue))
        assertEquals(false, CalendarSyncManager.resolveEnglishEnabled(enFalse))
        assertEquals(true, CalendarSyncManager.resolveEnglishEnabled(enOmittedEnabled))
        assertEquals(true, CalendarSyncManager.resolveEnglishEnabled(noLanguages))
    }
}
