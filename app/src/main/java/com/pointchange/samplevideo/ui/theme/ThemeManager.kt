package com.pointchange.samplevideo.ui.theme

import com.pointchange.samplevideo.datastore.DataStoreProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ThemeMode {
    FOLLOW_SYSTEM,
    DARK,
    LIGHT
}

object ThemeManager {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _themeMode = MutableStateFlow(ThemeMode.FOLLOW_SYSTEM)
    val themeMode = _themeMode.asStateFlow()
    fun init(themeMode: String) {
        _themeMode.value = ThemeMode.valueOf(themeMode)
    }

    fun change() {
        var i = _themeMode.value.ordinal
        _themeMode.value = ThemeMode.entries.getOrNull(++i) ?: ThemeMode.FOLLOW_SYSTEM
        scope.launch {
            DataStoreProvider.INSTANCE.setThemeMode(_themeMode.value.name)
        }
    }
}