package com.example.firstcomposeexample.datamodel

class ChatAITextRepository {

    private val apiKey = "AIzaSyAKhDqSaSjme6Sq7BAJGkO0mRalQ6YKWko"
    suspend fun askAI(prompt: String): String {
        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(prompt)
                    )
                )
            )
        )

        val response =
            RetrofitClient.api.generateContent(apiKey, request)

        if (response.isSuccessful) {
            val body = response.body()
            val aiText = body?.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
            return aiText ?: "Empty AI response"
        }
        return "Error: ${response.code()}"
    }
}