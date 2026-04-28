package com.example.firstcomposeexample.chatapp.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeChatDao : ChatDao {

    private val chats = mutableListOf<ChatEntity>()
    private val messages = mutableListOf<MessageEntity>()

    private var chatIdCounter = 1
    private var messageIdCounter = 1

    // 🥇 Insert Chat
    override suspend fun insertChat(chat: ChatEntity): Long {
        val newChat = chat.copy(id = chatIdCounter++)
        chats.add(newChat)
        return newChat.id.toLong()
    }

    // 🥈 Get All Chats
    override fun getAllChats(): Flow<List<ChatEntity>> {
        return flowOf(chats)
    }


    override suspend fun insertMessage(message: MessageEntity) {
        messages.add(message)   // ✅ SIMPLE FIX
    }

    override fun getMessages(chatId: Int): Flow<List<MessageEntity>> {
        TODO("Not yet implemented")
    }

    override suspend fun updateChatTitle(chatId: Int, title: String) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteChat(chatId: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteMessages(chatId: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun updatePin(chatId: Int, isPinned: Boolean) {
        TODO("Not yet implemented")
    }

    override suspend fun delete(chat: ChatEntity) {
        TODO("Not yet implemented")
    }

}