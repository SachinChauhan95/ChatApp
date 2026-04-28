package com.example.firstcomposeexample.swipecardsapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SwipeScreen(viewModel: SwipeViewModel = viewModel()) {

    val cards by viewModel.cards.collectAsState()

    var lastRemoved by remember { mutableStateOf<CardData?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {

        SwipeCardStack(
            cards = cards,
            onSwiped = {
                lastRemoved = it
                viewModel.removeTopCard()
            }
        )

        // Undo Button
        lastRemoved?.let {
            Button(
                onClick = {
                    viewModel.undoCard(it)
                    lastRemoved = null
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text("Undo")
            }
        }
    }
}