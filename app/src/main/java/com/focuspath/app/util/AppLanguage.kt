package com.focuspath.app.util

import android.content.Context
import java.util.Locale

object AppLanguage {
    const val PREF_KEY = "app_language"

    val SUPPORTED = listOf(
        "tr", "en", "es", "de", "fr", "it", "pt",
        "ru", "ar", "zh", "ja", "ko", "hi", "nl", "pl"
    )

    val LANGUAGE_NAMES: Map<String, String> = mapOf(
        "tr" to "Türkçe",
        "en" to "English",
        "es" to "Español",
        "de" to "Deutsch",
        "fr" to "Français",
        "it" to "Italiano",
        "pt" to "Português",
        "ru" to "Русский",
        "ar" to "العربية",
        "zh" to "中文",
        "ja" to "日本語",
        "ko" to "한국어",
        "hi" to "हिन्दी",
        "nl" to "Nederlands",
        "pl" to "Polski"
    )

    val LANGUAGE_FLAGS: Map<String, String> = mapOf(
        "tr" to "🇹🇷",
        "en" to "🇬🇧",
        "es" to "🇪🇸",
        "de" to "🇩🇪",
        "fr" to "🇫🇷",
        "it" to "🇮🇹",
        "pt" to "🇧🇷",
        "ru" to "🇷🇺",
        "ar" to "🇸🇦",
        "zh" to "🇨🇳",
        "ja" to "🇯🇵",
        "ko" to "🇰🇷",
        "hi" to "🇮🇳",
        "nl" to "🇳🇱",
        "pl" to "🇵🇱"
    )

    fun deviceDefault(): String = Locale.getDefault().language.let { if (it in SUPPORTED) it else "en" }

    fun current(context: Context): String =
        context.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE).getString(PREF_KEY, null) ?: deviceDefault()

    fun t(code: String, key: String): String = AppStrings.get(code, key)

    fun tt(code: String, tr: String, en: String): String {
        AppStrings.tByEn(code, en)?.let { return it }
        return if (code == "tr") tr else en
    }

    fun pick(code: String, tr: String, en: String, es: String = en): String {
        AppStrings.tByEn(code, en)?.let { return it }
        return when (code) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }

    fun locale(code: String): Locale = when (code) {
        "en" -> Locale.ENGLISH
        "es" -> Locale("es")
        "de" -> Locale("de")
        "fr" -> Locale("fr")
        "it" -> Locale("it")
        "pt" -> Locale("pt")
        "ru" -> Locale("ru")
        "ar" -> Locale("ar")
        "zh" -> Locale("zh")
        "ja" -> Locale("ja")
        "ko" -> Locale("ko")
        "hi" -> Locale("hi")
        "nl" -> Locale("nl")
        "pl" -> Locale("pl")
        else -> Locale("tr")
    }
}
