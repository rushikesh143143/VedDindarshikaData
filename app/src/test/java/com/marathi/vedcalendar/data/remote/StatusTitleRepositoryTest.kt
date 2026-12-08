package com.marathi.vedcalendar.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class StatusTitleRepositoryTest {

    @Test
    fun resolveTitlesForEvent_returnsEventSpecificTitlesWhenConfigured() {
        val config = StatusTitlesConfig(
            masterTitles = listOf("॥ श्री गणेशाय नमः ॥", "॥ पावन स्मृतीस शतशः प्रणाम ॥", "॥ शुभ दीपावली ॥"),
            eventTitles = mapOf(
                "महात्मा गांधी जयंती" to listOf("॥ पावन स्मृतीस शतशः प्रणाम ॥", "॥ सत्यमेव जयते ॥"),
                "लक्ष्मीपूजन" to listOf("॥ शुभ दीपावली ॥", "॥ श्री गणेशाय नमः ॥")
            )
        )

        val gandhiTitles = StatusTitleRepository.resolveTitlesForEvent(
            config = config,
            eventName = "महात्मा गांधी जयंती",
            fallbackDefault = "॥ श्री गणेशाय नमः ॥"
        )
        assertEquals(listOf("॥ पावन स्मृतीस शतशः प्रणाम ॥", "॥ सत्यमेव जयते ॥"), gandhiTitles)

        val diwaliTitles = StatusTitleRepository.resolveTitlesForEvent(
            config = config,
            eventName = "लक्ष्मीपूजन (दिवाळी अमावस्या)",
            fallbackDefault = "॥ श्री गणेशाय नमः ॥"
        )
        assertEquals(listOf("॥ शुभ दीपावली ॥", "॥ श्री गणेशाय नमः ॥"), diwaliTitles)
    }

    @Test
    fun resolveTitlesForEvent_fallsBackToDefaultWhenEventNotMapped() {
        val config = StatusTitlesConfig(
            masterTitles = listOf("॥ श्री गणेशाय नमः ॥"),
            eventTitles = mapOf("महात्मा गांधी जयंती" to listOf("॥ सत्यमेव जयते ॥"))
        )
        val titles = StatusTitleRepository.resolveTitlesForEvent(
            config = config,
            eventName = "गुढीपाडवा",
            fallbackDefault = "॥ श्री गणेशाय नमः ॥"
        )
        assertEquals(listOf("॥ श्री गणेशाय नमः ॥"), titles)
    }

    @Test
    fun parseConfigJson_handlesDoubleEncodedAndBom() {
        val raw = "\uFEFF{\"version\":2,\"master_titles\":[\"॥ जय श्री राम ॥\"],\"event_titles\":{\"रामनवमी\":[\"॥ जय श्री राम ॥\"]}}"
        val parsed = StatusTitleRepository.parseConfigJson(raw)
        assertEquals(2, parsed.version)
        assertEquals(listOf("॥ जय श्री राम ॥"), parsed.eventTitles["रामनवमी"])
    }
}
