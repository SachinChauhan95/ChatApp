package com.example.firstcomposeexample.uilayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.firstcomposeexample.modellayer.MvvmUserRepository
import com.example.firstcomposeexample.viewmodellayer.MvvmUserViewModel

class UserViewModelFactory(
    private val repository: MvvmUserRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MvvmUserViewModel(repository) as T
    }
}