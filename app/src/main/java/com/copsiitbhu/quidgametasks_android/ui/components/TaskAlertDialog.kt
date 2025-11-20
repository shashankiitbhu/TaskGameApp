package com.copsiitbhu.quidgametasks_android.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.copsiitbhu.quidgametasks_android.R
import com.copsiitbhu.quidgametasks_android.data.model.Task
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors
import com.copsiitbhu.quidgametasks_android.utils.SoundPlayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog

/**
 * Pixel-accurate Task alert dialog (non-dismissible) modeled after original screenshot.
 * - header: pink band with "TASK ALERT" and percent elapsed
 * - body: dark panel with task title, deadline, denials/points row
 * - actions: two large square buttons side-by-side: DO (teal outline, circle icon) and DENY (white outline, triangle icon)
 *
 * Use painterResource for circle/triangle icons (place ic_circle/ic_triangle vector drawables in res/drawable).
 */
@Composable
fun TaskAlertDialog(
    task: Task,
    percentElapsed: Int,
    onDo: (Task) -> Unit,
    onDeny: (Task) -> Unit
) {
    val ctx = LocalContext.current

    // Dialog non-dismissible: the caller must remove it
    Dialog(onDismissRequest = { /* disabled */ }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 16.dp,
            color = AppColors.hotPink // outer pink stroke is done below as a border, we use Column for header+body
        ) {
            Column(modifier = Modifier
                .padding(0.dp)
                .background(AppColors.hotPink, shape = RoundedCornerShape(12.dp))
            ) {
                // Pink header band
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.hotPink)
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⚠︎  TASK ALERT  ⚠︎",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "- ${percentElapsed}% ELAPSED",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 12.sp
                    )
                }

                // Inner dark content panel with white inner border
                Surface(
                    color = AppColors.background,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp),
                    tonalElevation = 4.dp
                ) {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title
                        Text(
                            text = task.title.ifEmpty { "Task" },
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Deadline
                        Text(
                            text = "DEADLINE: ${java.text.SimpleDateFormat("dd/MM/yyyy, HH:mm:ss").format(java.util.Date(task.deadline))}",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Denials / Points row
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("DENIALS", color = Color.LightGray, fontSize = 12.sp)
                                Text("${task.denialCount}/10", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("POINTS", color = Color.LightGray, fontSize = 12.sp)
                                Text("${task.points}", color = AppColors.hotPink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Buttons row — big square buttons with outlines and icons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // DO button
                            SquareActionButton(
                                label = "DO",
                                iconRes = R.drawable.ic_circle,
                                outlineColor = AppColors.eerieGreen,
                                backgroundColor = AppColors.background,
                                onClick = {
                                    SoundPlayer.playDo(ctx)
                                    onDo(task)
                                },
                            )

                            // DENY button
                            SquareActionButton(
                                label = "DENY",
                                iconRes = R.drawable.ic_triangle,
                                outlineColor = Color.White,
                                backgroundColor = AppColors.background,
                                onClick = {
                                    SoundPlayer.playDeny(ctx)
                                    onDeny(task)
                                },
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

/** Large square button used inside the alert. */
@Composable
private fun SquareActionButton(
    label: String,
    iconRes: Int,
    outlineColor: androidx.compose.ui.graphics.Color,
    backgroundColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val size = 120.dp
    Surface(
        modifier = Modifier
            .size(width = size, height = size)
            .border(BorderStroke(3.dp, outlineColor), shape = RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            ,
        color = backgroundColor,
        onClick = onClick,
        shape = RectangleShape,
        tonalElevation = 0.dp,

    ) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = if (outlineColor == Color.White) Color.White else outlineColor,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, color = if (outlineColor == Color.White) Color.White else outlineColor, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}
