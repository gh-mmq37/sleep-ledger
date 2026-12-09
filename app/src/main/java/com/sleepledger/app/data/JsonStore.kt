package com.sleepledger.app.data

import android.content.Context
import org.json.JSONArray
import com.sleepledger.app.domain.Chronotype
import org.json.JSONObject
import java.io.File

/** Persists the whole app state as JSON in app-private storage. No network, ever. */
class JsonStore(context: Context) {

    private val file = File(context.applicationContext.filesDir, "sleep_ledger.json")

    fun load(): AppState = runCatching {
        if (file.exists()) fromJson(file.readText()) else AppState()
    }.getOrDefault(AppState())

    fun save(state: AppState) {
        runCatching { file.writeText(toJson(state).toString()) }
    }

    fun exportJson(state: AppState): String = toJson(state).toString(2)

    fun fromJson(text: String): AppState {
        val root = JSONObject(text)
        val sessionsArr = root.optJSONArray("sessions") ?: JSONArray()
        val sessions = ArrayList<SleepSession>(sessionsArr.length())
        for (i in 0 until sessionsArr.length()) {
            val o = sessionsArr.getJSONObject(i)
            sessions.add(
                SleepSession(
                    id = o.optLong("id", i.toLong()),
                    startMillis = o.getLong("start"),
                    endMillis = o.getLong("end"),
                    isNap = o.optBoolean("nap", false),
                )
            )
        }
        val so = root.optJSONObject("settings")
        val settings = AppSettings(
            sleepNeedOverrideMinutes = so?.let {
                if (it.has("sleepNeedOverrideMinutes")) it.getInt("sleepNeedOverrideMinutes") else null
            },
            targetWakeMinutes = so?.optInt("targetWakeMinutes", 7 * 60) ?: 7 * 60,
            chronotype = so?.optString("chronotype", "")
                ?.let { name -> Chronotype.values().firstOrNull { it.name.equals(name, ignoreCase = true) } }
                ?: Chronotype.INTERMEDIATE,
        )
        return AppState(sessions = sessions.sortedBy { it.startMillis }, settings = settings)
    }

    private fun toJson(state: AppState): JSONObject {
        val root = JSONObject()
        root.put("version", 1)
        val arr = JSONArray()
        state.sessions.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("start", s.startMillis)
                put("end", s.endMillis)
                put("nap", s.isNap)
            })
        }
        root.put("sessions", arr)
        root.put("settings", JSONObject().apply {
            state.settings.sleepNeedOverrideMinutes?.let { put("sleepNeedOverrideMinutes", it) }
            put("targetWakeMinutes", state.settings.targetWakeMinutes)
            put("chronotype", state.settings.chronotype.name.lowercase())
        })
        return root
    }
}
