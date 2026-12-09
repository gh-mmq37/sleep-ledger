package com.sleepledger.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepledger.app.data.SleepRepository
import com.sleepledger.app.domain.Chronotype
import com.sleepledger.app.domain.Safety
import com.sleepledger.app.domain.SleepMath
import com.sleepledger.app.domain.formatDuration
import com.sleepledger.app.domain.parseHHMM
import java.time.ZoneId
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(repo: SleepRepository) {
    val ctx = LocalContext.current
    val state = repo.state
    val zone = ZoneId.systemDefault()

    val auto = SleepMath.estimateSleepNeedMinutes(state.sessions, zone)
    val override = state.settings.sleepNeedOverrideMinutes
    val effective = override ?: auto

    var needSlider by remember(effective) { mutableFloatStateOf(effective.toFloat()) }
    var wakeText by remember(state.settings.targetWakeMinutes) {
        mutableStateOf("%02d:%02d".format(state.settings.targetWakeMinutes / 60, state.settings.targetWakeMinutes % 60))
    }
    var status by remember { mutableStateOf<String?>(null) }

    val step = 15
    val stepsCount = ((SleepMath.MAX_NEED_MIN - SleepMath.MIN_NEED_MIN) / step) - 1

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            ctx.contentResolver.openOutputStream(uri)?.use { it.write(repo.exportJson().toByteArray()) }
        }.onSuccess { status = "Exported." }.onFailure { status = "Export failed." }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
            repo.importJson(text)
        }.onSuccess { status = "Imported." }.onFailure { status = "Import failed \u2014 not a valid file." }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sleep need", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${formatDuration(effective)} \u2022 ${if (override != null) "manual" else "auto (${formatDuration(auto)})"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = needSlider,
                    onValueChange = { needSlider = it },
                    valueRange = SleepMath.MIN_NEED_MIN.toFloat()..SleepMath.MAX_NEED_MIN.toFloat(),
                    steps = stepsCount,
                    onValueChangeFinished = {
                        repo.updateSettings(state.settings.copy(sleepNeedOverrideMinutes = needSlider.roundToInt()))
                    },
                )
                TextButton(onClick = { repo.updateSettings(state.settings.copy(sleepNeedOverrideMinutes = null)) }) {
                    Text("Reset to auto")
                }
            }
        }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Target wake time", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = wakeText, onValueChange = { wakeText = it },
                    label = { Text("HH:MM") }, singleLine = true,
                )
                Button(onClick = {
                    parseHHMM(wakeText)?.let { repo.updateSettings(state.settings.copy(targetWakeMinutes = it)) }
                }) { Text("Save") }
            }
        }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Body clock", style = MaterialTheme.typography.titleMedium)
                Text(
                    "A population-typical nudge for when your alertness peaks. It is not a " +
                        "measured chronotype and can be off by an hour or two.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chronotype.values().forEach { ct ->
                        val onClick = { repo.updateSettings(state.settings.copy(chronotype = ct)) }
                        if (state.settings.chronotype == ct) {
                            Button(onClick = onClick, modifier = Modifier.weight(1f)) { Text(ct.label) }
                        } else {
                            OutlinedButton(onClick = onClick, modifier = Modifier.weight(1f)) { Text(ct.label) }
                        }
                    }
                }
                NuanceNote("chronotype")
            }
        }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your data", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Stored only on this device. Nothing leaves your phone unless you export it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { exportLauncher.launch("sleep-ledger.json") },
                        modifier = Modifier.weight(1f),
                    ) { Text("Export") }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json")) },
                        modifier = Modifier.weight(1f),
                    ) { Text("Import") }
                }
                TextButton(onClick = { repo.eraseAll(); status = "All data erased." }) {
                    Text("Erase all data", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("About", style = MaterialTheme.typography.titleMedium)
                Text("Sleep Ledger \u2014 an open-source sleep & energy tracker.",
                    style = MaterialTheme.typography.bodyMedium)
                Text(
                    Safety.DISCLAIMER,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    Safety.CBTI_SIGNPOST,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("License: MIT", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        status?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
    }
}
