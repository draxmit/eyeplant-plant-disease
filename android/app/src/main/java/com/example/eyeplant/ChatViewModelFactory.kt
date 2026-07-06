//package com.example.eyeplant
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//import com.google.ai.client.generativeai.GenerativeModel
//
//class ChatViewModelFactory(
//    private val generativeModel: GenerativeModel
//) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return ChatViewModel(generativeModel) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}
