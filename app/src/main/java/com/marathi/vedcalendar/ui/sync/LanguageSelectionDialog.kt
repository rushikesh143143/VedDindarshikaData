package com.marathi.vedcalendar.ui.sync

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.util.LanguageManager
import com.marathi.vedcalendar.util.ProvideLocalizedContext

data class LanguageDialogStrings(
    val title: String,
    val subtitle: String,
    val continueLabel: String
)

data class LanguageDialogOption(
    val langCode: String,
    val badgeText: String,
    val title: String,
    val subtitle: String
)

object LanguageDialogConfig {
    const val ONBOARDING_TITLE_EN = "Choose Your Language"
    const val ONBOARDING_SUBTITLE_EN = "Select your preferred language"
    const val ONBOARDING_CONTINUE_EN = "Continue"

    fun resolveStrings(
        forceEnglishUi: Boolean,
        localizedTitle: String,
        localizedSubtitle: String,
        localizedContinue: String
    ): LanguageDialogStrings {
        return if (forceEnglishUi) {
            LanguageDialogStrings(
                title = ONBOARDING_TITLE_EN,
                subtitle = ONBOARDING_SUBTITLE_EN,
                continueLabel = ONBOARDING_CONTINUE_EN
            )
        } else {
            LanguageDialogStrings(
                title = localizedTitle,
                subtitle = localizedSubtitle,
                continueLabel = localizedContinue
            )
        }
    }

    fun getOrderedOptions(
        isEnglishEnabled: Boolean = true,
        isHindiEnabled: Boolean = true
    ): List<LanguageDialogOption> = buildList {
        add(
            LanguageDialogOption(
                langCode = LanguageManager.LANG_MARATHI,
                badgeText = "मरा",
                title = "मराठी (Marathi)",
                subtitle = "पारंपारिक मराठी दिनदर्शिका व पंचांग"
            )
        )
        if (isEnglishEnabled) {
            add(
                LanguageDialogOption(
                    langCode = LanguageManager.LANG_ENGLISH,
                    badgeText = "EN",
                    title = "English",
                    subtitle = "Calendar, Panchang & Festivals in English"
                )
            )
        }
        if (isHindiEnabled) {
            add(
                LanguageDialogOption(
                    langCode = LanguageManager.LANG_HINDI,
                    badgeText = "हिं",
                    title = "हिन्दी (Hindi)",
                    subtitle = "पावन हिन्दी पंचांग व त्यौहार"
                )
            )
        }
    }
}

/**
 * स्प्लॅश स्क्रीननंतर किंवा सेटिंग्जमधून भाषा निवडण्यासाठी संवाद बॉक्स (English / मराठी / हिन्दी)
 */
@Composable
fun LanguageSelectionDialog(
    initialLang: String = LanguageManager.LANG_ENGLISH,
    dismissible: Boolean = false,
    forceEnglishUi: Boolean = !dismissible,
    onDismiss: () -> Unit = {},
    onLanguageConfirmed: (String) -> Unit
) {
    val isEnglishEnabled = com.marathi.vedcalendar.util.FeatureFlags.isEnglishLanguageEnabled
    val isHindiEnabled = com.marathi.vedcalendar.util.FeatureFlags.isHindiLanguageEnabled
    val options = remember(isEnglishEnabled, isHindiEnabled) {
        LanguageDialogConfig.getOrderedOptions(isEnglishEnabled, isHindiEnabled)
    }
    var selectedLang by remember(initialLang, options) {
        val validInitial = if (options.any { it.langCode == initialLang }) initialLang
        else options.firstOrNull()?.langCode ?: LanguageManager.LANG_MARATHI
        mutableStateOf(validInitial)
    }

    val dialogLang = if (forceEnglishUi) LanguageManager.LANG_ENGLISH else LanguageManager.currentLangState
    ProvideLocalizedContext(langCode = dialogLang) {
        val strings = LanguageDialogConfig.resolveStrings(
            forceEnglishUi = forceEnglishUi,
            localizedTitle = stringResource(R.string.lang_dialog_title),
            localizedSubtitle = stringResource(R.string.lang_dialog_subtitle),
            localizedContinue = stringResource(R.string.lang_dialog_continue)
        )

        Dialog(
            onDismissRequest = { if (dismissible) onDismiss() },
            properties = DialogProperties(
                dismissOnBackPress = dismissible,
                dismissOnClickOutside = dismissible,
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(VedPrimaryMaroon.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = VedPrimaryMaroon,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E293B),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = strings.subtitle,
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                options.forEachIndexed { index, option ->
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    LanguageOptionCard(
                        badgeText = option.badgeText,
                        title = option.title,
                        subtitle = option.subtitle,
                        isSelected = selectedLang == option.langCode,
                        onClick = { selectedLang = option.langCode }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onLanguageConfirmed(selectedLang) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VedPrimaryMaroon)
                ) {
                    Text(
                        text = strings.continueLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                if (dismissible) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.btn_cancel),
                            fontSize = 13.5.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun LanguageOptionCard(
    badgeText: String,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFFFFFBEB) else Color(0xFFF8FAFC),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) VedPrimaryMaroon else Color(0xFFE2E8F0)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) VedPrimaryMaroon else Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) Color.White else Color(0xFF334155)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) VedPrimaryMaroon else Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = VedPrimaryMaroon,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
