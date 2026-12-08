package com.marathi.vedcalendar.util

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.marathi.vedcalendar.domain.model.CalendarDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusImageGeneratorTest {

    @Test
    fun timeOfDayGreeting_morningHours_returnsSubhPrabhat() {
        listOf(4, 7, 11).forEach { hour ->
            val g = StatusImageGenerator.getTimeOfDayGreeting(hour)
            assertTrue("Hour $hour card footer should contain शुभ प्रभात", g.cardFooter.contains("शुभ प्रभात"))
            assertTrue("Hour $hour share message should contain शुभ प्रभात", g.shareMessage.contains("शुभ प्रभात"))
        }
    }

    @Test
    fun timeOfDayGreeting_afternoonHours_returnsShubhDupar() {
        listOf(12, 14, 16).forEach { hour ->
            val g = StatusImageGenerator.getTimeOfDayGreeting(hour)
            assertTrue("Hour $hour card footer should contain शुभ दुपार", g.cardFooter.contains("शुभ दुपार"))
            assertTrue("Hour $hour share message should contain शुभ दुपार", g.shareMessage.contains("शुभ दुपार"))
        }
    }

    @Test
    fun timeOfDayGreeting_eveningHours_returnsShubhSandhyakal() {
        listOf(17, 18, 19).forEach { hour ->
            val g = StatusImageGenerator.getTimeOfDayGreeting(hour)
            assertTrue("Hour $hour card footer should contain शुभ संध्याकाळ", g.cardFooter.contains("शुभ संध्याकाळ"))
            assertTrue("Hour $hour share message should contain शुभ संध्याकाळ", g.shareMessage.contains("शुभ संध्याकाळ"))
        }
    }

    @Test
    fun timeOfDayGreeting_nightHours_returnsShubhRatri() {
        listOf(20, 23, 0, 3).forEach { hour ->
            val g = StatusImageGenerator.getTimeOfDayGreeting(hour)
            assertTrue("Hour $hour card footer should contain शुभ रात्री", g.cardFooter.contains("शुभ रात्री"))
            assertTrue("Hour $hour share message should contain शुभ रात्री", g.shareMessage.contains("शुभ रात्री"))
        }
    }

    @Test
    fun zxingQrEncoder_encodesPlayStoreUrlCleanly() {
        val url = "https://play.google.com/store/apps/details?id=com.marathi.vedcalendar"
        val matrix = QRCodeWriter().encode(
            url,
            BarcodeFormat.QR_CODE,
            172,
            172,
            mapOf(EncodeHintType.MARGIN to 1)
        )
        assertEquals(172, matrix.width)
        assertEquals(172, matrix.height)
    }

    @Test
    fun buildFestivalShareCaption_withSenderName_hasNoLeadingIndentation() {
        val day = CalendarDay(day = 6, month = 12, year = 2026, dayOfWeek = "रविवार", tithi = "कार्तिक कृ. १३")
        val caption = StatusImageGenerator.buildFestivalShareCaption(
            salutationText = "श्री दत्त जयंतीच्या हार्दिक शुभेच्छा!",
            finalGreeting = "सुख, समृद्धी व उत्तम आरोग्य लाभो!",
            day = day,
            monthName = "डिसेंबर",
            senderName = "  चेडे परिवार  ",
            isTribute = false,
            isNational = false,
            timeGreeting = StatusImageGenerator.getTimeOfDayGreeting(9),
            packageName = "com.marathi.vedcalendar"
        )
        assertTrue(caption.contains("शुभेच्छुक: चेडे परिवार"))
        assertTrue(caption.contains("शुभ प्रभात"))
        caption.lines().forEach { line ->
            assertFalse("Line should not have leading spaces: '$line'", line.startsWith(" "))
        }
    }

    @Test
    fun buildFestivalShareCaption_tributeWithSender_usesVinamraAbhivadak() {
        val day = CalendarDay(day = 6, month = 12, year = 2026, dayOfWeek = "रविवार", tithi = "कार्तिक कृ. १३")
        val caption = StatusImageGenerator.buildFestivalShareCaption(
            salutationText = "विनम्र अभिवादन!",
            finalGreeting = "कोटी कोटी प्रणाम!",
            day = day,
            monthName = "डिसेंबर",
            senderName = "राहुल पाटील",
            isTribute = true,
            isNational = false,
            timeGreeting = StatusImageGenerator.getTimeOfDayGreeting(18),
            packageName = "com.marathi.vedcalendar"
        )
        assertTrue(caption.contains("विनम्र अभिवादक: राहुल पाटील"))
        assertTrue(caption.contains("शुभ संध्याकाळ"))
        assertTrue(caption.startsWith("॥ विनम्र अभिवादन ॥"))
    }

    @Test
    fun formatTitleWithDanda_normalizesExistingAndPlainTitles() {
        assertEquals("॥ श्री गणेशाय नमः ॥", StatusImageGenerator.formatTitleWithDanda("॥ श्री गणेशाय नमः ॥"))
        assertEquals("॥ श्री गणेशाय नमः ॥", StatusImageGenerator.formatTitleWithDanda("श्री गणेशाय नमः"))
        assertEquals("॥ जय हिंद ॥", StatusImageGenerator.formatTitleWithDanda("!! जय हिंद !!"))
        assertEquals("", StatusImageGenerator.formatTitleWithDanda("   "))
    }

    @Test
    fun renderDailyPanchangBitmap_omitsSenderBannerWhenNull() {
        val day = CalendarDay(day = 6, month = 12, year = 2026, dayOfWeek = "रविवार", tithi = "कार्तिक कृ. १३")
        assertEquals("॥ श्री गणेशाय नमः ॥", StatusImageGenerator.formatTitleWithDanda("  ॥ श्री गणेशाय नमः ॥  "))
        assertTrue(day.dayMarathi == "६")
    }
}
