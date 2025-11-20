package com.copsiitbhu.quidgametasks_android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.copsiitbhu.quidgametasks_android.ui.components.ChartPie
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors
import com.copsiitbhu.quidgametasks_android.vm.TaskViewModel

@Composable
fun StatsScreen(vm: TaskViewModel) {
    val stats by vm.stats.collectAsState()
    val tasksList by vm.tasks.collectAsState()

    // counts for the pie
    val activeCount = tasksList.count { it.status == "active" || it.status == "in_progress" }
    val doneCount = tasksList.count { it.status == "completed" }
    val eliminatedCount = tasksList.count { it.status == "eliminated" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        // Header
        Text(
            text = "PLAYER RECORD",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            ),
            color = AppColors.white,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Top metric row (Score / Denials)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                value = stats.totalScore.toString(),
                label = "SCORE",
                outlineColor = Color(0xFFFFD400) /* yellow */,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                value = stats.totalDenials.toString(),
                label = "DENIALS",
                outlineColor = AppColors.hotPink,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Big Focus Time card
        FocusTimeCard(
            minutes = (stats.totalFocusTimeMs / 1000L / 60L).toInt(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Mission Status card: Pie + legend (visually large, dark panel)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = AppColors.gray),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, Color(0x1A000000))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("MISSION STATUS", style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.sp), color = Color(0xFFBDBDBD))
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // Pie
                    ChartPie(
                        activeCount = activeCount,
                        doneCount = doneCount,
                        eliminatedCount = eliminatedCount,
                        modifier = Modifier.weight(1f),
                        size = 160.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Legend (stacked)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                        LegendRow(color = Color(0xFF2A2A2A), label = "0 Active", text = "0")
                        Spacer(modifier = Modifier.height(8.dp))
                        LegendRow(color = AppColors.eerieGreen, label = "$doneCount Done", text = doneCount.toString())
                        Spacer(modifier = Modifier.height(8.dp))
                        LegendRow(color = AppColors.hotPink, label = "$eliminatedCount Dead", text = eliminatedCount.toString())
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Player ID footer
        Text(
            text = "PLAYER ID: ${stats.playerId}    •    STATUS: ${if (activeCount > 0) "ACTIVE" else "IDLE"}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF707070),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun MetricCard(value: String, label: String, outlineColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, outlineColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 28.sp), color = outlineColor, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBDBDBD))
        }
    }
}

@Composable
private fun FocusTimeCard(minutes: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = AppColors.gray),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, AppColors.eerieGreen)
    ) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${minutes}m", style = MaterialTheme.typography.titleLarge.copy(fontSize = 36.sp), color = AppColors.white, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("TOTAL FOCUS TIME", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBDBDBD))
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(18.dp).background(color = color, shape = RoundedCornerShape(4.dp)))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBDBDBD))
            // small secondary text omitted to keep parity with screenshot
        }
    }
}
