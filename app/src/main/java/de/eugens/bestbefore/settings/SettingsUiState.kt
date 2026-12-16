package de.eugens.bestbefore.settings

import androidx.compose.runtime.Immutable
import de.eugens.bestbefore.Constants

@Immutable
data class SettingsUiState(
    val checkHour: Int = 9,
    val checkMinute: Int = 0,
    val expirationThreshold: Int = Constants.UPCOMING_EXPIRATION_DAYS_THRESHOLD,
    val showDebugInfo: Boolean = false,
    val currentLanguageCode: String = ""
)
