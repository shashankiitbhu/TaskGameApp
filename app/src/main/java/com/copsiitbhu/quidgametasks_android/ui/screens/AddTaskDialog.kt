package com.copsiitbhu.quidgametasks_android.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors
import java.util.*

/**
 * Pixel-focused AddTaskDialog:
 * - Outer hot-pink border with rounded corners
 * - Dark inner panel with teal-outlined TextFields
 * - Native DatePickerDialog + TimePickerDialog for deadline selection
 * - Buttons: left outlined "DO DO" (dismiss), right filled "ADD" (validate & add)
 *
 * onAdd(title, description, deadlineMillis)
 * onDismiss() — called when user cancels via "DO DO" or outside (if you enable)
 */
@Composable
fun AddTaskDialog(
    onAdd: (title: String, description: String?, deadlineMillis: Long) -> Unit,
    onDismiss: () -> Unit,
    defaultDeadlineMillis: Long = System.currentTimeMillis() + 24 * 60 * 60 * 1000L
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    // Calendar to store chosen deadline
    val calendar = remember { Calendar.getInstance().apply { timeInMillis = defaultDeadlineMillis } }
    var deadlineMillis by remember { mutableStateOf(calendar.timeInMillis) }
    var deadlineDisplay by remember { mutableStateOf(formatCalendar(calendar)) }

    val ctx = LocalContext.current

    // Create timePicker first so datePicker can call timePicker.show() after date selection.
    val timePicker = remember {
        TimePickerDialog(
            ctx,
            { _, hour, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hour)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                deadlineMillis = calendar.timeInMillis
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
    }

    val datePicker = remember {
        DatePickerDialog(
            ctx,
            { _, y, m, d ->
                // set date parts
                calendar.set(Calendar.YEAR, y)
                calendar.set(Calendar.MONTH, m)
                calendar.set(Calendar.DAY_OF_MONTH, d)

                // Show the time picker immediately after user picks a date
                // (timePicker was created above and is captured here)
                timePicker.show()

                // After time is picked (timePicker's listener will update calendar/deadlineMillis),
                // update display when timePicker dismisses. We update display now to show date change,
                // but final deadlineMillis will be set by timePicker listener.
                deadlineMillis = calendar.timeInMillis
                deadlineDisplay = formatCalendar(calendar)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    // Optional: when the timePicker completes, update the human display text (ensures accurate seconds)
    // We update deadlineDisplay here as well because timePicker's listener updates calendar.
    // The timePicker was created with a listener that updates calendar and deadlineMillis already.
    // We'll add a small LaunchedEffect to refresh display after deadlineMillis changes.
    LaunchedEffect(deadlineMillis) {
        deadlineDisplay = formatCalendar(calendar)
    }


    // Non-dismissible by default in original; caller controls visibility. Here Dialog onDismissRequest calls onDismiss.
    Dialog(onDismissRequest = { onDismiss() }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp)
                .border(width = 2.dp, color = AppColors.hotPink, shape = RoundedCornerShape(12.dp)),
            color = AppColors.hotPink,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .background(AppColors.hotPink, shape = RoundedCornerShape(12.dp))
            ) {
                // Title header (centered)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "NEW TASK",
                        color = AppColors.white,
                        fontSize = 20.sp,
                        letterSpacing = 2.sp
                    )
                }

                // Inner dark panel
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    color = AppColors.background,
                    shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
                ) {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title field - teal outline
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = { Text("Task Title", color = AppColors.eerieGreen.copy(alpha = 0.6f)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AppColors.eerieGreen,
                                unfocusedBorderColor = AppColors.eerieGreen.copy(alpha = 0.85f),
                                focusedTextColor = AppColors.white,
                                cursorColor = AppColors.eerieGreen,
                                focusedLabelColor = AppColors.eerieGreen
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Deadline display (click to open date/time pickers
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .border(width = 2.dp, color = AppColors.eerieGreen, shape = RoundedCornerShape(6.dp))
                                .clickable { datePicker.show() }        // only show datePicker; timePicker opens automatically
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text(text = "DEADLINE: $deadlineDisplay", color = AppColors.white, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Tap to set deadline (date → time)", color = AppColors.white.copy(alpha = 0.4f), fontSize = 11.sp)
                            }
                        }


                        Spacer(modifier = Modifier.height(14.dp))

                        // Buttons row: left outlined "DO DO" (dismiss), right filled pink "ADD"
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { onDismiss() },
                                modifier = Modifier.weight(1f).height(48.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent),
                                border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("CANCEL", color = AppColors.white, style = MaterialTheme.typography.labelLarge)
                            }

                            Button(
                                onClick = {
                                    if (title.isBlank()) return@Button
                                    onAdd(title.trim(), desc.trim().ifEmpty { null }, deadlineMillis)
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.hotPink),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("ADD", color = AppColors.white)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatCalendar(cal: Calendar): String {
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(cal.timeInMillis))
}
