package com.example.eyeplant.utils

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ChatApiService {
    @GET("chats/{user_id}")
    fun getChats(@Path("user_id") userId: String): Call<List<ChatResponse>>

    @POST("chats")
    fun insertChat(@Body chatRequest: ChatRequest): Call<ChatInsertResponse>

    @PATCH("chats/{chat_id}")
    fun updateChat(@Path("chat_id") chatId: String, @Body chatRequest: List<ChatString>): Call<ChatUpdateResponse>

    @DELETE("chats/{chat_id}")
    fun deleteChat(@Path("chat_id") chatId: String): Call<ChatDeleteResponse>
}
