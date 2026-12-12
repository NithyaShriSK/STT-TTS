package com.example.itantra.tts

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import java.util.UUID

/**
 * Indian language Text-to-Speech manager for iTantra.
 *
 * Uses Android's built-in TextToSpeech engine.
 *
 * Supported languages:
 * English, Hindi, Bengali, Tamil, Telugu, Kannada,
 * Malayalam, Marathi, Gujarati, Punjabi and Urdu.
 */
enum class IndianLanguage(
    val displayName: String,
    val locale: Locale
) {
    ENGLISH_INDIA(
        "English (India)",
        Locale.forLanguageTag("en-IN")
    ),

    HINDI(
        "हिन्दी (Hindi)",
        Locale.forLanguageTag("hi-IN")
    ),

    BENGALI(
        "বাংলা (Bengali)",
        Locale.forLanguageTag("bn-IN")
    ),

    TAMIL(
        "தமிழ் (Tamil)",
        Locale.forLanguageTag("ta-IN")
    ),

    TELUGU(
        "తెలుగు (Telugu)",
        Locale.forLanguageTag("te-IN")
    ),

    KANNADA(
        "ಕನ್ನಡ (Kannada)",
        Locale.forLanguageTag("kn-IN")
    ),

    MALAYALAM(
        "മലയാളം (Malayalam)",
        Locale.forLanguageTag("ml-IN")
    ),

    MARATHI(
        "मराठी (Marathi)",
        Locale.forLanguageTag("mr-IN")
    ),

    GUJARATI(
        "ગુજરાતી (Gujarati)",
        Locale.forLanguageTag("gu-IN")
    ),

    PUNJABI(
        "ਪੰਜਾਬੀ (Punjabi)",
        Locale.forLanguageTag("pa-IN")
    ),

    URDU(
        "اردو (Urdu)",
        Locale.forLanguageTag("ur-IN")
    );

    companion object {

        /**
         * Converts language code such as:
         * "en", "hi", "ta", "te" etc.
         * into the corresponding IndianLanguage.
         */
        fun fromCode(code: String): IndianLanguage? {
            return values().firstOrNull {
                it.locale.language.equals(
                    code,
                    ignoreCase = true
                )
            }
        }
    }
}

/**
 * Callback interface for TTS status.
 */
class IndianTtsManager(
    context: Context,
    private val callback: Callback? = null
) : TextToSpeech.OnInitListener {

    interface Callback {

        fun onReady() {}

        fun onSpeechStart() {}

        fun onSpeechDone() {}

        fun onError(message: String) {}
    }

    private val appContext = context.applicationContext

    private val mainHandler =
        Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? =
        TextToSpeech(appContext, this)

    private var isReady = false

    /**
     * Stores a speak request if TTS is not ready yet.
     */
    private var pending:
            Pair<String, IndianLanguage>? = null

    /**
     * Tracks currently active utterances.
     */
    private val activeUtterances =
        mutableSetOf<String>()

    /**
     * Speech rate.
     *
     * 1.0 = normal speed
     */
    var speechRate: Float = 1.0f
        set(value) {
            field = value.coerceIn(
                0.25f,
                2.0f
            )

            tts?.setSpeechRate(field)
        }

    /**
     * Voice pitch.
     *
     * 1.0 = normal pitch
     */
    var pitch: Float = 1.0f
        set(value) {
            field = value.coerceIn(
                0.5f,
                2.0f
            )

            tts?.setPitch(field)
        }

    // ---------------------------------------------------------------------
    // TTS INITIALIZATION
    // ---------------------------------------------------------------------

    override fun onInit(status: Int) {

        if (status != TextToSpeech.SUCCESS) {

            postError(
                "Text-to-speech engine failed to start. " +
                        "Check that a TTS engine is installed."
            )

            return
        }

        tts?.apply {

            setSpeechRate(speechRate)

            setPitch(pitch)

            setOnUtteranceProgressListener(
                progressListener
            )
        }

        isReady = true

        post {
            callback?.onReady()
        }

        /**
         * If speak() was called before initialization
         * finished, process it now.
         */
        pending?.let { request ->

            pending = null

            speak(
                request.first,
                request.second
            )
        }
    }

    // ---------------------------------------------------------------------
    // LANGUAGE AVAILABILITY
    // ---------------------------------------------------------------------

    /**
     * Returns true if voice data for the selected language
     * is available on the device.
     */
    fun isLanguageAvailable(
        language: IndianLanguage
    ): Boolean {

        val engine = tts ?: return false

        return when (
            engine.isLanguageAvailable(
                language.locale
            )
        ) {

            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> true

            else -> false
        }
    }

    // ---------------------------------------------------------------------
    // SPEAK
    // ---------------------------------------------------------------------

    /**
     * Speaks the supplied text in the selected Indian language.
     *
     * Any currently playing speech is stopped first.
     */
    fun speak(
        text: String,
        language: IndianLanguage
    ) {

        val cleanedText = text.trim()

        if (cleanedText.isEmpty()) {
            return
        }

        val engine = tts

        /**
         * TTS engine is still initializing.
         * Save the request and execute it after initialization.
         */
        if (engine == null || !isReady) {

            pending =
                cleanedText to language

            return
        }

        /**
         * Select language.
         */
        val languageResult =
            engine.setLanguage(
                language.locale
            )

        /**
         * Voice data is not installed.
         */
        if (
            languageResult ==
            TextToSpeech.LANG_MISSING_DATA ||
            languageResult ==
            TextToSpeech.LANG_NOT_SUPPORTED
        ) {

            postError(
                "${language.displayName} voice " +
                        "is not installed on this device."
            )

            return
        }

        /**
         * Stop previous speech.
         */
        engine.stop()

        activeUtterances.clear()

        /**
         * Android TTS has a maximum input length.
         * Split long text into smaller chunks.
         */
        val maxLength =
            TextToSpeech.getMaxSpeechInputLength() - 100

        val chunks =
            splitIntoChunks(
                cleanedText,
                maxLength
            )

        chunks.forEachIndexed { index, chunk ->

            val utteranceId =
                UUID.randomUUID().toString()

            activeUtterances.add(
                utteranceId
            )

            val queueMode =
                if (index == 0) {
                    TextToSpeech.QUEUE_FLUSH
                } else {
                    TextToSpeech.QUEUE_ADD
                }

            engine.speak(
                chunk,
                queueMode,
                null,
                utteranceId
            )
        }
    }

    // ---------------------------------------------------------------------
    // STOP
    // ---------------------------------------------------------------------

    /**
     * Stops currently playing speech.
     */
    fun stop() {

        tts?.stop()

        activeUtterances.clear()

        post {
            callback?.onSpeechDone()
        }
    }

    // ---------------------------------------------------------------------
    // SPEAKING STATUS
    // ---------------------------------------------------------------------

    /**
     * Returns true when the TTS engine is currently speaking.
     */
    fun isSpeaking(): Boolean {

        return tts?.isSpeaking == true
    }

    // ---------------------------------------------------------------------
    // VOICE DATA INSTALLER
    // ---------------------------------------------------------------------

    /**
     * Opens the Android TTS voice-data installation screen.
     *
     * Useful when a required Indian language voice
     * is not installed.
     */
    fun openVoiceDataInstaller() {

        val intent =
            Intent(
                TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA
            ).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )
            }

        try {

            appContext.startActivity(intent)

        } catch (e: Exception) {

            postError(
                "Could not open the voice data installer."
            )
        }
    }

    // ---------------------------------------------------------------------
    // SHUTDOWN
    // ---------------------------------------------------------------------

    /**
     * Releases the TTS engine.
     *
     * Call this when the owning ViewModel/Activity
     * is destroyed.
     */
    fun shutdown() {

        tts?.stop()

        tts?.shutdown()

        tts = null

        isReady = false

        activeUtterances.clear()

        pending = null
    }

    // ---------------------------------------------------------------------
    // UTTERANCE CALLBACKS
    // ---------------------------------------------------------------------

    private val progressListener =
        object : UtteranceProgressListener() {

            override fun onStart(
                utteranceId: String?
            ) {

                post {
                    callback?.onSpeechStart()
                }
            }

            override fun onDone(
                utteranceId: String?
            ) {

                activeUtterances.remove(
                    utteranceId
                )

                if (activeUtterances.isEmpty()) {

                    post {
                        callback?.onSpeechDone()
                    }
                }
            }

            @Deprecated(
                "Deprecated in Java"
            )
            override fun onError(
                utteranceId: String?
            ) {

                activeUtterances.remove(
                    utteranceId
                )

                postError(
                    "Speech playback failed."
                )
            }

            override fun onError(
                utteranceId: String?,
                errorCode: Int
            ) {

                activeUtterances.remove(
                    utteranceId
                )

                Log.e(
                    TAG,
                    "TTS error code: $errorCode"
                )

                postError(
                    "Speech playback failed " +
                            "(code $errorCode)."
                )
            }
        }

    // ---------------------------------------------------------------------
    // TEXT CHUNKING
    // ---------------------------------------------------------------------

    /**
     * Splits long text into TTS-safe chunks.
     *
     * It first tries to split at sentence boundaries.
     * If one sentence is still too long, it is hard-split.
     */
    private fun splitIntoChunks(
        text: String,
        maxLength: Int
    ): List<String> {

        if (text.length <= maxLength) {
            return listOf(text)
        }

        val sentences =
            text.split(
                Regex(
                    "(?<=[.!?।॥])\\s*"
                )
            ).filter {
                it.isNotBlank()
            }

        val chunks =
            mutableListOf<String>()

        val current =
            StringBuilder()

        for (sentence in sentences) {

            if (
                current.length +
                sentence.length +
                1 > maxLength &&
                current.isNotEmpty()
            ) {

                chunks.add(
                    current.toString().trim()
                )

                current.clear()
            }

            if (sentence.length > maxLength) {

                sentence
                    .chunked(maxLength)
                    .forEach {
                        chunks.add(it)
                    }

            } else {

                current
                    .append(sentence)
                    .append(' ')
            }
        }

        if (current.isNotBlank()) {

            chunks.add(
                current.toString().trim()
            )
        }

        return chunks
    }

    // ---------------------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------------------

    private fun post(
        block: () -> Unit
    ) {

        mainHandler.post(block)
    }

    private fun postError(
        message: String
    ) {

        mainHandler.post {

            callback?.onError(message)
        }
    }

    private companion object {

        const val TAG =
            "IndianTtsManager"
    }
}