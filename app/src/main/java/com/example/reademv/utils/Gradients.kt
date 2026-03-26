package com.example.reademv.utils

import androidx.compose.ui.graphics.Brush
import com.example.reademv.ui.theme.primaryDark
import com.example.reademv.ui.theme.primaryLight

object Gradients {
    val cardGradient = Brush.verticalGradient(
        colors = listOf(primaryLight, primaryDark),
        startY = 0.5f,
        endY = Float.POSITIVE_INFINITY
    )
}
