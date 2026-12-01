package com.spainleague.pokemonbuilder.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "builder_settings")

class RegulationSettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsDataStore
    private val activeRegulationKey = stringPreferencesKey("active_regulation")

    val activeRegulation: Flow<String> = store.data.map { preferences ->
        preferences[activeRegulationKey] ?: "M-C"
    }

    suspend fun setActiveRegulation(regulationId: String) {
        require(regulationId in setOf("M-A", "M-B", "M-C", "M-D"))
        store.edit { preferences ->
            preferences[activeRegulationKey] = regulationId
        }
    }
}
