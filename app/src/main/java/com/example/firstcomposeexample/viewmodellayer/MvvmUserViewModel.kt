package com.example.firstcomposeexample.viewmodellayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstcomposeexample.modellayer.MvvmUserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MvvmUserViewModel (
    private val repository: MvvmUserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    fun loadUsers() {
        viewModelScope.launch {

            _uiState.value = UiState(isLoading = true)

            try {
                val result = repository.getUsers()

                _uiState.value = UiState(
                    data = result
                )

            } catch (e: Exception) {

                _uiState.value = UiState(
                    error = e.message
                )
            }
        }
    }
}