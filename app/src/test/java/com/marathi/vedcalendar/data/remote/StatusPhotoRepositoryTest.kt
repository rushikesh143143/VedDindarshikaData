package com.marathi.vedcalendar.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class StatusPhotoRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun findMatchingItem_prefersExactDateOverRepeatYearly() {
        val items = listOf(
            StatusPhotoItem(id = "1", date = "2026-12-06", event = "डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन", fileName = "old.png", repeatYearly = true),
            StatusPhotoItem(id = "2", date = "2027-12-06", event = "डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन", fileName = "exact_2027.png", repeatYearly = false)
        )
        val matched = StatusPhotoRepository.findMatchingItem(items, "2027-12-06", "डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन")
        assertEquals("exact_2027.png", matched?.fileName)
    }

    @Test
    fun findMatchingItem_usesRepeatYearlyAcrossYears() {
        val items = listOf(
            StatusPhotoItem(id = "1", date = "2026-12-06", event = "डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन", fileName = "ambedkar.png", repeatYearly = true)
        )
        val matched = StatusPhotoRepository.findMatchingItem(items, "2028-12-06", "डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन")
        assertEquals("ambedkar.png", matched?.fileName)
    }

    @Test
    fun findMatchingItem_ignoresNonRepeatingDifferentDate() {
        val items = listOf(
            StatusPhotoItem(id = "1", date = "2026-12-06", event = "डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन", fileName = "ambedkar.png", repeatYearly = false)
        )
        val matched = StatusPhotoRepository.findMatchingItem(items, "2027-12-06", "डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन")
        assertNull(matched)
    }

    @Test
    fun findMatchingItem_matchesCleanedFestivalName() {
        val items = listOf(
            StatusPhotoItem(id = "1", date = "2026-11-08", event = "लक्ष्मीपूजन", fileName = "lakshmi.png", repeatYearly = true)
        )
        val matched = StatusPhotoRepository.findMatchingItem(items, "2027-10-29", "लक्ष्मीपूजन (दिवाळी अमावस्या)")
        assertEquals("lakshmi.png", matched?.fileName)
    }

    @Test
    fun pruneDeletedCachedPhotos_removesStaleFilesAndKeepsManifestAndActive() {
        val cacheDir = tempFolder.newFolder("status_photos_cache")
        val manifest = File(cacheDir, "status_photos_manifest.json").apply { writeText("{}") }
        val active = File(cacheDir, "status_photo_active.png").apply { writeBytes(byteArrayOf(1, 2, 3)) }
        val deleted = File(cacheDir, "status_photo_deleted.png").apply { writeBytes(byteArrayOf(4, 5, 6)) }

        StatusPhotoRepository.pruneDeletedCachedPhotos(cacheDir, setOf("status_photo_active.png"))

        assertTrue(manifest.exists())
        assertTrue(active.exists())
        assertFalse(deleted.exists())
    }

    @Test
    fun pruneDeletedCachedPhotos_handlesEventphotoSubfolderPaths() {
        val cacheDir = tempFolder.newFolder("status_photos_cache_sub")
        val subDir = File(cacheDir, "eventphoto").apply { mkdirs() }
        val activeNested = File(subDir, "status_photo_active.png").apply { writeBytes(byteArrayOf(1, 2)) }
        val staleNested = File(subDir, "status_photo_stale.png").apply { writeBytes(byteArrayOf(3, 4)) }

        StatusPhotoRepository.pruneDeletedCachedPhotos(cacheDir, setOf("eventphoto/status_photo_active.png"))

        assertTrue(activeNested.exists())
        assertFalse(staleNested.exists())
    }

    @Test
    fun findMatchingHolidayItem_matchesParentheticalAndPrefixVariantsEvenWithoutRepeatYearly() {
        val items = listOf(
            StatusPhotoItem(id = "1", date = "2026-09-14", event = "श्री गणेश चतुर्थी", fileName = "ganesh.png", repeatYearly = false),
            StatusPhotoItem(id = "2", date = "2026-10-20", event = "दसरा", fileName = "dasara.png", repeatYearly = false),
            StatusPhotoItem(id = "3", date = "2026-11-08", event = "लक्ष्मीपूजन", fileName = "lakshmi.png", repeatYearly = false),
            StatusPhotoItem(id = "4", date = "2026-04-14", event = "भारतरत्न डॉ. बाबासाहेब आंबेडकर जयंती", fileName = "ambedkar.png", repeatYearly = false),
            StatusPhotoItem(id = "5", date = "2026-11-10", event = "बलिप्रतिपदा", fileName = "padwa.png", repeatYearly = false)
        )

        assertEquals("ganesh.png", StatusPhotoRepository.findMatchingHolidayItem(items, "2027-09-04", "गणेश चतुर्थी")?.fileName)
        assertEquals("dasara.png", StatusPhotoRepository.findMatchingHolidayItem(items, "2027-10-09", "दसरा (विजयादशमी)")?.fileName)
        assertEquals("lakshmi.png", StatusPhotoRepository.findMatchingHolidayItem(items, "2027-10-28", "लक्ष्मीपूजन (दिवाळी)")?.fileName)
        assertEquals("ambedkar.png", StatusPhotoRepository.findMatchingHolidayItem(items, "2027-04-14", "डॉ. बाबासाहेब आंबेडकर जयंती")?.fileName)
        assertEquals("padwa.png", StatusPhotoRepository.findMatchingHolidayItem(items, "2027-10-30", "दिवाळी पाडवा / बलिप्रतिपदा")?.fileName)
        assertNull(StatusPhotoRepository.findMatchingHolidayItem(items, "2026-04-03", "गुड फ्रायडे"))
    }

    @Test
    fun extractHolidayInitialBadge_preservesDevanagariConjunctsAndMatras() {
        assertEquals("प्र", com.marathi.vedcalendar.ui.backpage.extractHolidayInitialBadge("प्रजासत्ताक दिन"))
        assertEquals("स्वा", com.marathi.vedcalendar.ui.backpage.extractHolidayInitialBadge("स्वातंत्र्य दिन"))
        assertEquals("ख्रि", com.marathi.vedcalendar.ui.backpage.extractHolidayInitialBadge("ख्रिसमस (नाताळ)"))
        assertEquals("डॉ", com.marathi.vedcalendar.ui.backpage.extractHolidayInitialBadge("डॉ. बाबासाहेब आंबेडकर जयंती"))
        assertEquals("म", com.marathi.vedcalendar.ui.backpage.extractHolidayInitialBadge("महात्मा गांधी जयंती"))
        assertEquals("R", com.marathi.vedcalendar.ui.backpage.extractHolidayInitialBadge("Republic Day"))
    }
}
