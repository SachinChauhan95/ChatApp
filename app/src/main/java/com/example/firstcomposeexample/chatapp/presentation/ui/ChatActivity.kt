package com.example.firstcomposeexample.chatapp.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.firstcomposeexample.chatapp.data.remote.RetrofitInstance
import com.example.firstcomposeexample.chatapp.data.local.ChatDatabase
import com.example.firstcomposeexample.chatapp.data.repository.ChatRepositoryImp
import com.example.firstcomposeexample.chatapp.presentation.viewmodel.ChatViewModel

class ChatActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = ChatDatabase.Companion.getDatabase(this)
        val dao = db.chatDao()

        val repository = ChatRepositoryImp(
            api = RetrofitInstance.api,
            dao = dao
        )
        val viewModel = ChatViewModel(repository)

        setContent {
            var showProfile by remember { mutableStateOf(true) }

            if (showProfile) {
                // Show the animated profile screen first
                ProfileScreen(onStartChat = {
                    showProfile = false
                })
            } else {
                DashBoard(viewModel)
            }
        }
    }
}