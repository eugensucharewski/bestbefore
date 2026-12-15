package de.eugens.bestbefore.settings

import app.cash.turbine.test
import de.eugens.bestbefore.MainDispatcherRule
import de.eugens.bestbefore.settings.domain.LocaleManager
import de.eugens.bestbefore.settings.domain.repository.SettingsRepository
import de.eugens.bestbefore.worker.ExpirationWorkScheduler
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: SettingsViewModel
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)
    private val workScheduler: ExpirationWorkScheduler = mockk(relaxed = true)
    private val localeManager: LocaleManager = mockk(relaxed = true)

    private val checkTimeFlow = MutableStateFlow(9 to 0)
    private val thresholdFlow = MutableStateFlow(2)
    private val showDebugInfoFlow = MutableStateFlow(false)

    @Before
    fun setUp() {
        every { settingsRepository.getCheckTimeFlow() } returns checkTimeFlow
        every { settingsRepository.getExpirationThresholdFlow() } returns thresholdFlow
        every { settingsRepository.getShowDebugInfoFlow() } returns showDebugInfoFlow
        every { localeManager.getCurrentLanguageCode() } returns "en"

        viewModel = SettingsViewModel(settingsRepository, workScheduler, localeManager)
    }

    @Test
    fun `initial state has showDebugInfo unchecked by default`() = runTest {
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(9, state.checkHour)
            assertEquals(0, state.checkMinute)
            assertEquals(2, state.expirationThreshold)
            assertFalse(state.showDebugInfo)
            assertEquals("en", state.currentLanguageCode)
        }
    }

    @Test
    fun `SetCheckTime intent calls workScheduler`() = runTest {
        // When
        viewModel.onAction(SettingsIntent.SetCheckTime(10, 30))

        // Then
        coVerify { workScheduler.scheduleDailyCheck(10, 30) }
    }

    @Test
    fun `SetThreshold intent validates and calls repository`() = runTest {
        // When
        viewModel.onAction(SettingsIntent.SetThreshold(5))
        // Then
        coVerify { settingsRepository.saveExpirationThreshold(5) }

        // When
        viewModel.onAction(SettingsIntent.SetThreshold(0)) // Invalid input
        // Then
        coVerify(exactly = 0) { settingsRepository.saveExpirationThreshold(0) }
    }

    @Test
    fun `SetShowDebugInfo intent persists value in repository`() = runTest {
        // When
        viewModel.onAction(SettingsIntent.SetShowDebugInfo(true))
        // Then
        coVerify { settingsRepository.saveShowDebugInfo(true) }

        // When
        viewModel.onAction(SettingsIntent.SetShowDebugInfo(false))
        // Then
        coVerify { settingsRepository.saveShowDebugInfo(false) }
    }

    @Test
    fun `state reactively updates when showDebugInfo flow changes`() = runTest {
        viewModel.state.test {
            assertFalse(awaitItem().showDebugInfo)

            showDebugInfoFlow.value = true
            assertTrue(awaitItem().showDebugInfo)

            showDebugInfoFlow.value = false
            assertFalse(awaitItem().showDebugInfo)
        }
    }

    @Test
    fun `SetLanguage intent delegates to localeManager and updates state`() = runTest {
        viewModel.state.test {
            assertEquals("en", awaitItem().currentLanguageCode)

            viewModel.onAction(SettingsIntent.SetLanguage("de"))

            verify { localeManager.setLanguage("de") }
            assertEquals("de", awaitItem().currentLanguageCode)
        }
    }
}
