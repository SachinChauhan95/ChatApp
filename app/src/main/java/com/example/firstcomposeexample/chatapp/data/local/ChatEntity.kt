package com.example.firstcomposeexample.chatapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,

    val isPinned: Boolean = false,   // ⭐ NEW
    val timestamp: Long = System.currentTimeMillis() // ⭐ NEW
)