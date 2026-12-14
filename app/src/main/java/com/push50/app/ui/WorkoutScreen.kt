package com.push50.app.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.push50.app.data.AppStore
import com.push50.app.data.Kind
import com.push50.app.data.SessionPlan
import com.push50.app.data.Step
import com.push50.app.data.WorkoutLog
import kotlinx.coroutines.delay

private class Beeper(enabled: Boolean) {
    private val tg = if (enabled) runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull() else null
    fun tick() { tg?.startTone(ToneGenerator.TONE_PROP_BEEP, 120) }
    fun done() { tg?.startTone(ToneGenerator.TONE_PROP_BEEP2, 350) }
    fun release() { tg?.release() }
}

private fun Kind.color() = when (this) {
    Kind.WARMUP -> Palette.Blue
    Kind.WORK -> Palette.Orange
    Kind.REST -> Palette.Teal
}

private fun Step.label(): String = when (this) {
    is Step.Timed -> title
    is Step.PushUpSet -> "Push-ups · set $set of $totalSets"
    is Step.PushUpTest -> "Push-up max test"
}

@Composable
fun WorkoutScreen(store: AppStore, plan: SessionPlan, onExit: () -> Unit) {
    val steps = plan.steps
    var index by remember { mutableIntStateOf(0) }
    var remaining by remember { mutableIntStateOf((steps[0] as? Step.Timed)?.seconds ?: 0) }
    var paused by remember { mutableStateOf(false) }
    val reps = remember { mutableStateMapOf<Int, Int>() }
    var testReps by remember { mutableStateOf<Int?>(null) }
    var confirmExit by remember { mutableStateOf(false) }
    val startTime = remember { System.currentTimeMillis() }
    var endTime by remember { mutableLongStateOf(0L) }

    val beeper = remember { Beeper(store.sound) }
    DisposableEffect(Unit) { onDispose { beeper.release() } }

    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    fun goTo(i: Int) {
        index = i.coerceIn(0, steps.size)
        remaining = (steps.getOrNull(index) as? Step.Timed)?.seconds ?: 0
        if (index == steps.size && endTime == 0L) endTime = System.currentTimeMillis()
    }

    LaunchedEffect(index, paused) {
        val step = steps.getOrNull(index)
        if (step is Step.Timed && !paused) {
            while (remaining > 0) {
                delay(1000)
                remaining -= 1
                if (remaining in 1..3) beeper.tick()
            }
            beeper.done()
            goTo(index + 1)
        }
    }

    BackHandler(enabled = index < steps.size) { confirmExit = true }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("End workout?") },
            text = { Text("This session won't be saved.") },
            confirmButton = { TextButton(onClick = onExit) { Text("End", color = Palette.Pink) } },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("Keep going") } },
            containerColor = Color(0xFF1C1C2E),
            titleContentColor = Color.White,
            textContentColor = Palette.TextDim,
        )
    }

    GlassBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (index >= steps.size) {
                Summary(store, plan, reps.values.sum(), testReps, ((endTime - startTime) / 1000).toInt(), onExit)
            } else {
            val step = steps[index]

            // Top bar
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                CircleButton(size = 40.dp, onClick = { confirmExit = true }) {
                    Icon(Icons.Default.Close, "End", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Text(
                    plan.day.title, color = Palette.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
                )
                Text("${index + 1}/${steps.size}", color = Palette.TextDim, fontSize = 14.sp, modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
            }
            Spacer(Modifier.height(12.dp))
            LinearBar(index / steps.size.toFloat(), height = 5.dp, color = Palette.Blue)
            Spacer(Modifier.weight(0.6f))

            when (step) {
                is Step.Timed -> TimedView(step, remaining)
                is Step.PushUpSet -> RepEntry(
                    key = index,
                    chip = "SET ${step.set} OF ${step.totalSets}",
                    title = "Push-ups",
                    hint = "Full range, steady tempo. If form breaks, finish the set on your knees.",
                    start = step.target,
                    button = "Done",
                ) { reps[index] = it; goTo(index + 1) }
                is Step.PushUpTest -> RepEntry(
                    key = index,
                    chip = "MAX TEST",
                    title = "As many as you can",
                    hint = "Good form only — chest near the floor, arms fully locked at the top. Stop when form breaks." +
                        if (step.previousMax > 0) "\nLast test: ${step.previousMax}" else "",
                    start = step.previousMax.coerceAtLeast(1),
                    button = "Save result",
                ) { testReps = it; goTo(index + 1) }
            }

            Spacer(Modifier.weight(1f))
            steps.getOrNull(index + 1)?.let { next ->
                GlassCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                    Text("UP NEXT", color = Palette.TextFaint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Text(next.label(), color = Palette.Text, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(16.dp))

            // Controls
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                CircleButton(onClick = { goTo((index - 1).coerceAtLeast(0)) }) {
                    Icon(Icons.Default.ArrowBack, "Previous", tint = Color.White)
                }
                if (step is Step.Timed) {
                    CircleButton(size = 72.dp, color = Palette.Blue, onClick = { paused = !paused }) {
                        if (paused) Icon(Icons.Default.PlayArrow, "Resume", tint = Color.White, modifier = Modifier.size(34.dp))
                        else PauseGlyph()
                    }
                } else {
                    Spacer(Modifier.size(72.dp))
                }
                CircleButton(onClick = { goTo(index + 1) }) {
                    Icon(Icons.Default.ArrowForward, "Skip", tint = Color.White)
                }
            }
            Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun TimedView(step: Step.Timed, remaining: Int) {
    val color = step.kind.color()
    val progress by animateFloatAsState(
        targetValue = remaining / step.seconds.toFloat(),
        animationSpec = tween(1000, easing = LinearEasing),
        label = "ring",
    )
    Chip(
        when (step.kind) {
            Kind.WARMUP -> "WARM-UP"
            Kind.REST -> "REST"
            Kind.WORK -> "ROUND ${step.round} OF ${step.totalRounds}"
        },
        color,
    )
    Spacer(Modifier.height(10.dp))
    Text(step.title, color = Palette.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    if (step.muscles.isNotEmpty()) Text(step.muscles, color = Palette.TextDim, fontSize = 14.sp)
    Spacer(Modifier.height(22.dp))
    ProgressRing(progress, Modifier.size(220.dp), stroke = 14.dp, color = color) {
        Text(formatTime(remaining), color = Palette.Text, fontSize = 56.sp, fontWeight = FontWeight.Light)
    }
    Spacer(Modifier.height(22.dp))
    GlassCard(Modifier.fillMaxWidth(), padding = 14.dp) {
        Text(step.cue, color = Palette.TextDim, fontSize = 15.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun RepEntry(
    key: Int,
    chip: String,
    title: String,
    hint: String,
    start: Int,
    button: String,
    onDone: (Int) -> Unit,
) {
    var count by remember(key) { mutableIntStateOf(start) }
    Chip(chip, Palette.Orange)
    Spacer(Modifier.height(10.dp))
    Text(title, color = Palette.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    Spacer(Modifier.height(22.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleButton(size = 60.dp, onClick = { if (count > 0) count-- }) {
            Text("−", color = Color.White, fontSize = 30.sp)
        }
        Text(
            "$count", color = Palette.Text, fontSize = 88.sp, fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center, modifier = Modifier.width(150.dp),
        )
        CircleButton(size = 60.dp, onClick = { count++ }) {
            Text("+", color = Color.White, fontSize = 30.sp)
        }
    }
    Text("reps", color = Palette.TextDim, fontSize = 15.sp)
    Spacer(Modifier.height(18.dp))
    GlassCard(Modifier.fillMaxWidth(), padding = 14.dp) {
        Text(hint, color = Palette.TextDim, fontSize = 15.sp, lineHeight = 21.sp)
    }
    Spacer(Modifier.height(18.dp))
    PillButton(button, Modifier.fillMaxWidth(), color = Palette.Green) { onDone(count) }
}

@Composable
private fun ColumnScope.Summary(store: AppStore, plan: SessionPlan, setReps: Int, testReps: Int?, seconds: Int, onExit: () -> Unit) {
    val prevBest = store.bestMax
    val total = setReps + (testReps ?: 0)
    Spacer(Modifier.weight(1f))
    CircleButton(size = 88.dp, color = Palette.Green, onClick = {}) {
        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(46.dp))
    }
    Spacer(Modifier.height(18.dp))
    Text("Workout complete", color = Palette.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
    Text(plan.day.focus, color = Palette.TextDim, fontSize = 14.sp)
    Spacer(Modifier.height(24.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatTile(formatTime(seconds), "Time", Palette.Teal, Modifier.weight(1f))
        StatTile("$total", "Push-ups", Palette.Orange, Modifier.weight(1f))
    }
    if (testReps != null) {
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth(), strong = true) {
            Text("Max test: $testReps push-ups", color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(
                when {
                    prevBest == 0 -> "Baseline set. Your daily sets are now built around this."
                    testReps > prevBest -> "New personal best! +${testReps - prevBest} over your previous $prevBest."
                    else -> "Best so far: $prevBest. Consistency wins — keep stacking sessions."
                },
                color = if (prevBest in 1 until testReps) Palette.Green else Palette.TextDim, fontSize = 14.sp,
            )
        }
    }
    Spacer(Modifier.weight(1f))
    PillButton("Save Workout", Modifier.fillMaxWidth(), color = Palette.Blue) {
        store.addWorkout(
            WorkoutLog(
                timestamp = System.currentTimeMillis(),
                day = plan.day,
                seconds = seconds,
                pushUps = total,
                exercises = plan.exercises.map { it.name },
                testResult = testReps,
            )
        )
        onExit()
    }
    TextButton(onClick = onExit, modifier = Modifier.padding(top = 4.dp)) {
        Text("Discard", color = Palette.TextDim)
    }
}
