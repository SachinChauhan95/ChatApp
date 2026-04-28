package com.example.firstcomposeexample.chatapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,   // ✅ PRIMARY KEY

    val chatId: Int,   // ✅ just a normal column

    val role: String,
    val text: String
)