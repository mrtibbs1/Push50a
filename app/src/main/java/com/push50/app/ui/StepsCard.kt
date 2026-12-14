package com.push50.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.push50.app.data.StepsSource
import com.push50.app.data.StepsSource.Status
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

fun Long.withCommas(): String = "%,d".format(this)

@Composable
fun StepsCard(src: StepsSource, goal: Int, onConnect: () -> Unit, onInstall: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        when (src.status) {
            Status.READY -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val pct = src.today / goal.toFloat()
                    ProgressRing(pct, Modifier.size(84.dp), stroke = 9.dp, color = Palette.Teal) {
                        Text("${(pct * 100).toInt()}%", color = Palette.Text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(src.today.withCommas(), color = Palette.Text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("steps today · goal ${goal.toLong().withCommas()}", color = Palette.TextDim, fontSize = 13.sp)
                        val left = goal - src.today
                        Text(
                            if (left <= 0) "Step goal reached ✓" else "${left.withCommas()} to go",
                            color = if (left <= 0) Palette.Green else Palette.TextFaint, fontSize = 13.sp,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                WeekBars(src.week, goal)
            }
            Status.NO_PERMISSION -> {
                Text("Steps", color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Connect Health Connect to see steps from Google Fit, Fitbit, Samsung Health or your phone.",
                    color = Palette.TextDim, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(vertical = 8.dp),
                )
                PillButton("Connect Health Connect", Modifier.fillMaxWidth(), color = Palette.Teal.copy(alpha = 0.85f), onClick = onConnect)
            }
            Status.NEEDS_INSTALL -> {
                Text("Steps", color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Health Connect needs to be installed or updated from the Play Store first.",
                    color = Palette.TextDim, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp),
                )
                PillButton("Get Health Connect", Modifier.fillMaxWidth(), color = Palette.Teal.copy(alpha = 0.85f), onClick = onInstall)
            }
            Status.UNAVAILABLE -> {
                Text("Steps", color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Health Connect isn't supported on this phone.", color = Palette.TextDim, fontSize = 14.sp)
            }
            Status.CHECKING -> Text("Loading steps…", color = Palette.TextDim, fontSize = 14.sp)
        }
    }
}

@Composable
fun WeekBars(week: List<Pair<LocalDate, Long>>, goal: Int) {
    if (week.isEmpty()) return
    val top = maxOf(goal.toLong(), week.maxOf { it.second }).toFloat()
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        week.forEach { (day, n) ->
            val hit = n >= goal
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.height(72.dp).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((72f * n / top).coerceAtLeast(4f).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (hit) Palette.Teal else Color.White.copy(alpha = 0.22f))
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    color = if (day == LocalDate.now()) Palette.Text else Palette.TextFaint,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
fun StepGoalRow(goal: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Daily step goal", color = Palette.Text, fontSize = 16.sp)
            Text(goal.toLong().withCommas(), color = Palette.TextDim, fontSize = 13.sp)
        }
        CircleButton(size = 36.dp, onClick = { onChange(goal - 1000) }) { Text("−", color = Color.White, fontSize = 20.sp) }
        Spacer(Modifier.width(10.dp))
        CircleButton(size = 36.dp, onClick = { onChange(goal + 1000) }) { Text("+", color = Color.White, fontSize = 20.sp) }
    }
}
