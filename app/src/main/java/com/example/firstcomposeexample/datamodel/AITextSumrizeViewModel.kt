package com.example.firstcomposeexample.datamodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


class AITextSumrizeViewModel : ViewModel() {

    private val repository = ChatAITextRepository()
    var aiResponse by mutableStateOf("")
    fun sendPrompt(prompt: String) {

        viewModelScope.launch {
            aiResponse = "Loading..."
            try {
                aiResponse = repository.askAI(prompt)
            } catch (e: Exception) {
                aiResponse = e.message ?: "Error"
            }
        }

    }
}