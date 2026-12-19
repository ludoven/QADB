package com.ludoven.adbtool.util

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.prefs.Preferences
import java.util.Locale

/**
 * 语言管理器，用于处理应用程序的多语言切换功能
 */
object LanguageManager {
    
    /**
     * 支持的语言枚举
     */
    enum class Language(val code: String, val displayName: String, val locale: Locale) {
        CHINESE("zh", "中文", Locale.SIMPLIFIED_CHINESE),
        ENGLISH("en", "English", Locale.ENGLISH)
    }
    
    private val preferences = Preferences.userNodeForPackage(LanguageManager::class.java)
    private const val LANGUAGE_KEY = "selected_language"

    internal fun resolve(savedCode: String?, systemLocale: Locale): Language =
        Language.entries.firstOrNull { it.code == savedCode }
            ?: if (systemLocale.language == "zh") Language.CHINESE else Language.ENGLISH

    private val _currentLanguage = MutableStateFlow(
        resolve(preferences.get(LANGUAGE_KEY, null), Locale.getDefault())
    )
    val currentLanguage: StateFlow<Language> = _currentLanguage.asStateFlow()

    fun initialize() {
        Locale.setDefault(_currentLanguage.value.locale)
    }

    fun setLanguage(language: Language) {
        preferences.put(LANGUAGE_KEY, language.code)
        // Compose resources and synchronous desktop messages must observe the same locale.
        Locale.setDefault(language.locale)
        _currentLanguage.value = language
    }

    fun getSupportedLanguages(): List<Language> = Language.entries
}

val LocalAppLanguage = staticCompositionLocalOf { LanguageManager.currentLanguage.value }
