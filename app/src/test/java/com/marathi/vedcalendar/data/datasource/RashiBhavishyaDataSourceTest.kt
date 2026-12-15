package com.marathi.vedcalendar.data.datasource

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class RashiBhavishyaDataSourceTest {

    @Test
    fun getDailyRashiBhavishya_defaultFallback_returns12Rashis() {
        val calendar = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 15)
        }
        val result = RashiBhavishyaDataSource.getDailyRashiBhavishya(context = null, calendar = calendar)
        assertEquals(12, result.size)
        assertEquals("मेष", result[0].nameMarathi)
        assertTrue(result[0].prediction.isNotBlank())
    }

    @Test
    fun getDailyRashiBhavishya_withMapJson_overridesProperties() {
        val year = 2026
        val mapJson = """
            {
                "daily": {
                    "मेष": {
                        "pred": "मेष दैनिक भविष्यवाणी",
                        "career": "मेष करीअर",
                        "shubhAnk": "7"
                    }
                }
            }
        """.trimIndent()

        RashiBhavishyaDataSource.updateRashiJson(year, mapJson)

        val calendar = Calendar.getInstance().apply {
            set(year, Calendar.JANUARY, 15)
        }
        val result = RashiBhavishyaDataSource.getDailyRashiBhavishya(context = null, calendar = calendar)

        assertEquals(12, result.size)
        val mesh = result.first { it.nameMarathi == "मेष" }
        assertEquals("मेष दैनिक भविष्यवाणी", mesh.prediction)
        assertEquals("मेष करीअर", mesh.career)
        assertEquals("7", mesh.shubhAnk)
    }

    @Test
    fun getDailyRashiBhavishya_withStringValuesInDailyJson_doesNotThrowClassCastException() {
        val year = 2026
        // This simulates JSON structure where 'daily' values are strings instead of maps
        val stringValJson = """
            {
                "daily": {
                    "मेष": "आजचा दिवस उत्तम राहील"
                }
            }
        """.trimIndent()

        RashiBhavishyaDataSource.updateRashiJson(year, stringValJson)

        val calendar = Calendar.getInstance().apply {
            set(year, Calendar.JANUARY, 15)
        }
        // Should not throw ClassCastException
        val result = RashiBhavishyaDataSource.getDailyRashiBhavishya(context = null, calendar = calendar)

        assertEquals(12, result.size)
        val mesh = result.first { it.nameMarathi == "मेष" }
        assertEquals("आजचा दिवस उत्तम राहील", mesh.prediction)
    }

    @Test
    fun getDailyRashiBhavishya_withLiteralNullJson_doesNotThrowNullPointerException() {
        val year = 2026
        RashiBhavishyaDataSource.updateRashiJson(year, "null")
        val calendar = Calendar.getInstance().apply {
            set(year, Calendar.JANUARY, 15)
        }
        val result = RashiBhavishyaDataSource.getDailyRashiBhavishya(context = null, calendar = calendar)
        assertEquals(12, result.size)
    }
}
