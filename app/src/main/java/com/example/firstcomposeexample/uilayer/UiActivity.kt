package com.example.firstcomposeexample.uilayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firstcomposeexample.modellayer.MvvmUserApiService
import com.example.firstcomposeexample.modellayer.MvvmUserRepository
import com.example.firstcomposeexample.viewmodellayer.MvvmUserViewModel

class UiActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val api = MvvmUserApiService()
        val repository = MvvmUserRepository(api)
        val factory = UserViewModelFactory(repository)

        setContent {
            val viewModel: MvvmUserViewModel = viewModel(factory = factory)
            UserScreen(viewModel)
        }
    }


    @Composable
    fun UserScreen(viewModel: MvvmUserViewModel) {

        val state by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            viewModel.loadUsers()
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center

        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator()
                    }
                    state.data.isNotEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            state.data.forEach {
                                Text(
                                    text = it.name,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    state.error != null -> {
                        Text(
                            text = "Error: ${state.error}",
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

}