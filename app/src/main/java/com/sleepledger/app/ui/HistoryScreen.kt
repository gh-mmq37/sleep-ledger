package com.sleepledger.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepledger.app.data.SleepRepository
import com.sleepledger.app.data.SleepSession
import com.sleepledger.app.domain.buildSessionOnDate
import com.sleepledger.app.domain.formatClock
import com.sleepledger.app.domain.formatDuration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(repo: SleepRepository) {
    val state = repo.state
    val zone = ZoneId.systemDefault()
    var editTarget by remember { mutableStateOf<SleepSession?>(null) }

    val byDate: Map<LocalDate, List<SleepSession>> = state.sessions
        .groupBy { Instant.ofEpochMilli(it.endMillis).atZone(zone).toLocalDate() }
        .toSortedMap(compareByDescending { it })

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("History", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (byDate.isEmpty()) {
            Text("No nights logged yet. Add one from the Today tab.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                byDate.forEach { (date, sessions) ->
                    item(key = "h_$date") {
                        Text(
                            date.format(DateTimeFormatter.ofPattern("EEE, MMM d")),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                        )
                    }
                    items(sessions.sortedByDescending { it.startMillis }, key = { it.id }) { s ->
                        val bedTod = Instant.ofEpochMilli(s.startMillis).atZone(zone).toLocalTime().let { it.hour * 60 + it.minute }
                        val wakeTod = Instant.ofEpochMilli(s.endMillis).atZone(zone).toLocalTime().let { it.hour * 60 + it.minute }
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${formatClock(bedTod)} \u2192 ${formatClock(wakeTod)}")
                                Text(
                                    formatDuration(s.durationMinutes) + if (s.isNap) " \u2022 nap" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { editTarget = s }) { Text("Edit") }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    editTarget?.let { target ->
        LogSleepDialog(
            zone = zone,
            initial = target,
            onDismiss = { editTarget = null },
            onSave = { d, b, w, nap ->
                repo.updateSession(buildSessionOnDate(d, b, w, zone, nap, target.id))
                editTarget = null
            },
            onDelete = {
                repo.deleteSession(target.id)
                editTarget = null
            },
        )
    }
}
