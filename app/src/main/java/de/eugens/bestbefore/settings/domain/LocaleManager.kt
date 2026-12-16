package de.eugens.bestbefore.settings.domain

interface LocaleManager {
    fun getCurrentLanguageCode(): String
    fun setLanguage(languageCode: String)
}
