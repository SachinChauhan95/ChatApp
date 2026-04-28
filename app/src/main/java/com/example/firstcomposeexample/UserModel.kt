package com.example.firstcomposeexample
import androidx.lifecycle.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserModel : ViewModel() {
    val _state = MutableStateFlow("Idle")
    val state: StateFlow<String> = _state

    fun loadData() {
        viewModelScope.launch {
            _state.value = "Loading..."

            val result = withContext(Dispatchers.IO) {
                delay(3000)
                "Data Loaded from IO"
            }

            _state.value = result
        }
    }
}
