package com.copsiitbhu.quidgametasks_android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors
import kotlin.math.min

/**
 * Draws a simple pie chart with a legend.
 * Parameters:
 *  - activeCount, doneCount, eliminatedCount: counts used to compute slices.
 *  - size: diameter of the pie (default 160.dp)
 */
@Composable
fun ChartPie(
    activeCount: Int,
    doneCount: Int,
    eliminatedCount: Int,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp
) {
    val total = (activeCount + doneCount + eliminatedCount).coerceAtLeast(1)
    val activeAngle = 360f * (activeCount.toFloat() / total)
    val doneAngle = 360f * (doneCount.toFloat() / total)
    val eliminatedAngle = 360f * (eliminatedCount.toFloat() / total)

    Column(modifier = modifier, verticalArrangement = Arrangement.Center) {
        Canvas(modifier = Modifier
            .size(size)
            .padding(8.dp)) {
            val canvasSize = Size(size.toPx(), size.toPx())
            val padding = 4.dp.toPx()
            val diameter = min(canvasSize.width, canvasSize.height) - padding * 2
            val left = (size.toPx() - diameter) / 2f
            val top = left
            var startAngle = -90f

            // Active (gray / inactive color from screenshot)
            drawArc(
                color = AppColors.gray,
                startAngle = startAngle,
                sweepAngle = activeAngle,
                useCenter = true,
                topLeft = androidx.compose.ui.geometry.Offset(left, top),
                size = Size(diameter, diameter)
            )
            startAngle += activeAngle

            // Done (teal)
            drawArc(
                color = AppColors.eerieGreen,
                startAngle = startAngle,
                sweepAngle = doneAngle,
                useCenter = true,
                topLeft = androidx.compose.ui.geometry.Offset(left, top),
                size = Size(diameter, diameter)
            )
            startAngle += doneAngle

            // Eliminated (hot pink)
            drawArc(
                color = AppColors.hotPink,
                startAngle = startAngle,
                sweepAngle = eliminatedAngle,
                useCenter = true,
                topLeft = androidx.compose.ui.geometry.Offset(left, top),
                size = Size(diameter, diameter)
            )

            // subtle inner ring (stroke) to match card border aesthetic
            drawArc(
                color = Color(0x22000000),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(left + diameter*0.05f, top + diameter*0.05f),
                size = Size(diameter * 0.9f, diameter * 0.9f),
                style = Stroke(width = diameter * 0.02f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        // Legend: Active / Done / Dead with counts (small, monospace)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            LegendItem(color = AppColors.gray, label = "Active", count = activeCount)
            LegendItem(color = AppColors.eerieGreen, label = "Done", count = doneCount)
            LegendItem(color = AppColors.hotPink, label = "Dead", count = eliminatedCount)
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, count: Int) {
    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Box(modifier = Modifier
            .size(12.dp)
            .padding(2.dp)
            .background(color = color, shape = androidx.compose.foundation.shape.RoundedCornerShape(3.dp)))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "$count $label", fontFamily = FontFamily.Monospace, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
    }
}
