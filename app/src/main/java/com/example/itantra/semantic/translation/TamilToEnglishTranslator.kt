package com.example.itantra.semantic.translation

class TamilToEnglishTranslator {

    private val phraseMap = linkedMapOf(
        "ஆம்புலன்ஸ் அனுப்புங்கள்" to "send an ambulance",
        "உடனடியாக அனுப்புங்கள்" to "send immediately",
        "தீ விபத்து" to "fire emergency",
        "பாதுகாப்பு எச்சரிக்கை" to "security alert",
        "உடனடியாக காலி செய்யுங்கள்" to "evacuate immediately",
        "எனக்கு உதவி வேண்டும்" to "i need help",
        "காவல்துறையை அனுப்புங்கள்" to "send police"
    )

    private val wordMap = mapOf(
        "தீ" to "fire",
        "வெள்ளம்" to "flood",
        "நிலநடுக்கம்" to "earthquake",
        "ஆபத்து" to "danger",
        "பாதுகாப்பான" to "safe",
        "உதவி" to "help",

        "ஆம்புலன்ஸ்" to "ambulance",
        "மருத்துவர்" to "doctor",
        "செவிலியர்" to "nurse",
        "மருந்து" to "medicine",
        "ஆக்ஸிஜன்" to "oxygen",

        "காவல்துறை" to "police",
        "காவல்துறையை" to "police",
        "இராணுவம்" to "army",

        "அனுப்பு" to "send",
        "அனுப்புங்கள்" to "send",
        "காலி" to "evacuate",
        "செல்" to "go",
        "வா" to "come",
        "நிறுத்து" to "stop",
        "காத்திரு" to "wait",

        "தண்ணீர்" to "water",
        "உணவு" to "food",
        "எரிபொருள்" to "fuel",
        "தங்குமிடம்" to "shelter",

        "உடனடியாக" to "immediately",
        "இப்போது" to "now",
        "விரைவில்" to "soon",

        "தயவுசெய்து" to "please",
        "எங்களுக்கு" to "we need",
        "வேண்டும்" to "need",
        "இருக்கிறது" to "is",
        "நிலைமை" to "situation",
        "இடத்தில்" to "at"
    )

    fun translate(tamilText: String): String {
        var text = tamilText.trim()

        if (text.isEmpty()) {
            return ""
        }

        // 1. Phrase-level translation first.
        // Longest phrases are replaced before individual words.
        phraseMap.entries
            .sortedByDescending { it.key.length }
            .forEach { (tamil, english) ->
                text = text.replace(tamil, english)
            }

        // 2. Word-level translation.
        val tokens = text.split(Regex("(\\s+|(?=[.,!?])|(?<=[.,!?]))"))

        val output = tokens.map { token ->
            wordMap[token] ?: token
        }

        var result = output.joinToString(" ")
            .replace(Regex("\\s+([.,!?])"), "$1")
            .replace(Regex("\\s{2,}"), " ")
            .trim()

        if (result.isNotEmpty()) {
            result = result[0].uppercase() + result.substring(1)
        }

        return result
    }
}