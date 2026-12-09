package com.sleepledger.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepledger.app.data.SleepRepository
import com.sleepledger.app.data.SleepSession
import com.sleepledger.app.domain.EnergyModel
import com.sleepledger.app.domain.Honesty
import com.sleepledger.app.domain.Safety
import com.sleepledger.app.domain.SleepMath
import com.sleepledger.app.domain.buildSessionOnDate
import com.sleepledger.app.domain.formatClock
import com.sleepledger.app.domain.formatDuration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(repo: SleepRepository) {
    val state = repo.state
    val zone = ZoneId.systemDefault()
    val now = System.currentTimeMillis()
    val zdt = Instant.ofEpochMilli(now).atZone(zone)
    val today = zdt.toLocalDate()
    val nowHour = zdt.toLocalTime().let { it.hour + it.minute / 60.0 }

    val needRange = SleepMath.needRangeMinutes(state.sessions, state.settings, zone)
    val curve = EnergyModel.dayCurve(state.sessions, now, zone, state.settings.chronotype)
    val energyReading = EnergyModel.readingAt(state.sessions, now, zone, state.settings.chronotype)
    val energyNow = energyReading.index
    val peak = EnergyModel.peakHour(curve)
    val window = SleepMath.melatoninWindow(state.sessions, zone)
    val recBed = SleepMath.recommendedBedtimeMinutes(needRange.lowMinutes, state.settings)
    val caffeine = SleepMath.caffeineCutoffMinutes(recBed)
    val last = SleepMath.lastMainSleep(state.sessions)

    var showLog by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<SleepSession?>(null) }
    var scrubHour by remember { mutableStateOf<Int?>(null) }

    val displayEnergy = scrubHour?.let { curve[it] } ?: energyNow
    val displayWhen = scrubHour?.let { "at ${formatClock(it * 60)}" } ?: "now"

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            today.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // ---- Sleep need (a range, not a target) ----
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Sleep need", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "${formatDuration(needRange.lowMinutes)}\u2013${formatDuration(needRange.highMinutes)}",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "typical adults 7\u20139 h \u2022 ${if (needRange.manual) "set by you" else "estimated from your history"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(2.dp))
                Text("A range, not a target \u2014 an estimate to guide, not a mark to hit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                ConfidenceTag(Honesty.needConfidence)
                NuanceNote("sleep_need")
                WhySnippet("sleep_need")
            }
        }

        // ---- Energy index ----
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Energy index $displayWhen", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    EnergyModel.energyBand(displayEnergy),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    if (scrubHour != null) {
                        "relative index $displayEnergy \u2014 simplified estimate"
                    } else {
                        "a relative reading, not a measurement"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (energyReading.estimated) {
                    Text("Estimated — no recent logged night to anchor this yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    NuanceNote("estimated_readout")
                }
                ConfidenceTag(Honesty.alertnessConfidence)
                NuanceNote("energy_index")
                EnergyChart(curve, nowHour, onScrubHour = { scrubHour = it })
                Text("Drag across the curve to read any hour.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Peak around ${formatClock((peak - 1) * 60)}\u2013${formatClock((peak + 1) * 60)} (approx.)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                NuanceNote("peak_time")
                Text("Melatonin window ${formatClock(window.first)}\u2013${formatClock(window.last)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                WhySnippet("energy_index")
            }
        }

        // ---- Tonight ----
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tonight", style = MaterialTheme.typography.titleMedium)
                RecRow("Recommended bedtime", formatClock(recBed))
                RecRow("Caffeine cutoff", formatClock(caffeine))
                Text("Roughly 5\u20136 h on average, but 1.5\u20139.5 h depending on the person.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                RecRow("Target wake", formatClock(state.settings.targetWakeMinutes))
                WhySnippet("caffeine")
            }
        }

        // ---- Last night ----
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Last night", style = MaterialTheme.typography.titleMedium)
                    if (last != null) {
                        TextButton(onClick = { editTarget = last }) { Text("Edit") }
                    }
                }
                if (last == null) {
                    Text("No sleep logged yet. Tap below to add it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val bedTod = Instant.ofEpochMilli(last.startMillis).atZone(zone).toLocalTime().let { it.hour * 60 + it.minute }
                    val wakeTod = Instant.ofEpochMilli(last.endMillis).atZone(zone).toLocalTime().let { it.hour * 60 + it.minute }
                    Text("${formatClock(bedTod)} \u2192 ${formatClock(wakeTod)}",
                        style = MaterialTheme.typography.bodyLarge)
                    Text("Slept ${formatDuration(last.durationMinutes)} \u2022 need ${formatDuration(needRange.lowMinutes)}\u2013${formatDuration(needRange.highMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    WhySnippet("sleep_need")
                }
            }
        }

        Button(onClick = { showLog = true }, modifier = Modifier.fillMaxWidth()) { Text("Log sleep") }
        Text(
            Safety.DISCLAIMER_SHORT,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
    }

    if (showLog) {
        LogSleepDialog(
            zone = zone,
            onDismiss = { showLog = false },
            onSave = { d, b, w, nap ->
                repo.addSession(buildSessionOnDate(d, b, w, zone, nap, System.currentTimeMillis()))
                showLog = false
            },
        )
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

@Composable
private fun RecRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
