package com.example.firstcomposeexample.chatapp.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.firstcomposeexample.chatapp.domain.model.ChatItem
import com.example.firstcomposeexample.chatapp.presentation.viewmodel.ChatViewModel
import com.example.firstcomposeexample.chatapp.data.local.ChatEntity
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(viewModel: ChatViewModel) {

    val chats by viewModel.filteredChats.collectAsState(initial = emptyList<ChatEntity>())
    val search by viewModel.searchQuery.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var selectedChat by remember { mutableStateOf<ChatEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val selectedChats by viewModel.selectedChats.collectAsState()
    val isSelectionMode by viewModel.isSelectionMode.collectAsState()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }, // ✅ ADD THIS

        topBar = {
            if (isSelectionMode) {
                TopAppBar(
                    title = { Text("${selectedChats.size} selected") },

                    navigationIcon = {
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },

                    actions = {
                        IconButton(onClick = { viewModel.pinSelected() }) {
                            Icon(Icons.Default.Star, contentDescription = "Pin")
                        }

                        IconButton(
                            onClick = {
                                val count = selectedChats.size

                                viewModel.deleteSelected()

                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "$count chats deleted",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )

                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undoDelete()
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = { Text("Chats") }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                TextField(
                    value = search,
                    onValueChange = {
                        viewModel.updateSearch(it)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    placeholder = { Text("Search chats...") }
                )

                // 🟡 CENTER → New Chat Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),   // ⭐ takes middle space
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { viewModel.createNewChat {} }
                    ) {
                        Text("➕ New Chat")
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth(),   // ⭐ takes middle space
                    contentAlignment = Alignment.Center
                ) {
                    LazyColumn {
                        items(
                            items = chats,
                            key = { it.id }   // ⭐ important for animation
                        ) { chat ->

                            ChatItem(
                                chat = chat,
                                isSelected = selectedChats.contains(chat.id), // ✅ IMPORTANT
                                onClick = {
                                    viewModel.selectChat(chat.id) {
                                        // open chat
                                    }
                                },

                                onDelete = { deletedChat ->

                                    viewModel.deleteChat(deletedChat)

                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "${deletedChat.title} deleted",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )

                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoDelete()
                                        }
                                    }
                                },

                                onPin = {
                                    viewModel.togglePin(chat)
                                },

                                onLongClick = {
                                    viewModel.toggleSelection(chat.id)   // ✅ multi-select
                                },

                                // 🔥 NEW (from 3-dot menu)
                                onRename = { selected ->
                                    selectedChat = selected
                                    showDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }


    // Rename chat title dialog
    if (showDialog && selectedChat != null) {
        RenameChatTitleDialog(
            currentTitle = selectedChat!!.title,
            onDismiss = { showDialog = false },
            onConfirm = { newTitle ->
                viewModel.renameChat(selectedChat!!.id, newTitle)
                showDialog = false
            }
        )
    }


}
/*

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatListScreenPreview() {

    val fakeDao = FakeChatDao()

    val repository = ChatRepository(
        api = RetrofitInstance.api, // not used in preview
        dao = fakeDao
    )

    val viewModel = ChatViewModel(repository)

    MaterialTheme {
        ChatListScreen(viewModel)
    }
}
*/
