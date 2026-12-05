package com.example.clearscript

import android.speech.tts.TextToSpeech
import java.util.Locale

enum class VoiceLanguage(val label: String, val locale: Locale) {
    ENGLISH("English", Locale("en", "IN")),
    KANNADA("Kannada", Locale("kn", "IN")),
    HINDI("Hindi", Locale("hi", "IN"))
}

fun applyVoiceLanguage(tts: TextToSpeech?, language: VoiceLanguage): String {
    if (tts == null) return "Voice engine unavailable"
    val availability = tts.isLanguageAvailable(language.locale)
    return if (availability >= TextToSpeech.LANG_AVAILABLE) {
        tts.language = language.locale
        "${language.label} voice ready"
    } else {
        tts.language = Locale("en", "IN")
        "${language.label} pack not installed; using English"
    }
}