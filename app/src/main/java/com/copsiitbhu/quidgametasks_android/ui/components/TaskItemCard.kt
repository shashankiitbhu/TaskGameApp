package com.copsiitbhu.quidgametasks_android.ui.components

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.copsiitbhu.quidgametasks_android.data.model.Task
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors
import kotlinx.coroutines.delay

/**
 * Pixel-parity Task item:
 * - NORMAL task: show title, deadline, a thin teal progress bar (no DO/DENY buttons)
 * - IN_PROGRESS: centered large pink timer + "RUNNING..." + full-width cyan "FINISH TASK" button
 * - card border neon teal (2dp) or pink for special states
 *
 * Make sure your theme provides AppColors.hotPink, AppColors.eerieGreen, AppColors.background, AppColors.gray, AppColors.white
 */
@Composable
fun TaskItemCard(
    task: Task,
    onFinish: (Task) -> Unit,
    onClick: ((Task) -> Unit)? = null // optional tap handler
) {
    val borderColor = when (task.status) {
        "eliminated" -> AppColors.hotPink
        else -> AppColors.eerieGreen
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(width = 2.dp, color = borderColor, shape = RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = AppColors.gray),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // header row: title + status
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = task.title.ifEmpty { "Task" },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = task.status.replace('_',' ').uppercase(),
                    color = AppColors.hotPink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (task.status == "in_progress") {
                // Running timer large + "RUNNING..." small label
                var elapsedMs by remember { mutableStateOf(0L) }
                val startAt = task.startedAt ?: System.currentTimeMillis()
                LaunchedEffect(startAt) {
                    while (true) {
                        elapsedMs = System.currentTimeMillis() - startAt
                        delay(1000L)
                    }
                }
                val seconds = (elapsedMs / 1000).toInt()
                val mm = seconds / 60
                val ss = seconds % 60
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%02d:%02d", mm, ss),
                            color = AppColors.hotPink,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "RUNNING...",
                            color = Color(0xFF9A9A9A),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Full-width finish button (cyan / eerieGreen)
                Button(
                    onClick = { onFinish(task) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.eerieGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "FINISH TASK", color = Color.White, fontWeight = FontWeight.Bold)
                }

            } else {
                // Normal task: Deadline text + single centered thin progress bar (percentage of time elapsed)
                val formattedDeadline = try {
                    java.text.SimpleDateFormat("dd/MM/yyyy, HH:mm:ss").format(java.util.Date(task.deadline))
                } catch (e: Exception) {
                    "-"
                }

                Text(
                    text = "Deadline: $formattedDeadline",
                    color = Color(0xFFBDBDBD),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // progress bar: compute percent elapsed = (now - created)/(deadline - created)
                val percent by remember(task.deadline, task.createdAt) {
                    derivedStateOf {
                        val now = System.currentTimeMillis().coerceAtMost(task.deadline)
                        val start = task.createdAt ?: (task.deadline - 1000L * 60 * 60 * 24) // fallback
                        val denom = (task.deadline - start).coerceAtLeast(1L)
                        val numer = (now - start).coerceIn(0L, denom)
                        numer.toFloat() / denom.toFloat()
                    }
                }

                // Thin teal progress bar (pixel-parity: small height and rounded)
                LinearProgressIndicator(
                    progress = percent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = AppColors.eerieGreen,
                    trackColor = Color(0xFF2A2A2A)
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Denials: ${task.denialCount}/10", color = Color.White, fontSize = 12.sp)
                    Text("Points: ${task.points}", color = AppColors.hotPink, fontSize = 12.sp)
                }
            }
        }
    }
}
