package com.example.eyeplant.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object Url {
    const val BASE_URL = "http://10.0.2.2:5000/"
    const val STORAGE_PERMISSION_CODE = 101
    const val CAMERA_PERMISSION_CODE =102
    fun encodeBitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
    fun decodeBase64ToBitmap(base64Str: String): Bitmap {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    }
    fun encodeImageToBase64(uri: Uri, context: Context): String {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes()
        inputStream?.close()
        return if (bytes != null) Base64.encodeToString(bytes, Base64.DEFAULT) else ""
    }
    fun base64ToTempFileUri(context: Context, base64Str: String): Uri {
        val bytes = Base64.decode(base64Str, Base64.DEFAULT)
        val file = File.createTempFile("image_", ".jpg", context.cacheDir)
        FileOutputStream(file).use { it.write(bytes) }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }
}