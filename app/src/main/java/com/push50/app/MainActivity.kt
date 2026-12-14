package com.push50.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.push50.app.data.AppStore
import com.push50.app.data.Program
import com.push50.app.data.SessionPlan
import com.push50.app.data.StepsSource
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import com.push50.app.ui.GlassBackground
import com.push50.app.ui.HistoryScreen
import com.push50.app.ui.HomeScreen
import com.push50.app.ui.Palette
import com.push50.app.ui.ProgressScreen
import com.push50.app.ui.WorkoutScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Palette.Blue)) {
                App()
            }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.Home),
    PROGRESS("Progress", Icons.Default.Star),
    HISTORY("History", Icons.Default.DateRange),
}

@Composable
private fun App() {
    val context = LocalContext.current
    val store = remember { AppStore(context.applicationContext) }
    var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
    var session by remember { mutableStateOf<SessionPlan?>(null) }

    val steps = remember { StepsSource(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val askSteps = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        scope.launch { steps.refresh() }
    }
    // Refresh steps whenever the app comes to the foreground
    LifecycleResumeEffect(Unit) {
        val job = scope.launch { steps.refresh() }
        onPauseOrDispose { job.cancel() }
    }

    val active = session
    if (active != null) {
        WorkoutScreen(store, active) { session = null }
        return
    }

    GlassBackground {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 18.dp)
        ) {
            when (tab) {
                Tab.TODAY -> HomeScreen(
                    store, steps,
                    onConnectSteps = { askSteps.launch(steps.permissions) },
                    onInstallHealth = { runCatching { context.startActivity(steps.installIntent()) } },
                ) { session = Program.build(store) }
                Tab.PROGRESS -> ProgressScreen(store, steps)
                Tab.HISTORY -> HistoryScreen(store)
            }
            Spacer(Modifier.height(120.dp))
        }
        TabBar(tab, Modifier.align(Alignment.BottomCenter)) { tab = it }
    }
}

@Composable
private fun TabBar(current: Tab, modifier: Modifier, onSelect: (Tab) -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 12.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xCC161A36))
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .padding(6.dp),
    ) {
        Tab.entries.forEach { t ->
            val selected = t == current
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelect(t) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(t.icon, t.label, tint = if (selected) Palette.Blue else Palette.TextDim, modifier = Modifier.size(22.dp))
                    Text(
                        t.label, fontSize = 11.sp,
                        color = if (selected) Palette.Text else Palette.TextDim,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}
