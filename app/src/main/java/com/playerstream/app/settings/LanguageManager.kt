package com.playerstream.app.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

object LanguageManager {
    const val EN = "en"
    const val MS = "ms"

    fun defaultTag(deviceLanguage: String): String = if (deviceLanguage == MS) MS else EN

    /** The language the app is showing: the one chosen in Settings, else the device default rule. */
    fun current(deviceLanguage: String = Locale.getDefault().language): String {
        val chosen = AppCompatDelegate.getApplicationLocales()
        return if (chosen.isEmpty) defaultTag(deviceLanguage) else defaultTag(chosen[0]?.language ?: deviceLanguage)
    }

    fun apply(tag: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
}
