package com.marathi.vedcalendar.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.util.WhatsAppShareHelper

private val KalnirnayPrimaryBlue = Color(0xFF1E40AF)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)

/**
 * Top Bar मधील शेअर आयकॉनवर क्लिक केल्यावर उघडणारा व्हॉट्सॲप शेअर डायलॉग
 */
@Composable
fun TopBarShareDialog(
    shareText: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var isUnsavedSectionExpanded by remember { mutableStateOf(false) }
    var mobileNumber by remember { mutableStateOf("") }

    val cleanDigits = remember(mobileNumber) {
        mobileNumber.filter { it in '0'..'9' }
    }

    val isValidLength = cleanDigits.length == 10
    val isValidStart = cleanDigits.isEmpty() || cleanDigits[0] in '6'..'9'
    val isValidNumber = isValidLength && isValidStart

    val errEnglishDigits = stringResource(R.string.share_err_english_digits)
    val errInvalidStart = stringResource(R.string.share_err_invalid_start)
    val errIncomplete = stringResource(R.string.share_err_incomplete, cleanDigits.length)
    val shareChooserTitle = stringResource(R.string.app_share_chooser_title)

    val errorMessage = remember(mobileNumber, cleanDigits, isValidLength, isValidStart, errEnglishDigits, errInvalidStart, errIncomplete) {
        when {
            mobileNumber.isEmpty() -> null
            mobileNumber.any { it !in '0'..'9' } -> errEnglishDigits
            !isValidStart -> errInvalidStart
            cleanDigits.length < 10 -> errIncomplete
            else -> null
        }
    }

    com.marathi.vedcalendar.util.ProvideLocalizedContext {
        Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row (Title & Close Button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.share_dialog_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Subtitle
                Text(
                    text = stringResource(R.string.share_dialog_subtitle),
                    fontSize = 12.5.sp,
                    color = TextMuted,
                    lineHeight = 17.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // १. बटण १: व्हॉट्सॲपवर डायरेक्ट शेअर करा
                Button(
                    onClick = {
                        WhatsAppShareHelper.shareTextToWhatsApp(
                            context = context,
                            shareText = shareText,
                            chooserTitle = shareChooserTitle
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.share_btn_direct_whatsapp),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // २. बटण २: नंबर सेव्ह नसल्यावर शेअर करा
                Button(
                    onClick = {
                        isUnsavedSectionExpanded = !isUnsavedSectionExpanded
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (isUnsavedSectionExpanded) R.string.share_btn_hide_box
                            else R.string.share_btn_unsaved_number
                        ),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // एक्सपँडेड इनपुट बॉक्स सेक्‍शन (बटण २ दाबल्यावर उघडणारा भाग)
                AnimatedVisibility(
                    visible = isUnsavedSectionExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.share_enter_mobile_label),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )

                        // 📱 इनपुट बॉक्सेस (Row)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // लहान +91 बॉक्स (बाय-डिफॉल्ट)
                            Box(
                                modifier = Modifier
                                    .height(52.dp)
                                    .width(62.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+91",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }

                            // मोठा १० अंकी नंबर इनपुट बॉक्स (इंग्रजी अंकात)
                            OutlinedTextField(
                                value = mobileNumber,
                                onValueChange = { input ->
                                    val englishDigitsOnly = input.filter { it in '0'..'9' }
                                    if (englishDigitsOnly.length <= 10) {
                                        mobileNumber = englishDigitsOnly
                                    }
                                },
                                isError = errorMessage != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.share_mobile_hint),
                                        fontSize = 13.5.sp,
                                        color = Color.Gray
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            val clipText = clipboardManager.getText()?.text ?: ""
                                            val digits = clipText.filter { it in '0'..'9' }
                                            if (digits.isNotEmpty()) {
                                                mobileNumber = digits.takeLast(10)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentPaste,
                                            contentDescription = stringResource(R.string.share_paste_desc),
                                            tint = TextMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = KalnirnayPrimaryBlue,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    errorBorderColor = Color(0xFFDC2626)
                                )
                            )
                        }

                        // ❌ रेड कलरमध्ये एरर मेसेज दाखवणे
                        AnimatedVisibility(
                            visible = errorMessage != null,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                color = Color(0xFFDC2626),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, start = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 🚀 "पाठवा" (Send) बटण
                        Button(
                            onClick = {
                                if (isValidNumber) {
                                    WhatsAppShareHelper.shareTextToUnsavedNumber(
                                        context = context,
                                        mobileNumber = cleanDigits,
                                        shareText = shareText
                                    )
                                    onDismiss()
                                }
                            },
                            enabled = isValidNumber,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KalnirnayPrimaryBlue,
                                disabledContainerColor = Color(0xFFE2E8F0)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = null,
                                tint = if (isValidNumber) Color.White else Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.share_btn_send),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isValidNumber) Color.White else Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 💡 तळाशी टीप
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFEF3C7))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.share_india_note),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF92400E),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
    }
}
