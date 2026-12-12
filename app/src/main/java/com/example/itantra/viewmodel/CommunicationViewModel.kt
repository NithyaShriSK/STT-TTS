package com.example.itantra.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.itantra.communication.SocketManager
import com.example.itantra.semantic.SemanticCommunication
import com.example.itantra.stt.SherpaWhisperStt
import com.example.itantra.tts.IndianLanguage
import com.example.itantra.tts.IndianTtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.itantra.model.ChatMessage
import kotlinx.coroutines.flow.asStateFlow

class CommunicationViewModel(
    application: Application
) : AndroidViewModel(application) {

    // ---------------------------------------------------------------------
    // STT
    // ---------------------------------------------------------------------

    private val sttEngine =
        SherpaWhisperStt(
            application.applicationContext
        )

    // ---------------------------------------------------------------------
    // SEMANTIC COMMUNICATION
    // ---------------------------------------------------------------------

    private val semanticCommunication =
        SemanticCommunication()

    // ---------------------------------------------------------------------
    // SOCKET
    // ---------------------------------------------------------------------

    private val socketManager =
        SocketManager.getInstance()

    // ---------------------------------------------------------------------
    // TTS
    // ---------------------------------------------------------------------

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages = _chatMessages.asStateFlow()
    private val ttsManager =
        IndianTtsManager(
            application.applicationContext,
            object : IndianTtsManager.Callback {

                override fun onReady() {
                    _ttsReady.value = true
                    _ttsError.value = ""
                }

                override fun onSpeechStart() {
                    _isSpeaking.value = true
                }

                override fun onSpeechDone() {
                    _isSpeaking.value = false
                }

                override fun onError(
                    message: String
                ) {

                    _isSpeaking.value = false

                    _ttsError.value = message
                }
            }
        )

    // ---------------------------------------------------------------------
    // TRANSCRIPTION RESULT
    // ---------------------------------------------------------------------

    private val _transcriptionResult =
        MutableStateFlow("")

    val transcriptionResult:
            StateFlow<String> =
        _transcriptionResult

    // ---------------------------------------------------------------------
    // SEMANTIC / TRANSLATED RESULT
    // ---------------------------------------------------------------------

    private val _semanticResult =
        MutableStateFlow("")

    val semanticResult:
            StateFlow<String> =
        _semanticResult

    // ---------------------------------------------------------------------
    // ENCODED PACKET
    // ---------------------------------------------------------------------

    private val _encodedPacket =
        MutableStateFlow<ByteArray?>(null)

    val encodedPacket:
            StateFlow<ByteArray?> =
        _encodedPacket

    // ---------------------------------------------------------------------
    // PROCESSING STATE
    // ---------------------------------------------------------------------

    private val _isProcessing =
        MutableStateFlow(false)

    val isProcessing:
            StateFlow<Boolean> =
        _isProcessing

    // ---------------------------------------------------------------------
    // TTS READY STATE
    // ---------------------------------------------------------------------

    private val _ttsReady =
        MutableStateFlow(false)

    val ttsReady:
            StateFlow<Boolean> =
        _ttsReady

    // ---------------------------------------------------------------------
    // TTS SPEAKING STATE
    // ---------------------------------------------------------------------

    private val _isSpeaking =
        MutableStateFlow(false)

    val isSpeaking:
            StateFlow<Boolean> =
        _isSpeaking

    // ---------------------------------------------------------------------
    // TTS ERROR
    // ---------------------------------------------------------------------

    private val _ttsError =
        MutableStateFlow("")

    val ttsError:
            StateFlow<String> =
        _ttsError

    // ---------------------------------------------------------------------
    // INITIALIZATION
    // ---------------------------------------------------------------------

    init {

        /**
         * Initialize Sherpa STT model.
         *
         * Current project input language is Tamil.
         */
        viewModelScope.launch {

            sttEngine.initModel(
                languageCode = "ta"
            )
        }

        /**
         * Listen for binary packets received
         * from another iTantra device.
         */
        viewModelScope.launch {

            socketManager.receivedPackets.collectLatest { packet ->

                processReceivedPacket(packet)
            }
        }
    }

    // ---------------------------------------------------------------------
    // PROCESS PTT AUDIO
    // ---------------------------------------------------------------------

    /**
     * Called when the user finishes a PTT recording.
     *
     * Flow:
     *
     * PCM audio
     *      ↓
     * STT
     *      ↓
     * text
     *      ↓
     * semantic processing
     *      ↓
     * encoded packet
     */
    fun sendTextMessage(text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            try {
                android.util.Log.d(
                    "CommunicationVM",
                    "Sending text: $text"
                )

                val result =
                    semanticCommunication.processAndEncode(
                        text = text,
                        sourceLang = "en"
                    )

                android.util.Log.d(
                    "CommunicationVM",
                    "Encoded packet size: ${result.packet.size}"
                )

                _semanticResult.value =
                    result.reconstructedText

                _encodedPacket.value =
                    result.packet
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    text = text,
                    isSentByMe = true
                )
                socketManager.sendPacket(
                    result.packet
                )

            } catch (e: Exception) {

                android.util.Log.e(
                    "CommunicationVM",
                    "Send failed",
                    e
                )

                _semanticResult.value =
                    "Unable to send message"
            }
        }
    }
    fun processPttAudio(pcmAudioBytes: ByteArray) {
        viewModelScope.launch {
            _isProcessing.value = true

            try {
                val text = sttEngine.transcribe(pcmAudioBytes)

                _transcriptionResult.value = text

                if (text.isBlank()) {
                    _semanticResult.value = "No speech detected"
                    return@launch
                }

                val result =
                    semanticCommunication.processAndEncode(
                        text = text,
                        sourceLang = "ta"
                    )

                _semanticResult.value = result.reconstructedText
                _encodedPacket.value = result.packet

                // Automatically send PTT message
                socketManager.sendPacket(result.packet)

                // Add to local chat
                _chatMessages.value =
                    _chatMessages.value + ChatMessage(
                        text = text,
                        isSentByMe = true
                    )

            } catch (e: Exception) {
                android.util.Log.e(
                    "CommunicationVM",
                    "PTT processing failed",
                    e
                )

                _semanticResult.value =
                    "Unable to process speech"

            } finally {
                _isProcessing.value = false
            }
        }
    }
    // ---------------------------------------------------------------------
    // PROCESS RECEIVED PACKET
    // ---------------------------------------------------------------------

    /**
     * Decodes an incoming semantic packet
     * and reconstructs the text.
     */
    fun processReceivedPacket(packet: ByteArray) {
        viewModelScope.launch {
            try {
                android.util.Log.d(
                    "CommunicationVM",
                    "Received packet: ${packet.size} bytes"
                )

                val text =
                    semanticCommunication.decodeAndReconstruct(
                        packet
                    )

                android.util.Log.d(
                    "CommunicationVM",
                    "Decoded message: $text"
                )

                if (text.isNotBlank()) {

                    _semanticResult.value = text

                    _chatMessages.value =
                        _chatMessages.value + ChatMessage(
                            text = text,
                            isSentByMe = false
                        )
                }

            } catch (e: Exception) {

                android.util.Log.e(
                    "CommunicationVM",
                    "Decode failed",
                    e
                )

                _semanticResult.value =
                    "Unable to decode message"
            }
        }
    }

    // ---------------------------------------------------------------------
    // SEND SEMANTIC PACKET
    // ---------------------------------------------------------------------

    /**
     * Sends the most recently encoded semantic
     * packet to the connected device.
     */
    fun sendSemanticPacket() {

        val packet =
            _encodedPacket.value
                ?: return

        socketManager.sendPacket(
            packet
        )
    }

    // ---------------------------------------------------------------------
    // TEXT TO SPEECH
    // ---------------------------------------------------------------------

    /**
     * Speaks the translated/reconstructed text.
     *
     * Example:
     *
     * speakTranslation(
     *     "வணக்கம்",
     *     "ta"
     * )
     */
    fun speakTranslation(text: String, languageCode: String) {
        if (text.isBlank()) {
            _ttsError.value = "Nothing to speak"
            return
        }

        val language = IndianLanguage.fromCode(languageCode)

        if (language == null) {
            _ttsError.value = "Unsupported language: $languageCode"
            return
        }

        if (!ttsManager.isLanguageAvailable(language)) {
            _ttsError.value = "TTS voice is not installed for $languageCode"
            return
        }

        _ttsError.value = ""
        ttsManager.speak(
            text = text,
            language = language
        )
    }

    // ---------------------------------------------------------------------
    // SPEAK USING INDIAN LANGUAGE ENUM
    // ---------------------------------------------------------------------

    /**
     * Alternative helper when the UI already knows
     * the IndianLanguage value.
     */
    fun speakTranslation(
        text: String,
        language: IndianLanguage
    ) {

        _ttsError.value = ""

        ttsManager.speak(
            text = text,
            language = language
        )
    }

    // ---------------------------------------------------------------------
    // STOP TTS
    // ---------------------------------------------------------------------

    /**
     * Stops currently playing translation voice.
     */
    fun stopSpeaking() {

        ttsManager.stop()

        _isSpeaking.value =
            false
    }

    // ---------------------------------------------------------------------
    // CHECK LANGUAGE AVAILABILITY
    // ---------------------------------------------------------------------

    /**
     * Checks whether the selected language's
     * voice data is installed on the device.
     */
    fun isTtsLanguageAvailable(
        languageCode: String
    ): Boolean {

        val language =
            IndianLanguage.fromCode(
                languageCode
            )
                ?: return false

        return ttsManager.isLanguageAvailable(
            language
        )
    }

    // ---------------------------------------------------------------------
    // OPEN TTS VOICE INSTALLER
    // ---------------------------------------------------------------------

    /**
     * Opens Android's TTS voice-data installer.
     */
    fun openTtsVoiceDataInstaller() {

        ttsManager.openVoiceDataInstaller()
    }

    // ---------------------------------------------------------------------
    // CLEAR TTS ERROR
    // ---------------------------------------------------------------------

    fun clearTtsError() {

        _ttsError.value = ""
    }

    // ---------------------------------------------------------------------
    // VIEWMODEL CLEANUP
    // ---------------------------------------------------------------------

    override fun onCleared() {

        ttsManager.shutdown()

        sttEngine.release()

        super.onCleared()
    }
}