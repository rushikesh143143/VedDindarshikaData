package com.marathi.vedcalendar.ui.components

import com.marathi.vedcalendar.R
import org.junit.Assert.assertEquals
import org.junit.Test

class RashiIconTest {
    @Test
    fun rashiDrawableRes_mapsIdsSymbolsAndMarathiNamesAccurately() {
        assertEquals(R.drawable.ic_rashi_mesh, rashiDrawableRes("mesh"))
        assertEquals(R.drawable.ic_rashi_mesh, rashiDrawableRes("♈"))
        assertEquals(R.drawable.ic_rashi_vrushabh, rashiDrawableRes("vrushabh"))
        assertEquals(R.drawable.ic_rashi_vrushabh, rashiDrawableRes("♉"))
        assertEquals(R.drawable.ic_rashi_mithun, rashiDrawableRes("mithun"))
        assertEquals(R.drawable.ic_rashi_mithun, rashiDrawableRes("♊"))
        assertEquals(R.drawable.ic_rashi_kark, rashiDrawableRes("kark"))
        assertEquals(R.drawable.ic_rashi_kark, rashiDrawableRes("कर्क"))
        assertEquals(R.drawable.ic_rashi_simha, rashiDrawableRes("simha"))
        assertEquals(R.drawable.ic_rashi_kanya, rashiDrawableRes("kanya"))
        assertEquals(R.drawable.ic_rashi_tula, rashiDrawableRes("tula"))
        assertEquals(R.drawable.ic_rashi_tula, rashiDrawableRes("तूळ (१४.५९ नं. वृश्चिक)"))
        assertEquals(R.drawable.ic_rashi_vrushchik, rashiDrawableRes("vrushchik"))
        assertEquals(R.drawable.ic_rashi_dhanu, rashiDrawableRes("dhanu"))
        assertEquals(R.drawable.ic_rashi_dhanu, rashiDrawableRes("धनू"))
        assertEquals(R.drawable.ic_rashi_makar, rashiDrawableRes("makar"))
        assertEquals(R.drawable.ic_rashi_kumbh, rashiDrawableRes("kumbh"))
        assertEquals(R.drawable.ic_rashi_meen, rashiDrawableRes("meen"))
        assertEquals(R.drawable.ic_rashi_meen, rashiDrawableRes("♓"))
        // English transliterated rashi values from generated English panchang
        assertEquals(R.drawable.ic_rashi_tula, rashiDrawableRes("Tula (14.59 -> Vrishchika)"))
        assertEquals(R.drawable.ic_rashi_vrushabh, rashiDrawableRes("Vrishabha (07.12 -> Mithuna)"))
        assertEquals(R.drawable.ic_rashi_kark, rashiDrawableRes("Karka"))
        assertEquals(R.drawable.ic_rashi_dhanu, rashiDrawableRes("Dhanu"))
        assertEquals(R.drawable.ic_rashi_meen, rashiDrawableRes("Meena"))
    }
}
