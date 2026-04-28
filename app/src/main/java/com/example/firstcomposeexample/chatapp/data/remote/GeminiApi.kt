package com.example.firstcomposeexample.chatapp.data.remote

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiApi {

    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun chat(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse

    @POST("v1beta/models/gemini-2.5-flash:streamGenerateContent")
    suspend fun streamChat(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): List<GeminiResponse>
}
