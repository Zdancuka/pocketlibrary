package com.example.pocketlibrary.ui.screen.elements

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Рисует у правого края тонкий ползунок, если содержимое можно прокручивать.
 * Ставить ПЕРЕД verticalScroll(state): тогда ползунок не уезжает вместе с содержимым.
 */
fun Modifier.verticalScrollIndicator(
    state : ScrollState ,
    color : Color ,
    thickness : Dp = 4.dp ,
    minThumbHeight : Dp = 24.dp
) : Modifier = drawWithContent {
    drawContent()

    val maxScroll = state.maxValue
    // До первого измерения maxValue = Int.MAX_VALUE; если прокручивать нечего, maxValue = 0
    if (maxScroll > 0 && maxScroll != Int.MAX_VALUE) {
        val viewport = size.height
        val total = viewport + maxScroll
        val thumbHeight = (viewport * viewport / total).coerceIn(minThumbHeight.toPx() , viewport)
        val thumbTop = (viewport - thumbHeight) * (state.value / maxScroll.toFloat())

        drawRoundRect(
            color = color ,
            topLeft = Offset(size.width - thickness.toPx() , thumbTop),
            size = Size(thickness.toPx() , thumbHeight),
            cornerRadius = CornerRadius(thickness.toPx() / 2)
        )
    }
}