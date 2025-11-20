package com.copsiitbhu.quidgametasks_android.ui.components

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
import com.copsiitbhu.quidgametasks_android.data.model.Task
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
@OptIn(ExperimentalMaterial3Api::class) // <-- Add this annotation
@Composable
fun TaskItemCard(
    task: Task,
    onFinish: (Task) -> Unit,
    onClick: ((Task) -> Unit)? = null
) {
    // Determine border color based on status
    val borderColor = when (task.status) {
        "eliminated" -> AppColors.hotPink
        else -> AppColors.eerieGreen
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(width = 2.dp, color = borderColor, shape = RoundedCornerShape(8.dp)),
        // Assuming AppColors.gray is the dark card background color seen in image (approx #1E1E1E or #2C2C2C)
        colors = CardDefaults.cardColors(containerColor = AppColors.gray),
        shape = RoundedCornerShape(8.dp),
        onClick = { onClick?.invoke(task) },

    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // 1. TITLE
            Text(
                text = task.title.ifEmpty { "Task" },
                color = Color.White,
                fontSize = 20.sp, // Slightly larger to match image
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace // Key for the look
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (task.status == "in_progress") {
                // --- IN PROGRESS STATE (Timer) ---
                var elapsedMs by remember { mutableLongStateOf(0L) }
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
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "RUNNING...",
                            color = Color(0xFF9A9A9A),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onFinish(task) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.eerieGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "FINISH TASK",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

            } else {
                // --- NORMAL STATE (Match Screenshot) ---

                // 2. DEADLINE
                val formattedDeadline = try {
                    SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", Locale.getDefault()).format(Date(task.deadline))
                } catch (e: Exception) {
                    "-"
                }

                Text(
                    text = "Deadline: $formattedDeadline",
                    color = Color(0xFFBDBDBD), // Light gray
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3. PROGRESS BAR
                // Calculate percentage: (Now - Created) / (Deadline - Created)
                val percent by remember(task.deadline, task.createdAt) {
                    derivedStateOf {
                        val now = System.currentTimeMillis().coerceAtMost(task.deadline)
                        val start = task.createdAt ?: (task.deadline - 1000L * 60 * 60 * 24)
                        val totalDuration = (task.deadline - start).coerceAtLeast(1L)
                        val elapsed = (now - start).coerceIn(0L, totalDuration)
                        elapsed.toFloat() / totalDuration.toFloat()
                    }
                }

                LinearProgressIndicator(
                    progress = percent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = AppColors.eerieGreen, // The teal color
                    trackColor = Color(0xFF424242), // Darker grey track
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. DIVIDER (The line separating stats)
                Divider(color = Color(0xFF333333), thickness = 1.dp)

                Spacer(modifier = Modifier.height(12.dp))

                // 5. FOOTER (Denials & Points)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Denials: ${task.denialCount}/10",
                        color = Color(0xFFBDBDBD),
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Text(
                        text = "Points: ${task.points}",
                        color = AppColors.hotPink, // Pink color from screenshot
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
