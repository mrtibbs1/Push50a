package com.push50.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.push50.app.data.AppStore
import com.push50.app.data.DayType
import com.push50.app.data.WorkoutLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(store: AppStore) {
    var expanded by remember { mutableStateOf<Long?>(null) }
    var toDelete by remember { mutableStateOf<WorkoutLog?>(null) }
    val fmt = remember { SimpleDateFormat("EEE, MMM d · h:mm a", Locale.getDefault()) }

    toDelete?.let { log ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete workout?") },
            text = { Text("This removes it from your history and stats.") },
            confirmButton = { TextButton(onClick = { store.deleteWorkout(log); toDelete = null }) { Text("Delete", color = Palette.Pink) } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } },
            containerColor = Color(0xFF1C1C2E),
            titleContentColor = Color.White,
            textContentColor = Palette.TextDim,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LargeTitle("History", "${store.workouts.size} workouts logged")
        if (store.workouts.isEmpty()) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("No workouts yet. Your first one is waiting on the Today tab.", color = Palette.TextDim, fontSize = 15.sp)
            }
        }
        store.workouts.sortedByDescending { it.timestamp }.forEach { w ->
            val open = expanded == w.timestamp
            GlassCard(Modifier.fillMaxWidth(), onClick = { expanded = if (open) null else w.timestamp }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(w.day.title, color = Palette.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(fmt.format(Date(w.timestamp)), color = Palette.TextDim, fontSize = 13.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${w.pushUps} push-ups", color = Palette.Orange, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(formatTime(w.seconds), color = Palette.TextDim, fontSize = 13.sp)
                    }
                }
                w.testResult?.let {
                    Spacer(Modifier.height(8.dp))
                    Chip("MAX TEST · $it", Palette.Green)
                }
                if (open) {
                    Spacer(Modifier.height(10.dp))
                    w.exercises.forEach { ex ->
                        Row(Modifier.padding(vertical = 2.dp)) {
                            Text("•", color = w.day.color(), modifier = Modifier.width(16.dp))
                            Text(ex, color = Palette.Text, fontSize = 14.sp)
                        }
                    }
                    TextButton(onClick = { toDelete = w }, modifier = Modifier.align(Alignment.End)) {
                        Text("Delete", color = Palette.Pink)
                    }
                }
            }
        }
    }
}

private fun DayType.color() = when (this) {
    DayType.PUSH -> Palette.Orange
    DayType.LEGS -> Palette.Teal
    DayType.PULL -> Palette.Purple
}
