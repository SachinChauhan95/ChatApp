package com.example.firstcomposeexample.chatapp.data.remote


data class GeminiRequest(
    val contents: List<ContentRequest>
)

data class ContentRequest(
    val parts: List<TextPart>
)

data class TextPart(
    val text: String
)