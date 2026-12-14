package com.push50.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.push50.app.data.AppStore
import com.push50.app.data.DayType
import com.push50.app.data.Program
import com.push50.app.data.StepsSource
import com.push50.app.data.toLocalDate
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ProgressScreen(store: AppStore, steps: StepsSource) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LargeTitle("Progress", "Road to 50 push-ups")

        GlassCard(strong = true) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${store.latestMax}", color = Palette.Text, fontSize = 52.sp, fontWeight = FontWeight.Bold)
                Text(" / ${Program.GOAL}", color = Palette.TextDim, fontSize = 22.sp, modifier = Modifier.padding(bottom = 10.dp))
            }
            Text("Latest max test · best ${store.bestMax}", color = Palette.TextDim, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            LinearBar(store.latestMax / Program.GOAL.toFloat(), color = Palette.Green, height = 10.dp)
        }

        GlassCard {
            SectionLabel("MAX PUSH-UP TESTS")
            val tests = store.tests.sortedBy { it.timestamp }
            if (tests.size < 2) {
                Text(
                    if (tests.isEmpty()) "Your first test happens in your first workout." else "Your chart appears after your second test.",
                    color = Palette.TextDim, fontSize = 14.sp,
                )
            } else {
                MaxChart(tests.map { it.reps })
                Spacer(Modifier.height(6.dp))
                val fmt = DateTimeFormatter.ofPattern("MMM d")
                Row {
                    Text(tests.first().timestamp.toLocalDate().format(fmt), color = Palette.TextFaint, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Text(tests.last().timestamp.toLocalDate().format(fmt), color = Palette.TextFaint, fontSize = 12.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("${store.workouts.size}", "Workouts", Palette.Blue, Modifier.weight(1f))
            StatTile("${store.totalMinutes}", "Minutes", Palette.Teal, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("${store.totalPushUps}", "Total push-ups", Palette.Orange, Modifier.weight(1f))
            StatTile("${store.currentStreak()} / ${store.bestStreak()}", "Streak / best", Palette.Pink, Modifier.weight(1f))
        }

        if (steps.status == StepsSource.Status.READY && steps.week.isNotEmpty()) {
            GlassCard {
                SectionLabel("STEPS · LAST 7 DAYS")
                val total = steps.week.sumOf { it.second }
                Row {
                    Column(Modifier.weight(1f)) {
                        Text(total.withCommas(), color = Palette.Teal, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Total", color = Palette.TextDim, fontSize = 12.sp)
                    }
                    Column(Modifier.weight(1f)) {
                        Text((total / 7).withCommas(), color = Palette.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Daily average", color = Palette.TextDim, fontSize = 12.sp)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${steps.week.count { it.second >= store.stepGoal }}/7", color = Palette.Green, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Goal days", color = Palette.TextDim, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                WeekBars(steps.week, store.stepGoal)
            }
        }

        GlassCard {
            SectionLabel("LAST 4 WEEKS")
            val days = store.workoutDays()
            val today = LocalDate.now()
            for (week in 3 downTo 0) {
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (d in 6 downTo 0) {
                        val date = today.minusDays((week * 7 + d).toLong())
                        val done = date in days
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (done) Palette.Green.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.08f))
                        )
                    }
                }
            }
        }

        GlassCard {
            SectionLabel("BALANCE")
            val counts = DayType.entries.associateWith { d -> store.workouts.count { it.day == d } }
            val max = (counts.values.maxOrNull() ?: 0).coerceAtLeast(1)
            DayType.entries.forEach { d ->
                Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(d.title, color = Palette.Text, fontSize = 14.sp, modifier = Modifier.weight(0.35f))
                    Box(Modifier.weight(0.55f)) {
                        LinearBar(counts.getValue(d) / max.toFloat(), color = Palette.Purple)
                    }
                    Text("${counts.getValue(d)}", color = Palette.TextDim, fontSize = 14.sp, modifier = Modifier.weight(0.1f).padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun MaxChart(values: List<Int>) {
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val top = maxOf(Program.GOAL, values.max()).toFloat()
        val pad = 10.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        fun pt(i: Int, v: Int) = Offset(pad + w * i / (values.size - 1), pad + h * (1f - v / top))

        // goal line
        val gy = pad + h * (1f - Program.GOAL / top)
        drawLine(
            Palette.Green.copy(alpha = 0.6f), Offset(pad, gy), Offset(pad + w, gy), 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
        )

        val line = Path()
        val fill = Path()
        values.forEachIndexed { i, v ->
            val p = pt(i, v)
            if (i == 0) { line.moveTo(p.x, p.y); fill.moveTo(p.x, pad + h); fill.lineTo(p.x, p.y) } else { line.lineTo(p.x, p.y); fill.lineTo(p.x, p.y) }
        }
        fill.lineTo(pt(values.lastIndex, 0).x, pad + h)
        fill.close()
        drawPath(fill, Brush.verticalGradient(listOf(Palette.Blue.copy(alpha = 0.35f), Color.Transparent)))
        drawPath(line, Palette.Blue, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        values.forEachIndexed { i, v ->
            drawCircle(Color.White, 4.5.dp.toPx(), pt(i, v))
            drawCircle(Palette.Blue, 2.5.dp.toPx(), pt(i, v))
        }
    }
}
