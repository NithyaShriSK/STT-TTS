package com.example.itantra.translator

import android.content.Context
import android.util.Log

class TamilTranslationTest(
    private val context: Context
) {

    fun runTest() {
        val translator = TamilToEnglishTranslator(context)

        try {
            val tamilText = "வணக்கம்"

            val englishText = translator.translate(tamilText)

            Log.d(
                "TamilTranslationTest",
                "Tamil: $tamilText"
            )

            Log.d(
                "TamilTranslationTest",
                "English: $englishText"
            )

        } finally {
            translator.close()
        }
    }
}