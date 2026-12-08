package com.sleepledger.app.data

data class AppState(
    val sessions: List<SleepSession> = emptyList(),
    val settings: AppSettings = AppSettings(),
)
