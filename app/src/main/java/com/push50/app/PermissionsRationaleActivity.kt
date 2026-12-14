package com.push50.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.push50.app.ui.GlassBackground
import com.push50.app.ui.GlassCard
import com.push50.app.ui.LargeTitle
import com.push50.app.ui.Palette
import com.push50.app.ui.PillButton

/** Explains how step data is used. Health Connect opens this from its permission screen. */
class PermissionsRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GlassBackground {
                Column(Modifier.fillMaxSize().systemBarsPadding().padding(18.dp)) {
                    LargeTitle("Your step data", "Privacy")
                    GlassCard(Modifier.fillMaxWidth()) {
                        Text(
                            "Push 50 reads your daily step count from Health Connect to show today's steps and your last 7 days.\n\n" +
                                "• Steps are only read, never written or changed.\n" +
                                "• Nothing leaves your phone. There are no accounts, servers or ads.\n" +
                                "• You can turn access off anytime in Health Connect settings.",
                            color = Palette.TextDim, fontSize = 15.sp, lineHeight = 22.sp,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    PillButton("Got it", Modifier.fillMaxWidth()) { finish() }
                }
            }
        }
    }
}
