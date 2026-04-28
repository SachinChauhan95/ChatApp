package com.example.firstcomposeexample.chatapp.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.firstcomposeexample.chatapp.presentation.viewmodel.ChatViewModel

@Composable
fun DashBoard(viewModel: ChatViewModel) {

    val currentChatId by viewModel.currentChatId.collectAsState()

    if (currentChatId == null) {
        ChatListScreen(viewModel)
    } else {
        ChatScreen(viewModel)
    }
}