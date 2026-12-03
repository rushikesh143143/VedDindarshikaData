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
        k == "mesh" || k == "♈" || k.startsWith("मेष") || (k.contains("मेष") && !k.contains("नं.")) -> R.drawable.ic_rashi_mesh
        k == "vrushabh" || k == "♉" || k.startsWith("वृषभ") || (k.contains("वृषभ") && !k.contains("नं.")) -> R.drawable.ic_rashi_vrushabh
        k == "mithun" || k == "♊" || k.startsWith("मिथुन") || (k.contains("मिथुन") && !k.contains("नं.")) -> R.drawable.ic_rashi_mithun
        k == "kark" || k == "♋" || k.startsWith("कर्क") || (k.contains("कर्क") && !k.contains("नं.")) -> R.drawable.ic_rashi_kark
        k == "simha" || k == "♌" || k.startsWith("सिंह") || (k.contains("सिंह") && !k.contains("नं.")) -> R.drawable.ic_rashi_simha
        k == "kanya" || k == "♍" || k.startsWith("कन्या") || (k.contains("कन्या") && !k.contains("नं.")) -> R.drawable.ic_rashi_kanya
        k == "tula" || k == "♎" || k.startsWith("तूळ") || k.startsWith("तुला") || ((k.contains("तूळ") || k.contains("तुला")) && !k.contains("नं.")) -> R.drawable.ic_rashi_tula
        k == "vrushchik" || k == "♏" || k.startsWith("वृश्चिक") || (k.contains("वृश्चिक") && !k.contains("नं.")) -> R.drawable.ic_rashi_vrushchik
        k == "dhanu" || k == "♐" || k.startsWith("धनू") || k.startsWith("धनु") || ((k.contains("धनू") || k.contains("धनु")) && !k.contains("नं.")) -> R.drawable.ic_rashi_dhanu
        k == "makar" || k == "♑" || k.startsWith("मकर") || (k.contains("मकर") && !k.contains("नं.")) -> R.drawable.ic_rashi_makar
        k == "kumbh" || k == "♒" || k.startsWith("कुंभ") || (k.contains("कुंभ") && !k.contains("नं.")) -> R.drawable.ic_rashi_kumbh
        k == "meen" || k == "♓" || k.startsWith("मीन") || (k.contains("मीन") && !k.contains("नं.")) -> R.drawable.ic_rashi_meen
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
