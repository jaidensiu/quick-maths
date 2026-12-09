package com.jaidensiu.quickmaths.data.prefs

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jaidensiu.quickmaths.domain.GameMode
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.gameDataStore by preferencesDataStore(name = "game")

@Singleton
class BestTimeRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    // Application-lifetime scope: a best-time write must not be cancelled when the game screen's
    // ViewModel is cleared right after the final answer.
    private val scope = CoroutineScope(context = SupervisorJob() + Dispatchers.IO)

    val bestTimes: Flow<Map<GameMode, Long?>> = context.gameDataStore.data
        .catch { error ->
            if (error is IOException) {
                Log.w(TAG, "Failed to read best time; treating as unset", error)
                emit(value = emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            GameMode.entries.associateWith { preferences[longPreferencesKey(it.bestTimeKey)] }
        }

    /** Persists [timeMs] if it beats the stored best. Fire-and-forget; failures are logged. */
    fun recordTime(mode: GameMode, timeMs: Long) {
        val key = longPreferencesKey(mode.bestTimeKey)
        scope.launch {
            try {
                context.gameDataStore.edit { preferences ->
                    val current = preferences[key]
                    if (current == null || timeMs < current) {
                        preferences[key] = timeMs
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.w(TAG, "Failed to persist best time ${timeMs}ms", error)
            }
        }
    }

    private companion object {
        const val TAG = "BestTimeRepository"
    }
}
