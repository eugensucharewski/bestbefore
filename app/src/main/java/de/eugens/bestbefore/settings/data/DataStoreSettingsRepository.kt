package de.eugens.bestbefore.settings.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import de.eugens.bestbefore.Constants
import de.eugens.bestbefore.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private companion object {
        val KEY_CHECK_HOUR = intPreferencesKey("check_hour")
        val KEY_CHECK_MINUTE = intPreferencesKey("check_minute")
        val KEY_EXPIRATION_THRESHOLD = intPreferencesKey("expiration_threshold")
        val KEY_SHOW_DEBUG_INFO = booleanPreferencesKey("show_debug_info")
    }

    private val preferencesFlow: Flow<Preferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    override fun getCheckTimeFlow(): Flow<Pair<Int, Int>> {
        return preferencesFlow
            .map { preferences ->
                val hour = preferences[KEY_CHECK_HOUR] ?: 9
                val minute = preferences[KEY_CHECK_MINUTE] ?: 0
                hour to minute
            }
            .distinctUntilChanged()
    }

    override suspend fun getCheckTime(): Pair<Int, Int> {
        return getCheckTimeFlow().first()
    }

    override suspend fun saveCheckTime(hour: Int, minute: Int) {
        context.dataStore.edit { settings ->
            settings[KEY_CHECK_HOUR] = hour
            settings[KEY_CHECK_MINUTE] = minute
        }
    }

    override fun getExpirationThresholdFlow(): Flow<Int> {
        return preferencesFlow
            .map { preferences ->
                preferences[KEY_EXPIRATION_THRESHOLD] ?: Constants.UPCOMING_EXPIRATION_DAYS_THRESHOLD
            }
            .distinctUntilChanged()
    }

    override suspend fun saveExpirationThreshold(threshold: Int) {
        context.dataStore.edit { settings ->
            settings[KEY_EXPIRATION_THRESHOLD] = threshold
        }
    }

    override fun getShowDebugInfoFlow(): Flow<Boolean> {
        return preferencesFlow
            .map { preferences ->
                preferences[KEY_SHOW_DEBUG_INFO] ?: false
            }
            .distinctUntilChanged()
    }

    override suspend fun saveShowDebugInfo(showDebugInfo: Boolean) {
        context.dataStore.edit { settings ->
            settings[KEY_SHOW_DEBUG_INFO] = showDebugInfo
        }
    }
}
