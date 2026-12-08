package com.sleepledger.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Single source of truth. Holds Compose-observable state and writes through to disk.
 * Deliberately tiny: no coroutines, no DI framework, no database.
 */
class SleepRepository private constructor(context: Context) {

    private val store = JsonStore(context)

    var state by mutableStateOf(store.load())
        private set

    fun addSession(session: SleepSession) =
        update(state.copy(sessions = (state.sessions + session).sortedBy { it.startMillis }))

    /** Replace an existing session in place (matched by id). */
    fun updateSession(session: SleepSession) =
        update(
            state.copy(
                sessions = state.sessions
                    .map { if (it.id == session.id) session else it }
                    .sortedBy { it.startMillis },
            )
        )

    fun deleteSession(id: Long) =
        update(state.copy(sessions = state.sessions.filterNot { it.id == id }))

    fun updateSettings(settings: AppSettings) =
        update(state.copy(settings = settings))

    fun eraseAll() = update(AppState(settings = state.settings))

    fun exportJson(): String = store.exportJson(state)

    fun importJson(text: String) = update(store.fromJson(text))

    private fun update(newState: AppState) {
        state = newState
        store.save(newState)
    }

    companion object {
        @Volatile
        private var instance: SleepRepository? = null

        fun get(context: Context): SleepRepository =
            instance ?: synchronized(this) {
                instance ?: SleepRepository(context.applicationContext).also { instance = it }
            }
    }
}
