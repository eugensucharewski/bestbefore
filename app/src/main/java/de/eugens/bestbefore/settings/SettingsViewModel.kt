package de.eugens.bestbefore.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.eugens.bestbefore.settings.domain.LocaleManager
import de.eugens.bestbefore.settings.domain.repository.SettingsRepository
import de.eugens.bestbefore.worker.ExpirationWorkScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val workScheduler: ExpirationWorkScheduler,
    private val localeManager: LocaleManager
) : ViewModel() {

    private val initialLanguageCode = localeManager.getCurrentLanguageCode()
    private val _currentLanguageCode = MutableStateFlow(initialLanguageCode)

    val state: StateFlow<SettingsUiState> = combine(
        settingsRepository.getCheckTimeFlow(),
        settingsRepository.getExpirationThresholdFlow(),
        settingsRepository.getShowDebugInfoFlow(),
        _currentLanguageCode
    ) { (hour, minute), threshold, showDebugInfo, languageCode ->
        SettingsUiState(
            checkHour = hour,
            checkMinute = minute,
            expirationThreshold = threshold,
            showDebugInfo = showDebugInfo,
            currentLanguageCode = languageCode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(currentLanguageCode = initialLanguageCode)
    )

    fun onAction(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SetCheckTime -> setCheckTime(intent.hour, intent.minute)
            is SettingsIntent.SetThreshold -> setThreshold(intent.threshold)
            is SettingsIntent.SetShowDebugInfo -> setShowDebugInfo(intent.enabled)
            is SettingsIntent.SetLanguage -> setLanguage(intent.languageCode)
        }
    }

    private fun setCheckTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            workScheduler.scheduleDailyCheck(hour, minute)
        }
    }

    private fun setThreshold(newThreshold: Int) {
        if (newThreshold < 1) return
        viewModelScope.launch {
            settingsRepository.saveExpirationThreshold(newThreshold)
        }
    }

    private fun setShowDebugInfo(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveShowDebugInfo(enabled)
        }
    }

    private fun setLanguage(languageCode: String) {
        localeManager.setLanguage(languageCode)
        _currentLanguageCode.value = languageCode
    }
}
