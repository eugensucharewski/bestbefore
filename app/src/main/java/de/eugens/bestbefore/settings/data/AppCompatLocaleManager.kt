package de.eugens.bestbefore.settings.data

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import de.eugens.bestbefore.settings.domain.LocaleManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppCompatLocaleManager @Inject constructor() : LocaleManager {

    override fun getCurrentLanguageCode(): String {
        return AppCompatDelegate.getApplicationLocales().toLanguageTags()
    }

    override fun setLanguage(languageCode: String) {
        val appLocale = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }
}
