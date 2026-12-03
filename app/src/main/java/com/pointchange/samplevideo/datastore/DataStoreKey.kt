package com.pointchange.samplevideo.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

object DataStoreKey {
    val isVideoDisplay = booleanPreferencesKey("isVideoDisplay")
    val isVideoDisplayDefault = false

    val videoFormat= stringSetPreferencesKey("videoFormat")
    val themeMode= stringPreferencesKey("themeMode")
    val firstPlay= booleanPreferencesKey("firstPlay")

}