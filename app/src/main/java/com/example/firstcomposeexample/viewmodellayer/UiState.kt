package com.example.firstcomposeexample.viewmodellayer

import com.example.firstcomposeexample.modellayer.MvvmUser

data class UiState(
    val isLoading: Boolean = false,
    val data: List<MvvmUser> = emptyList(),
    val error: String? = null
)