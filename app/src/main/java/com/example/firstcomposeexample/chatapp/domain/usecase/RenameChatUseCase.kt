package com.example.firstcomposeexample.chatapp.domain.usecase

import com.example.firstcomposeexample.chatapp.domain.repository.ChatRepository

class RenameChatUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chatId: Int,
        newTitle: String
    ) {
        val title = newTitle.trim()

        if (title.isEmpty()) return

        repository.renameChat(chatId, title)
    }
}