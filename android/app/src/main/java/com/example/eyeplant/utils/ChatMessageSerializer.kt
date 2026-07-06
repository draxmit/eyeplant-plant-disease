package com.example.eyeplant.utils

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Utility class to handle serialization and deserialization of ChatMessages
 */
object ChatMessageSerializer {

    /**
     * Serialize a list of ChatMessages to a JSON string
     */
//    fun serializeMessages(messages: List<ChatString>, context: Context): String {
//        val jsonArray = JSONArray()
//
//        messages.forEach { message ->
//            val jsonObject = JSONObject()
//            jsonObject.put("text", message.text)
//            jsonObject.put("isSent", message.isSent)
//            jsonObject.put("timestamp", message.timestamp)
//            val beforesaving = message
//            // Handle image Uri by saving it to internal storage and storing the path
//            if ( beforesaving.imageUri != null) {
//                val imagePath = saveImageToInternalStorage(beforesaving.imageUri, context)
//                jsonObject.put("imagePath", imagePath)
//            } else {
//                jsonObject.put("imagePath", JSONObject.NULL)
//            }
//
//            jsonArray.put(jsonObject)
//        }
//
//        return jsonArray.toString()
//    }

    /**
     * Deserialize a JSON string to a list of ChatMessages
     */
    fun deserializeMessages(jsonString: String): List<ChatMessage> {
        val messages = mutableListOf<ChatMessage>()

        try {
            val jsonArray = JSONArray(jsonString)

            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)

                val text = jsonObject.getString("text")
                val isSent = jsonObject.getBoolean("isSent")
                val timestamp = jsonObject.getString("timestamp")

                // Handle image path - convert to Uri if exists
                val imageUri = if (!jsonObject.isNull("imagePath")) {
                    val imagePath = jsonObject.getString("imagePath")
                    Uri.parse(imagePath)
                } else {
                    null
                }

                messages.add(ChatMessage(text, imageUri, isSent, timestamp))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return messages
    }

    /**
     * Save an image to internal storage and return its path
     */
    private fun saveImageToInternalStorage(uri: Uri, context: Context): String {
        val uniqueFileName = "img_${UUID.randomUUID()}.jpg"
        val directory = File(context.filesDir, "chat_images")
        if (!directory.exists()) {
            directory.mkdirs()
        }

        val file = File(directory, uniqueFileName)

        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }

        return Uri.fromFile(file).toString()
    }

    /**
     * Load an image from internal storage
     */
    fun getImageFromInternalStorage(imagePath: String): Uri? {
        return try {
            Uri.parse(imagePath)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
