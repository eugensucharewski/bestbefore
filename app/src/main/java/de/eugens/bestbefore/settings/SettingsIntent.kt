package de.eugens.bestbefore.settings

sealed interface SettingsIntent {
    data class SetCheckTime(val hour: Int, val minute: Int) : SettingsIntent
    data class SetThreshold(val threshold: Int) : SettingsIntent
    data class SetShowDebugInfo(val enabled: Boolean) : SettingsIntent
    data class SetLanguage(val languageCode: String) : SettingsIntent
}
