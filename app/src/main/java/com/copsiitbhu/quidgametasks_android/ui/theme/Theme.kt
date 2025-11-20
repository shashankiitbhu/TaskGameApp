package com.copsiitbhu.quidgametasks_android.ui.theme


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = AppColors.hotPink,
    secondary = AppColors.eerieGreen,
    background = AppColors.background,
    surface = AppColors.gray,
    onPrimary = AppColors.white,
    onBackground = AppColors.white
)

private val LightColors = lightColorScheme(
    primary = AppColors.hotPink,
    secondary = AppColors.eerieGreen,
    background = AppColors.lightBackground,
    surface = AppColors.white,
    onPrimary = AppColors.white,
    onBackground = AppColors.gray
)

val Shapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp)
)
@Composable
fun SquidGameTasksTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
