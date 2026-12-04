package com.marathi.vedcalendar.ui.search

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import java.util.Locale

@Stable
interface SearchTtsController {
    val isSpeaking: Boolean
    fun toggleSpeak(text: String, unavailableMessage: String)
    fun stop()
}

private object NoOpSearchTtsController : SearchTtsController {
    override val isSpeaking: Boolean = false
    override fun toggleSpeak(text: String, unavailableMessage: String) = Unit
    override fun stop() = Unit
}

private class AndroidSearchTtsController(
    private val context: Context
) : SearchTtsController {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var isReady by mutableStateOf(false)
    private var isLanguageSupported by mutableStateOf(false)
    override var isSpeaking by mutableStateOf(false)
        private set

    private fun updateSpeaking(speaking: Boolean) {
        isSpeaking = speaking
    }

    fun initialize() {
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val mrResult = engine?.setLanguage(Locale.forLanguageTag("mr-IN"))
                val mrOk = (mrResult != TextToSpeech.LANG_MISSING_DATA &&
                    mrResult != TextToSpeech.LANG_NOT_SUPPORTED)
                val supported = if (mrOk) {
                    true
                } else {
                    val hiResult = engine?.setLanguage(Locale.forLanguageTag("hi-IN"))
                    (hiResult != TextToSpeech.LANG_MISSING_DATA &&
                        hiResult != TextToSpeech.LANG_NOT_SUPPORTED)
                }
                mainHandler.post {
                    isLanguageSupported = supported
                    isReady = true
                }
            }
        }.apply {
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    mainHandler.post { updateSpeaking(true) }
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post { updateSpeaking(false) }
                }

                @Deprecated("Deprecated in Java", ReplaceWith("onError(utteranceId, -1)"))
                override fun onError(utteranceId: String?) {
                    mainHandler.post { updateSpeaking(false) }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post { updateSpeaking(false) }
                }
            })
        }
    }

    override fun toggleSpeak(text: String, unavailableMessage: String) {
        if (isSpeaking) {
            stop()
        } else if (isReady && isLanguageSupported) {
            engine?.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "ved_smart_answer_${System.currentTimeMillis()}"
            )
        } else {
            Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
        }
    }

    override fun stop() {
        isSpeaking = false
        engine?.stop()
    }

    fun shutdown() {
        isSpeaking = false
        engine?.stop()
        engine?.shutdown()
        engine = null
    }
}

@Composable
fun rememberSearchTtsController(): SearchTtsController {
    val isInspectionMode = LocalInspectionMode.current
    if (isInspectionMode) {
        return NoOpSearchTtsController
    }
    val context = LocalContext.current
    val controller = remember(context) { AndroidSearchTtsController(context) }
    DisposableEffect(controller) {
        controller.initialize()
        onDispose {
            controller.shutdown()
        }
    }
    return controller
}
