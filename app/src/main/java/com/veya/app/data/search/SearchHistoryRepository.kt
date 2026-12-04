package com.veya.app.data.search

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class SearchHistoryRepository @Inject constructor(
    @Named("search") private val dataStore: DataStore<Preferences>,
) {
    val recent: Flow<List<String>> = dataStore.data.map { prefs ->
        prefs[Keys.RECENT]
            ?.split(SEPARATOR)
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
    }

    suspend fun remember(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        dataStore.edit { prefs ->
            val existing = prefs[Keys.RECENT]
                ?.split(SEPARATOR)
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
            val next = (listOf(cleaned) + existing.filterNot { it.equals(cleaned, ignoreCase = true) })
                .take(MAX)
            prefs[Keys.RECENT] = next.joinToString(SEPARATOR)
        }
    }

    private object Keys {
        val RECENT = stringPreferencesKey("recent_searches")
    }

    companion object {
        private const val SEPARATOR = "\u001f"
        private const val MAX = 8
    }
}
