package com.sleepledger.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sleepledger.app.data.SleepSession
import com.sleepledger.app.domain.formatClock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Add or edit a sleep session. Uses Material 3 time inputs (no fiddly typing),
 * lets the user pick which night it belongs to, and supports naps.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSleepDialog(
    zone: ZoneId,
    initial: SleepSession? = null,
    onDismiss: () -> Unit,
    onSave: (wakeDate: LocalDate, bedTod: Int, wakeTod: Int, isNap: Boolean) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val nowZdt = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(zone)
    val defaultWakeDate = if (nowZdt.hour < 12) nowZdt.toLocalDate() else nowZdt.toLocalDate().plusDays(1)

    val initBed = initial?.let {
        Instant.ofEpochMilli(it.startMillis).atZone(zone).toLocalTime().let { t -> t.hour * 60 + t.minute }
    } ?: (23 * 60)
    val initWake = initial?.let {
        Instant.ofEpochMilli(it.endMillis).atZone(zone).toLocalTime().let { t -> t.hour * 60 + t.minute }
    } ?: (7 * 60)
    val initDate = initial?.let { Instant.ofEpochMilli(it.endMillis).atZone(zone).toLocalDate() } ?: defaultWakeDate

    var wakeDate by remember(initial?.id) { mutableStateOf(initDate) }
    var nap by remember(initial?.id) { mutableStateOf(initial?.isNap ?: false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val bedState = rememberTimePickerState(initialHour = initBed / 60, initialMinute = initBed % 60, is24Hour = false)
    val wakeState = rememberTimePickerState(initialHour = initWake / 60, initialMinute = initWake % 60, is24Hour = false)

    val editing = initial != null
    val title = when {
        editing && nap -> "Edit nap"
        editing -> "Edit sleep"
        nap -> "Log a nap"
        else -> "Log sleep"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Night of", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(wakeDate.toString(), style = MaterialTheme.typography.bodyLarge)
                    }
                    OutlinedButton(onClick = { showDatePicker = true }) { Text("Change") }
                }

                Text("Bed time", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                TimeInput(state = bedState)

                Text("Wake time", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                TimeInput(state = wakeState)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = nap, onCheckedChange = { nap = it })
                    Spacer(Modifier.width(8.dp))
                    Text("This is a nap")
                }

                val bedTod = bedState.hour * 60 + bedState.minute
                val wakeTod = wakeState.hour * 60 + wakeState.minute
                val dur = ((wakeTod - bedTod) % 1440 + 1440) % 1440
                Text(
                    "Duration: ${dur / 60}h ${dur % 60}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val bedTod = bedState.hour * 60 + bedState.minute
                val wakeTod = wakeState.hour * 60 + wakeState.minute
                when {
                    bedTod == wakeTod -> error = "Bed and wake times are identical."
                    else -> onSave(wakeDate, bedTod, wakeTod, nap)
                }
            }) { Text(if (editing) "Save" else "Add") }
        },
        dismissButton = {
            Row {
                if (editing && onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )

    if (showDatePicker) {
        val dpState = rememberDatePickerState(
            initialSelectedDateMillis = wakeDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let {
                        wakeDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = dpState)
        }
    }
}
