//package com.example.eyeplant
//import android.util.Log
//import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.example.eyeplant.utils.ChatMessage
//import com.google.ai.client.generativeai.GenerativeModel
//import kotlinx.coroutines.launch
//
//class ChatViewModel(
//    private val generativeModel: GenerativeModel
//) : ViewModel() {
//    // LiveData for handling AI responses
//    private val _aiResponse = MutableLiveData<ChatMessage>()
//    val aiResponse: LiveData<ChatMessage> = _aiResponse
//
//    // Error handling
//    private val _errorMessage = MutableLiveData<String>()
//    val errorMessage: LiveData<String> = _errorMessage
//
//    // Function to send message and get AI response
//    fun sendMessageToGemini(messageText: String) {
//        viewModelScope.launch {
//            try {
//                // Configure the prompt or context
//                val prompt = "You are a helpful AI assistant for a plant identification app. " +
//                        "Respond concisely and helpfully. " +
//                        "The user's message is: $messageText"
//
//                // Send request to Gemini
//                val response = generativeModel.generateContent(prompt)
//
//                // Create AI response message
//                val aiMessage = ChatMessage(
//                    text = response.text ?: "I couldn't generate a response.",
//                    imageUri = null,
//                    isSent = false, // AI messages are typically not 'sent'
//                    timestamp = getCurrentTime().toString()
//                )
//
//                // Post the AI response
//                _aiResponse.postValue(aiMessage)
//            } catch (e: Exception) {
//                // Handle potential errors
//                _errorMessage.postValue("AI Error: ${e.localizedMessage}")
//                Log.e("ChatViewModel", "Gemini AI Error", e)
//            }
//        }
//    }
//    fun getCurrentTime(): Long = System.currentTimeMillis()
//}