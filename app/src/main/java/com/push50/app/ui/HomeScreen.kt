package com.push50.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.push50.app.data.AppStore
import com.push50.app.data.Program
import com.push50.app.data.StepsSource
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    store: AppStore,
    steps: StepsSource,
    onConnectSteps: () -> Unit,
    onInstallHealth: () -> Unit,
    onStart: () -> Unit,
) {
    val plan = Program.build(store)
    val dayLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
    val doneToday = LocalDate.now() in store.workoutDays()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LargeTitle("Today", dayLabel)

        // Today's workout
        GlassCard(strong = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(plan.day.title, color = Palette.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(plan.day.focus, color = Palette.TextDim, fontSize = 14.sp)
                }
                Chip("~${(plan.estimatedSeconds + 30) / 60} MIN", Palette.Teal)
            }
            if (plan.includesTest) {
                Spacer(Modifier.height(10.dp))
                Chip(if (store.tests.isEmpty()) "FIRST PUSH-UP TEST TODAY" else "PUSH-UP TEST DAY", Palette.Orange)
            }
            Spacer(Modifier.height(14.dp))
            plan.exercises.forEachIndexed { i, ex ->
                Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", color = Palette.TextFaint, fontSize = 14.sp, modifier = Modifier.width(22.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ex.name, color = Palette.Text, fontSize = 16.sp)
                        Text(ex.muscles, color = Palette.TextDim, fontSize = 12.sp)
                    }
                    if (ex.dumbbells) Chip("DB", Palette.Purple)
                }
            }
            Row(Modifier.padding(vertical = 5.dp)) {
                Text("+", color = Palette.TextFaint, fontSize = 14.sp, modifier = Modifier.width(22.dp))
                Text(
                    if (plan.includesTest) "Push-up max test" else "Push-ups: ${plan.pushUpSets} × ${plan.pushUpTarget}",
                    color = Palette.Orange, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(14.dp))
            PillButton(
                if (doneToday) "Train Again" else "Start Workout",
                Modifier.fillMaxWidth(),
                color = if (doneToday) Palette.GlassStrong else Palette.Blue,
                onClick = onStart,
            )
            if (doneToday) {
                Text(
                    "Today's workout is done ✓",
                    color = Palette.Green, fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp).align(Alignment.CenterHorizontally),
                )
            }
        }

        // Road to 50
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(store.latestMax / Program.GOAL.toFloat(), Modifier.size(84.dp), stroke = 9.dp) {
                    Text("${store.latestMax}", color = Palette.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Road to 50", color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    val left = (Program.GOAL - store.latestMax).coerceAtLeast(0)
                    Text(
                        when {
                            store.tests.isEmpty() -> "Take your first test to set a baseline."
                            left == 0 -> "Goal reached. Keep it up!"
                            else -> "$left push-ups to go · next test in ${(6 - store.sessionsSinceTest).coerceAtLeast(0)} workouts"
                        },
                        color = Palette.TextDim, fontSize = 13.sp,
                    )
                }
            }
        }

        StepsCard(steps, store.stepGoal, onConnectSteps, onInstallHealth)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("${store.currentStreak()}", "Day streak", Palette.Orange, Modifier.weight(1f))
            StatTile("${store.lastSevenDays()}/7", "This week", Palette.Green, Modifier.weight(1f))
        }

        // Settings
        GlassCard {
            SectionLabel("SETTINGS")
            ToggleRow("Use dumbbells", "Rotates in dumbbell moves", store.useDumbbells) { store.useDumbbells = it }
            ToggleRow(
                "Full session",
                if (store.longSession) "3 rounds · about 15 min" else "2 rounds · about 10 min",
                store.longSession,
            ) { store.longSession = it }
            ToggleRow("Sound cues", "Beeps at the end of each interval", store.sound) { store.sound = it }
            StepGoalRow(store.stepGoal) { store.stepGoal = it }
        }

        GlassCard {
            SectionLabel("ABOUT THE PROGRAM")
            Text(
                "Workouts rotate Push → Legs → Pull, and each exercise swaps for a new variation every time that day comes back. " +
                    "Every session ends with push-up sets at about half your last max, creeping up as you go. " +
                    "You retest every 6 workouts. Core work is in every session.",
                color = Palette.TextDim, fontSize = 14.sp, lineHeight = 20.sp,
            )
        }
    }
}
