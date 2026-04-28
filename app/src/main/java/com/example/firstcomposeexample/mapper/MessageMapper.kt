package com.example.firstcomposeexample.mapper

import com.example.firstcomposeexample.chatapp.domain.model.ChatMessage
import com.example.firstcomposeexample.chatapp.data.local.MessageEntity

fun MessageEntity.toChatMessage(): ChatMessage {
    return ChatMessage(role, text)
}