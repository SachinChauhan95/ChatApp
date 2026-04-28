package com.example.firstcomposeexample.chatapp.domain.repository

import com.example.firstcomposeexample.chatapp.data.local.ChatEntity
import com.example.firstcomposeexample.chatapp.data.local.MessageEntity
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

        fun streamMessage(
            chatId: Int,
            messages: List<MessageEntity>
        ): Flow<String> // 🔥 streaming chunks

    suspend fun sendMessage(chatId: Int, messages: List<MessageEntity>): String
    fun getChats(): Flow<List<ChatEntity>>
    fun getMessages(chatId: Int): Flow<List<MessageEntity>>
    suspend fun createChat(): Int
    suspend fun insertUserMessage(chatId: Int, text: String)
    suspend fun insertBotMessage(chatId: Int, text: String)
    suspend fun getMessagesOnce(chatId: Int): List<MessageEntity>
    suspend fun updateChatTitle(chatId: Int, title: String)
    suspend fun deleteChat(chatId: Int)
    suspend fun delete(chat: ChatEntity)
    suspend fun togglePin(chat: ChatEntity)
    suspend fun renameChat(chatId: Int, newTitle: String)
    suspend fun insertChat(chat: ChatEntity): Long
}
