package com.example.firstcomposeexample.chatapp.domain.usecase

import com.example.firstcomposeexample.chatapp.data.local.MessageEntity
import com.example.firstcomposeexample.chatapp.domain.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class StreamMessageUseCase(
    private val repository: ChatRepository
) {
    operator fun invoke(
        chatId: Int,
        messages: List<MessageEntity>
    ): Flow<String> = flow {

        repository.streamMessage(chatId, messages)
            .collect { chunk ->

                // 🔥 simulate typing
                chunk.forEach { char ->
                    emit(char.toString())
                    delay(10)
                }
            }
    }
}