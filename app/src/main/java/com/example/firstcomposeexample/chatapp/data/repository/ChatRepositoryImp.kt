package com.example.firstcomposeexample.chatapp.data.repository

import com.example.firstcomposeexample.chatapp.data.local.ChatDao
import com.example.firstcomposeexample.chatapp.data.local.ChatEntity
import com.example.firstcomposeexample.chatapp.data.local.MessageEntity
import com.example.firstcomposeexample.chatapp.data.remote.ContentRequest
import com.example.firstcomposeexample.chatapp.data.remote.GeminiApi
import com.example.firstcomposeexample.chatapp.data.remote.GeminiRequest
import com.example.firstcomposeexample.chatapp.data.remote.TextPart
import com.example.firstcomposeexample.chatapp.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class ChatRepositoryImp(
    private val api: GeminiApi,
    private val dao: ChatDao
) : ChatRepository {

    private val API_KEY = "AIzaSyAHZAWUy9IauRfM87FLAv18nnbjsAT8840"

    override fun streamMessage(
        chatId: Int,
        messages: List<MessageEntity>
    ): Flow<String> = flow {
        val prompt = messages.joinToString("\n") {
            "${it.role}: ${it.text}"
        }

        val request = GeminiRequest(
            contents = listOf(ContentRequest(listOf(TextPart(prompt))))
        )

        try {
            // api.streamChat returns a List<GeminiResponse> for the streaming endpoint
            val responses = api.streamChat(API_KEY, request)

            responses.forEach { response ->
                response.candidates.forEach { candidate ->
                    candidate.content.parts.forEach { part ->
                        emit(part.text) // 🔥 emit chunks
                    }
                }
            }
        } catch (e: Exception) {
            emit("Error: ${e.localizedMessage}")
        }
    }

    override suspend fun sendMessage(chatId: Int, messages: List<MessageEntity>): String {
        val prompt = messages.joinToString("\n") { "${it.role}: ${it.text}" }
        val request = GeminiRequest(
            contents = listOf(ContentRequest(listOf(TextPart(prompt))))
        )
        val response = api.chat(API_KEY, request)
        val aiText = response.candidates.first().content.parts.first().text
        insertBotMessage(chatId, aiText)
        return aiText
    }

    override fun getChats() = dao.getAllChats()
    override fun getMessages(chatId: Int) = dao.getMessages(chatId)

    override suspend fun createChat(): Int {
        return dao.insertChat(ChatEntity(title = "New Chat")).toInt()
    }

    override suspend fun insertUserMessage(chatId: Int, text: String) {
        dao.insertMessage(MessageEntity(chatId = chatId, role = "user", text = text))
    }

    override suspend fun insertBotMessage(chatId: Int, text: String) {
        dao.insertMessage(MessageEntity(chatId = chatId, role = "model", text = text))
    }

    override suspend fun getMessagesOnce(chatId: Int): List<MessageEntity> {
        return dao.getMessages(chatId).first()
    }

    override suspend fun updateChatTitle(chatId: Int, title: String) {
        dao.updateChatTitle(chatId, title)
    }

    override suspend fun deleteChat(chatId: Int) {
        dao.deleteMessages(chatId)
        dao.deleteChat(chatId)
    }

    override suspend fun delete(chat: ChatEntity) = dao.delete(chat)
    override suspend fun togglePin(chat: ChatEntity) = dao.updatePin(chat.id, !chat.isPinned)
    override suspend fun renameChat(chatId: Int, newTitle: String) =
        dao.updateChatTitle(chatId, newTitle)

    override suspend fun insertChat(chat: ChatEntity) = dao.insertChat(chat)
}
