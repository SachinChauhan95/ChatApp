package com.example.firstcomposeexample.swipecardsapp

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class SwipeViewModel : ViewModel() {

    private val _cards = MutableStateFlow(
        List(10) {
            CardData(
                id = it,
                title = "Card #$it",
                color = Color(
                    Random.nextFloat(),
                    Random.nextFloat(),
                    Random.nextFloat(),
                    1f
                )
            )
        }
    )
    val cards = _cards.asStateFlow()

    fun removeTopCard() {
        _cards.value = _cards.value.drop(1)
    }

    fun undoCard(card: CardData) {
        _cards.value = listOf(card) + _cards.value
    }
}