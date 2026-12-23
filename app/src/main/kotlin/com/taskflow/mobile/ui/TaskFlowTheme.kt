package com.taskflow.mobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object TaskFlowColors {
    val Bg = Color(0xFFF4F4F0)
    val Surface = Color(0xFFFFFFFF)
    val Border = Color(0xFFE2E2DA)
    val Text = Color(0xFF141412)
    val Muted = Color(0xFF64645C)
    val Accent = Color(0xFF006A0D)
    val AccentSoft = Color(0xFFE6F4E8)
    val Danger = Color(0xFFB42318)
    val DangerSoft = Color(0xFFFEF2F2)
    val Warn = Color(0xFF92400E)
    val WarnSoft = Color(0xFFFEF3C7)
    val BannerOrangeBg = Color(0xFFFFEDD5)
    val BannerOrangeText = Color(0xFF7C2D12)
    val BannerBlueBg = Color(0xFFDBEAFE)
    val BannerBlueText = Color(0xFF1E40AF)
    val ToastGreenBg = Color(0xFFDCFCE7)
    val ToastGreenText = Color(0xFF166534)
}

private val LightColors = lightColorScheme(
    primary = TaskFlowColors.Accent,
    onPrimary = Color.White,
    background = TaskFlowColors.Bg,
    surface = TaskFlowColors.Surface,
    onBackground = TaskFlowColors.Text,
    onSurface = TaskFlowColors.Text,
    error = TaskFlowColors.Danger,
    outline = TaskFlowColors.Border
)

@Composable
fun TaskFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
