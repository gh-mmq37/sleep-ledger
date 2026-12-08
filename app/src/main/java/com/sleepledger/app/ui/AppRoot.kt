package com.sleepledger.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sleepledger.app.data.SleepRepository

private enum class Destination(val label: String, val emoji: String) {
    Today("Today", "\uD83C\uDF19"),
    History("History", "\uD83D\uDCC5"),
    Learn("Learn", "\uD83D\uDCA1"),
    Settings("Settings", "\u2699\uFE0F"),
}

@Composable
fun AppRoot(repo: SleepRepository) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEachIndexed { i, dest ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        label = { Text(dest.label) },
                        icon = { Text(dest.emoji, style = MaterialTheme.typography.titleMedium) },
                    )
                }
            }
        }
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            when (tab) {
                0 -> HomeScreen(repo)
                1 -> HistoryScreen(repo)
                2 -> LearnScreen()
                else -> SettingsScreen(repo)
            }
        }
    }
}
