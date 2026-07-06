package com.example.eyeplant.utils

import android.net.Uri

data class ChatMessage(
    val text: String,
    val imageUri: Uri? = null,
    val isSent: Boolean,
    val timestamp: String
)

data class ChatString(
    val text: String,
    val imageUri: String,
    val isSent: Boolean,
    val timestamp: String
)

fun ChatMessage.toChatString(): ChatString {
    return ChatString(
        text = this.text,
        imageUri = this.imageUri?.toString() ?: "",
        isSent = this.isSent,
        timestamp = this.timestamp
    )
}

//fun ChatString.toChatMessage(): ChatMessage {
//    return ChatMessage(
//        text = this.text,
//        imageUri = if (this.imageUri.isNotEmpty()) Url.decodeBase64ToBitmap(this.imageUri),
//        isSent = this.isSent,
//        timestamp = this.timestamp
//    )
//}
