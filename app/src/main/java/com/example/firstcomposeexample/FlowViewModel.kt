package com.example.firstcomposeexample

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class FlowViewModel : ViewModel() {

    private val _counterFlow = MutableStateFlow(0)
    val counterFlow: StateFlow<Int> = _counterFlow

    init {

        val flow = flow {
            emit(5)
            emit(4)
            emit(1)
        }

        viewModelScope.launch {
            flow.map { it * 2 }
                .filter { it > 2 }
                .collect {
                    delay(1000)
                    _counterFlow.value = it
                }

        }

    }
}