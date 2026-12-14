package com.marathi.vedcalendar.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.marathi.vedcalendar.R

/**
 * राशी ID, नाव किंवा युनिकोड चिन्हावरून योग्य पारंपारिक रंगीत Vector Drawable रिसोर्स परत करते.
 */
@DrawableRes
fun rashiDrawableRes(key: String): Int {
    val k = key.trim().lowercase()
    return when {
        k == "mesh" || k == "aries" || k == "♈" || k.startsWith("मेष") || k.startsWith("mesh") || (k.contains("मेष") && !k.contains("नं.")) || k.contains("aries") -> R.drawable.ic_rashi_mesh
        k == "vrushabh" || k == "taurus" || k == "♉" || k.startsWith("वृषभ") || k.startsWith("vrishabh") || k.startsWith("vrushabh") || (k.contains("वृषभ") && !k.contains("नं.")) || k.contains("taurus") -> R.drawable.ic_rashi_vrushabh
        k == "mithun" || k == "gemini" || k == "♊" || k.startsWith("मिथुन") || k.startsWith("mithun") || (k.contains("मिथुन") && !k.contains("नं.")) || k.contains("gemini") -> R.drawable.ic_rashi_mithun
        k == "kark" || k == "cancer" || k == "♋" || k.startsWith("कर्क") || k.startsWith("kark") || (k.contains("कर्क") && !k.contains("नं.")) || k.contains("cancer") -> R.drawable.ic_rashi_kark
        k == "simha" || k == "leo" || k == "♌" || k.startsWith("सिंह") || k.startsWith("simha") || k.startsWith("singh") || (k.contains("सिंह") && !k.contains("नं.")) || k.contains("leo") -> R.drawable.ic_rashi_simha
        k == "kanya" || k == "virgo" || k == "♍" || k.startsWith("कन्या") || k.startsWith("kanya") || (k.contains("कन्या") && !k.contains("नं.")) || k.contains("virgo") -> R.drawable.ic_rashi_kanya
        k == "tula" || k == "libra" || k == "♎" || k.startsWith("तूळ") || k.startsWith("तुला") || k.startsWith("tula") || ((k.contains("तूळ") || k.contains("तुला")) && !k.contains("नं.")) || k.contains("libra") -> R.drawable.ic_rashi_tula
        k == "vrushchik" || k == "scorpio" || k == "♏" || k.startsWith("वृश्चिक") || k.startsWith("vrishchik") || k.startsWith("vrushchik") || (k.contains("वृश्चिक") && !k.contains("नं.")) || k.contains("scorpio") -> R.drawable.ic_rashi_vrushchik
        k == "dhanu" || k == "sagittarius" || k == "♐" || k.startsWith("धनू") || k.startsWith("धनु") || k.startsWith("dhanu") || ((k.contains("धनू") || k.contains("धनु")) && !k.contains("नं.")) || k.contains("sagittarius") -> R.drawable.ic_rashi_dhanu
        k == "makar" || k == "capricorn" || k == "♑" || k.startsWith("मकर") || k.startsWith("makar") || (k.contains("मकर") && !k.contains("नं.")) || k.contains("capricorn") -> R.drawable.ic_rashi_makar
        k == "kumbh" || k == "aquarius" || k == "♒" || k.startsWith("कुंभ") || k.startsWith("kumbh") || (k.contains("कुंभ") && !k.contains("नं.")) || k.contains("aquarius") -> R.drawable.ic_rashi_kumbh
        k == "meen" || k == "pisces" || k == "♓" || k.startsWith("मीन") || k.startsWith("meen") || (k.contains("मीन") && !k.contains("नं.")) || k.contains("pisces") -> R.drawable.ic_rashi_meen
        else -> R.drawable.ic_rashi_mesh
    }
}

@Composable
fun RashiSymbolIcon(
    rashiKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = rashiDrawableRes(rashiKey)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}
