package com.example.phonehelper

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface SettingsRepository {
    val favoritesFirst: Flow<Boolean>
    suspend fun setFavoritesFirst(value: Boolean)
}

// 같은 파일을 여는 DataStore는 앱에 하나만 있어야 해서 파일 맨 위에 한 번만 만듭니다
private val Context.settings: DataStore<Preferences> by preferencesDataStore("settings")
private val FAVORITES_FIRST = booleanPreferencesKey("favorites_first")

class DataStoreSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {
    override val favoritesFirst: Flow<Boolean> =
        context.settings.data.map { it[FAVORITES_FIRST] ?: false }

    override suspend fun setFavoritesFirst(value: Boolean) {
        context.settings.edit { it[FAVORITES_FIRST] = value }
    }
}
