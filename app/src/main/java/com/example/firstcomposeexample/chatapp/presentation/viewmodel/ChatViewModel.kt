package com.example.firstcomposeexample.chatapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstcomposeexample.chatapp.data.local.ChatEntity
import com.example.firstcomposeexample.chatapp.data.local.MessageEntity
import com.example.firstcomposeexample.mapper.toChatMessage
import com.example.firstcomposeexample.chatapp.data.repository.ChatRepositoryImp
import com.example.firstcomposeexample.chatapp.domain.usecase.RenameChatUseCase
import com.example.firstcomposeexample.chatapp.domain.usecase.StreamMessageUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepositoryImp
) : ViewModel() {

    private val _currentChatId = MutableStateFlow<Int?>(null)
    val currentChatId: StateFlow<Int?> = _currentChatId

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming

    private var streamingJob: Job? = null

    val chats = repository.getChats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    private var recentlyDeletedChats: List<ChatEntity> = emptyList()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedChats = MutableStateFlow<Set<Int>>(emptySet())
    val selectedChats: StateFlow<Set<Int>> = _selectedChats

    val isSelectionMode: StateFlow<Boolean> =
        _selectedChats.map { it.isNotEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val filteredChats = combine(
        repository.getChats(),
        _searchQuery
    ) { chats, query ->
        if (query.isBlank()) chats else chats.filter { it.title.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val messages = _currentChatId
        .flatMapLatest { chatId ->
            if (chatId != null) repository.getMessages(chatId) else flowOf(emptyList())
        }
        .map { list -> list.map { it.toChatMessage() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

    val streamingMessage = MutableStateFlow<String?>(null)

    fun createNewChat(onCreated: () -> Unit) {
        viewModelScope.launch {
            val id = repository.createChat()
            _currentChatId.value = id
            onCreated()
        }
    }

    fun selectChat(chatId: Int, onSelected: () -> Unit) {
        _currentChatId.value = chatId
        onSelected()
    }

    fun sendMessage(
        text: String,
        onAiResponse: ((String) -> Unit)? = null
    ) {
        val chatId = _currentChatId.value ?: return

        streamingJob = viewModelScope.launch {
            try {
                _loading.value = true

                // 1. Save user message
                repository.insertUserMessage(chatId, text)

                val history = repository.getMessagesOnce(chatId)

                // 2. Update title (first message)
                if (history.size == 1) {
                    repository.updateChatTitle(chatId, text.take(20))
                }

                // 3. Prepare streaming
                var aiText = ""

                // 4. 🔥 STREAMING STARTS HERE
                _isStreaming.value = true
                // We use the streamingMessage state to show live updates.
                // Removed redundant repository.insertBotMessage(chatId, "") which caused an extra bubble.
                StreamMessageUseCase(repository)(chatId, history)
                    .collect { chunk ->
                        aiText += chunk
                        streamingMessage.value = aiText
                        onAiResponse?.invoke(aiText)
                    }

                // 5. Clear streaming state BEFORE saving to DB
                // This ensures the UI swaps the streaming bubble for the persisted bubble without flicker.
                streamingMessage.value = null
                _isStreaming.value = false

                // 6. Save final message to DB
                if (aiText.isNotBlank()) {
                    repository.insertBotMessage(chatId, aiText)
                }

            } catch (e: Exception) {
                streamingMessage.value = null
                _isStreaming.value = false
                repository.insertBotMessage(chatId, "Error: ${e.localizedMessage}")
            } finally {
                _loading.value = false
                streamingJob = null
            }
        }
    }

    fun cancelStreaming() {
        streamingJob?.cancel()
        streamingJob = null
        streamingMessage.value = null
        _isStreaming.value = false
        _loading.value = false
    }

    fun deleteChat(chat: ChatEntity) {
        viewModelScope.launch {
            recentlyDeletedChats = listOf(chat)
            repository.deleteChat(chat.id)
            if (_currentChatId.value == chat.id) _currentChatId.value = null
        }
    }

    fun undoDelete() {
        viewModelScope.launch {
            recentlyDeletedChats.forEach { repository.insertChat(it) }
            recentlyDeletedChats = emptyList()
        }
    }

    fun updateSearch(query: String) { _searchQuery.value = query }
    fun togglePin(chat: ChatEntity) { viewModelScope.launch { repository.togglePin(chat) } }
    
    fun renameChat(chatId: Int, newTitle: String) {
        viewModelScope.launch {
            RenameChatUseCase(repository)(chatId, newTitle)
        }
    }

    fun toggleSelection(chatId: Int) {
        val current = _selectedChats.value.toMutableSet()
        if (current.contains(chatId)) current.remove(chatId) else current.add(chatId)
        _selectedChats.value = current
    }

    fun clearSelection() { _selectedChats.value = emptySet() }

    fun deleteSelected() {
        viewModelScope.launch {
            val toDelete = filteredChats.value.filter { it.id in selectedChats.value }
            recentlyDeletedChats = toDelete
            toDelete.forEach { repository.deleteChat(it.id) }
            clearSelection()
        }
    }

    fun pinSelected() {
        viewModelScope.launch {
            filteredChats.value.filter { it.id in selectedChats.value }.forEach {
                repository.togglePin(it)
            }
            clearSelection()
        }
    }
}
