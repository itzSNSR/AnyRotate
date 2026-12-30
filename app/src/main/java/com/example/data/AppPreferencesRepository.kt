package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.RotationMode
import com.example.model.SystemRotationSnapshot
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.anyRotateDataStore: DataStore<Preferences> by preferencesDataStore(name = "anyrotate_prefs")

data class AppPreferences(
    val desiredActive: Boolean = false,
    val selectedMode: RotationMode = RotationMode.REVERSE_PORTRAIT,
    val startOnBoot: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val savedOriginalRotation: SystemRotationSnapshot? = null,
    val lastWrittenRotation: SystemRotationSnapshot? = null,
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val DESIRED_ACTIVE = booleanPreferencesKey("desired_active")
        val SELECTED_MODE = stringPreferencesKey("selected_mode")
        val START_ON_BOOT = booleanPreferencesKey("start_on_boot")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAS_SAVED_ORIG = booleanPreferencesKey("has_saved_orig")
        val SAVED_ORIG_ACCEL = intPreferencesKey("saved_orig_accel")
        val SAVED_ORIG_USER_ROT = intPreferencesKey("saved_orig_user_rot")
        val HAS_LAST_WRITTEN = booleanPreferencesKey("has_last_written")
        val LAST_WRITTEN_ACCEL = intPreferencesKey("last_written_accel")
        val LAST_WRITTEN_USER_ROT = intPreferencesKey("last_written_user_rot")
    }

    val preferences: Flow<AppPreferences> = context.anyRotateDataStore.data.map { prefs ->
        val orig = if (prefs[Keys.HAS_SAVED_ORIG] == true) {
            SystemRotationSnapshot(
                accelerometerRotation = prefs[Keys.SAVED_ORIG_ACCEL] ?: 1,
                userRotation = prefs[Keys.SAVED_ORIG_USER_ROT] ?: 0,
            )
        } else {
            null
        }
        val written = if (prefs[Keys.HAS_LAST_WRITTEN] == true) {
            SystemRotationSnapshot(
                accelerometerRotation = prefs[Keys.LAST_WRITTEN_ACCEL] ?: 0,
                userRotation = prefs[Keys.LAST_WRITTEN_USER_ROT] ?: 2,
            )
        } else {
            null
        }
        AppPreferences(
            desiredActive = prefs[Keys.DESIRED_ACTIVE] ?: false,
            selectedMode = RotationMode.fromStored(prefs[Keys.SELECTED_MODE]),
            startOnBoot = prefs[Keys.START_ON_BOOT] ?: true,
            themeMode = ThemeMode.fromStored(prefs[Keys.THEME_MODE]),
            savedOriginalRotation = orig,
            lastWrittenRotation = written,
        )
    }

    suspend fun current(): AppPreferences = preferences.first()

    suspend fun setDesiredActive(active: Boolean) {
        context.anyRotateDataStore.edit { it[Keys.DESIRED_ACTIVE] = active }
    }

    suspend fun setSelectedMode(mode: RotationMode) {
        context.anyRotateDataStore.edit { it[Keys.SELECTED_MODE] = mode.name }
    }

    suspend fun setStartOnBoot(enabled: Boolean) {
        context.anyRotateDataStore.edit { it[Keys.START_ON_BOOT] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.anyRotateDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun saveOriginalRotation(snapshot: SystemRotationSnapshot) {
        context.anyRotateDataStore.edit {
            it[Keys.HAS_SAVED_ORIG] = true
            it[Keys.SAVED_ORIG_ACCEL] = snapshot.accelerometerRotation
            it[Keys.SAVED_ORIG_USER_ROT] = snapshot.userRotation
        }
    }

    suspend fun saveLastWrittenRotation(snapshot: SystemRotationSnapshot?) {
        context.anyRotateDataStore.edit {
            if (snapshot == null) {
                it[Keys.HAS_LAST_WRITTEN] = false
            } else {
                it[Keys.HAS_LAST_WRITTEN] = true
                it[Keys.LAST_WRITTEN_ACCEL] = snapshot.accelerometerRotation
                it[Keys.LAST_WRITTEN_USER_ROT] = snapshot.userRotation
            }
        }
    }

    suspend fun clearRotationSnapshots() {
        context.anyRotateDataStore.edit {
            it[Keys.HAS_SAVED_ORIG] = false
            it[Keys.HAS_LAST_WRITTEN] = false
        }
    }
}
