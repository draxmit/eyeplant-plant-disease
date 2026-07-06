package com.example.eyeplant.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.eyeplant.utils.ChatMessage
import com.example.eyeplant.utils.ChatMessageSerializer

data class ChatResponse(
    val chat_id: String,
    val content: List<ChatString>
)

data class ChatRequest(
    val user_id: String,
    val content: List<ChatMessage>
) {
    fun toJson(context: Context): List<ChatString> {
        val newContent: List<ChatString> = content.map {
            val encodedImage = if (it.imageUri != null) {
                Url.encodeImageToBase64(it.imageUri, context)
            } else {
                ""
            }

            ChatString(
                text = it.text,
                imageUri = encodedImage,
                isSent = it.isSent,
                timestamp = it.timestamp
            )
        }
        Log.d("JSON", "toJson: $newContent")

        return newContent
    }
}

data class ChatInsertResponse(
    val message: String,
    val chat_id: String
)

data class ChatUpdateResponse(
    val message: String
)

data class ChatDeleteResponse(
    val message: String
)
