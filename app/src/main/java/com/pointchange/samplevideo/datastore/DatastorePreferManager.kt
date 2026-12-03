package com.pointchange.samplevideo.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.pointchange.samplevideo.player.DefaultValue
import com.pointchange.samplevideo.ui.theme.ThemeMode
import com.pointchange.samplevideo.utils.VIDEO_EXTENSIONS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DatastorePreferManager(private val dataStore: DataStore<Preferences>) {
//    val isVideoDisplay =
//        dataStore.data.map { preferences ->
//            preferences[DataStoreKey.isVideoDisplay] ?: DataStoreKey.isVideoDisplayDefault
//        }

    fun getIsVideoDisplay(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[DataStoreKey.isVideoDisplay] ?: DataStoreKey.isVideoDisplayDefault
        }
    }

    suspend fun setIsVideoDisplay(isVideoDisplay: Boolean) {
        dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[DataStoreKey.isVideoDisplay] = isVideoDisplay
            }
        }
    }

    fun getVideoFormats(): Flow<Set<String>> {
        return dataStore.data.map { preferences ->
            preferences[DataStoreKey.videoFormat] ?: VIDEO_EXTENSIONS
        }
    }

    suspend fun setVideoFormats(formats: Set<String>) {
        dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[DataStoreKey.videoFormat] = formats
            }
        }
    }

    fun getThemeMode(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[DataStoreKey.themeMode] ?: ThemeMode.FOLLOW_SYSTEM.name
        }
    }

    suspend fun setThemeMode(themeMode: String) {
        dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[DataStoreKey.themeMode] = themeMode
            }
        }
    }

    fun getFirstPlay(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[DataStoreKey.firstPlay] ?: DefaultValue.FIRST_PLAY
        }
    }

    suspend fun setFirstPlay(firstPlay: Boolean) {
        dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[DataStoreKey.firstPlay] = firstPlay
            }
        }
    }

}