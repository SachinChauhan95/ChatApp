package com.example.firstcomposeexample.swipecardsapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun SwipeCardStack(
    cards: List<CardData>,
    onSwiped: (CardData) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        cards.take(3).reversed().forEachIndexed { index, card ->

            val scale = 1f - (index * 0.05f)
            val offsetY = (index * 20).dp

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationY = offsetY.toPx()
                    }
            ) {
                SwipeCard(
                    card = card,
                    onSwiped = onSwiped
                )
            }
        }
    }
}