package com.example.eyeplant

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.eyeplant.utils.ChatAdapter
import com.example.eyeplant.utils.ChatMessage
import com.example.eyeplant.utils.ChatMessageSerializer
import com.example.eyeplant.utils.ChatRequest
import com.example.eyeplant.utils.ChatResponse
import com.example.eyeplant.utils.ChatUpdateResponse
import com.example.eyeplant.utils.PredictionResponse
import com.example.eyeplant.utils.RetrofitClient
import com.example.eyeplant.utils.Url
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_CHAT_ID = "extra_chat_id"
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_CHAT_TITLE = "extra_chat_title"

        private const val TAG = "ChatActivity"
        private const val CAMERA_PERMISSION_CODE = 102
        private const val STORAGE_PERMISSION_CODE = 101
    }

    private lateinit var toolbar: Toolbar
    private lateinit var recyclerViewMessages: RecyclerView
    private lateinit var btnAttach: ImageButton
    private lateinit var btnCamera: ImageButton
    private lateinit var btnSend: ImageButton
    private lateinit var btnClosePreview: ImageButton
    private lateinit var editTextMessage: EditText
    private lateinit var imgPreview: ImageView
    private lateinit var imagePreviewContainer: CardView
    private lateinit var progressBar: ProgressBar
    private  lateinit var allroot : ConstraintLayout
    private var messageList = ArrayList<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter

    private var selectedImageUri: Uri? = null
    private var cameraImageUri: Uri? = null

    private val apiService = RetrofitClient.apiService
    private val chatApiService = RetrofitClient.chatApiService

    private var chatId: String? = null
    private var userId: String? = null
    private var isLoadingChat = false
    private var hasUnsavedChanges = false

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            imgPreview.setImageURI(it)
            imagePreviewContainer.visibility = View.VISIBLE
            btnSend.isEnabled = true
            hasUnsavedChanges = true
        }
    }

    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            cameraImageUri?.let {
                selectedImageUri = it
                imgPreview.setImageURI(it)
                imagePreviewContainer.visibility = View.VISIBLE
                btnSend.isEnabled = true
                hasUnsavedChanges = true
            }

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)

        chatId = intent.getStringExtra(EXTRA_CHAT_ID)
        userId = intent.getStringExtra(EXTRA_USER_ID)
        val chatTitle = intent.getStringExtra(EXTRA_CHAT_TITLE) ?: "Chat"

        toolbar = findViewById(R.id.toolbar)
        recyclerViewMessages = findViewById(R.id.recyclerViewMessages)
        btnAttach = findViewById(R.id.btnAttach)
        btnCamera = findViewById(R.id.btnCamera)
        btnSend = findViewById(R.id.btnSend)
        btnClosePreview = findViewById(R.id.btnClosePreview)
        editTextMessage = findViewById(R.id.editTextMessage)
        imgPreview = findViewById(R.id.imgPreview)
        imagePreviewContainer = findViewById(R.id.imagePreviewContainer)
        progressBar = findViewById(R.id.progressBar)
        allroot = findViewById(R.id.all_root)
        setSupportActionBar(toolbar)
        supportActionBar?.title = chatTitle
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            saveChat()
            finish()
        }

        setupKeyboardVisibilityListener()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())

            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                if (imeInsets.bottom > 0) 0 else systemBars.bottom)
            val windowMetrics = windowManager.currentWindowMetrics
            val screenHeight = windowMetrics.bounds.height()
            if (imeInsets.bottom > 0) {
                allroot.maxHeight = (screenHeight * 0.55).toInt()
            }else{
                allroot.maxHeight = screenHeight
            }

            insets
        }

        chatAdapter = ChatAdapter(messageList)
        recyclerViewMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
        }

        imagePreviewContainer.visibility = View.GONE

        checkPermissions()

        btnAttach.setOnClickListener {
            openGallery()
        }

        btnCamera.setOnClickListener {
            openCamera()
        }

        btnSend.setOnClickListener {
            if (selectedImageUri != null) {
                uploadFile()
            } else if (editTextMessage.text.isNotEmpty()) {
                sendTextMessage()
            }
        }

        btnClosePreview.setOnClickListener {
            clearImagePreview()
        }

        editTextMessage.addTextChangedListener {
            hasUnsavedChanges = true
        }

        loadChatMessages()
    }

    override fun onPause() {
        super.onPause()
        saveChat()
    }

    private fun loadChatMessages() {
        val chatId = this.chatId ?: return

        isLoadingChat = true
        progressBar.visibility = View.VISIBLE

        chatApiService.getChats(userId!!).enqueue(object : Callback<List<ChatResponse>> {
            override fun onResponse(call: Call<List<ChatResponse>>, response: Response<List<ChatResponse>>) {
                progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val chats = response.body() ?: emptyList()
                    val chat = chats.find { it.chat_id == chatId }

                    if (chat != null) {
                        // Deserialize messages and update the UI
                        val deserializedMessages = chat.content
                        messageList.clear()
                        val messages: List<ChatMessage> = deserializedMessages.map {
                            val uri = if (it.imageUri.isNotBlank()) {
                                Url.base64ToTempFileUri(this@ChatActivity, it.imageUri)
                            } else {
                                null
                            }

                            ChatMessage(
                                text = it.text,
                                imageUri = uri,
                                isSent = it.isSent,
                                timestamp = it.timestamp
                            )
                        }

                        messageList.addAll(messages)

                        chatAdapter.notifyDataSetChanged()
                        scrollToBottom()
                    }
                } else {
                    Log.e(TAG, "Error loading chat: ${response.code()}")
                    Toast.makeText(this@ChatActivity, "Error loading chat", Toast.LENGTH_SHORT).show()
                }

                isLoadingChat = false
            }

            override fun onFailure(call: Call<List<ChatResponse>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Log.e(TAG, "Failed to load chat", t)
                Toast.makeText(this@ChatActivity, "Failed to load chat", Toast.LENGTH_SHORT).show()
                isLoadingChat = false
            }
        })
    }

    private fun saveChat() {
        if (!hasUnsavedChanges || isLoadingChat) return

        val chatId = this.chatId ?: return
        val userId = this.userId ?: return

        progressBar.visibility = View.VISIBLE
        Log.d(TAG, "saveChat: $messageList")
        val chatRequest = ChatRequest(userId, messageList)
        val requestMap = chatRequest.toJson(this)

        chatApiService.updateChat(chatId, ChatRequest(userId, messageList).toJson(this)).enqueue(object : Callback<ChatUpdateResponse> {
            override fun onResponse(call: Call<ChatUpdateResponse>, response: Response<ChatUpdateResponse>) {
                progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    Log.d(TAG, "Chat saved successfully")
                    hasUnsavedChanges = false
                } else {
                    Log.e(TAG, "Error saving chat: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ChatUpdateResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                Log.e(TAG, "Failed to save chat", t)
            }
        })
    }

    private fun setupKeyboardVisibilityListener() {
        val decorView = window.decorView

        decorView.viewTreeObserver.addOnGlobalLayoutListener {
            val heightDiff = decorView.height - decorView.rootView.height
            if (heightDiff > 200) {
                scrollToBottom()
            }
        }
    }

    private fun openGallery() {
        if (checkStoragePermission()) {
            getContent.launch("image/*")
        } else {
            requestStoragePermission()
        }
    }

    private fun openCamera() {
        if (checkCameraPermission()) {
            cameraImageUri = createImageUri()
            cameraImageUri?.let {
                takePicture.launch(it)
            }
        } else {
            requestCameraPermission()
        }
    }

    private fun createImageUri(): Uri? {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageName = "IMG_$timestamp.jpg"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, imageName)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/EyePlant")
            }
            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        } else {
            val imagesDir = File(cacheDir, "camera_photos")
            if (!imagesDir.exists()) imagesDir.mkdirs()
            val imageFile = File(imagesDir, imageName)
            FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                imageFile
            )
        }
    }

    private fun uploadFile() {
        val uri = selectedImageUri ?: return

        // Show progress
        progressBar.visibility = View.VISIBLE
        btnSend.isEnabled = false
        Log.d(TAG, "uploadFile: $uri")

        // Add message with the image
        val message = ChatMessage(
            text = editTextMessage.text.toString().trim(),
            imageUri = uri,
            isSent = true,
            timestamp = getCurrentTime()
        )
        addMessage(message)
        editTextMessage.text.clear()

        try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(cacheDir, "image.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)


            apiService.uploadImage(filePart).enqueue(object : Callback<PredictionResponse> {
                override fun onResponse(
                    call: Call<PredictionResponse>,
                    response: Response<PredictionResponse>
                ) {
                    progressBar.visibility = View.GONE
                    btnSend.isEnabled = true

                    if (response.isSuccessful) {

                        val result = response.body()

                        val predicted = result?.prediction
                        if(predicted !=null){
                            addSystemMessage(predicted)

                        }
                    } else {
                        val errorMsg = "Error: ${response.code()} - ${response.message()}"
                        addSystemMessage(errorMsg)
                        Log.e(TAG, errorMsg)
                    }

                    clearImagePreview()
                    hasUnsavedChanges = true
                }

                override fun onFailure(call: Call<PredictionResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    btnSend.isEnabled = true

                    val errorMsg = "Error: ${t.message}"
                    addSystemMessage(errorMsg)
                    Log.e(TAG, "Failure: ${t.message}", t)

                    clearImagePreview()
                    hasUnsavedChanges = true
                }
            })
        } catch (e: Exception) {
            progressBar.visibility = View.GONE
            btnSend.isEnabled = true

            val errorMsg = "Error: ${e.message}"
            addSystemMessage(errorMsg)
            Log.e(TAG, "Exception: ${e.message}", e)

            clearImagePreview()
            hasUnsavedChanges = true
        }
    }
    suspend fun generateAiResponse(prompt: String): String {
        return try {
            val generativeModel = GenerativeModel(
                modelName = "gemini-2.0-flash",
                apiKey = BuildConfig.GEMINI_API_KEY // supplied via local.properties (gitignored) — never hardcode
            )

            val response = generativeModel.generateContent("Imagine you are an AI that experts in plants, your name is PlantyAI here is your prompt : "+prompt)
            response.text ?: "No response from AI."
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "generateAiResponse: $e", )
            "Failed to get AI response."
        }
    }
    private fun sendTextMessage() {
        val messageText = editTextMessage.text.toString().trim()
        if (messageText.isNotEmpty()) {
            val message = ChatMessage(
                text = messageText,
                imageUri = null,
                isSent = true,
                timestamp = getCurrentTime()
            )
            addMessage(message)
            editTextMessage.text.clear()

            hasUnsavedChanges = true

            lifecycleScope.launch {
                val aiResponse = generateAiResponse(messageText)
                addSystemMessage(aiResponse)
            }

        }
    }

    private fun addMessage(message: ChatMessage) {
        messageList.add(message)
        chatAdapter.notifyItemInserted(messageList.size - 1)
        scrollToBottom()
    }

    private fun addSystemMessage(text: String) {
        val message = ChatMessage(
            text = text,
            imageUri = null,
            isSent = false,
            timestamp = getCurrentTime()
        )
        addMessage(message)
    }

    private fun scrollToBottom() {
        recyclerViewMessages.post {
            if (messageList.isNotEmpty()) {
                recyclerViewMessages.smoothScrollToPosition(messageList.size - 1)
            }
        }
    }

    private fun clearImagePreview() {
        selectedImageUri = null
        cameraImageUri = null
        imagePreviewContainer.visibility = View.GONE
    }


    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun checkPermissions() {
        if(!checkStoragePermission()) requestStoragePermission()
        if(!checkCameraPermission()) requestCameraPermission()
    }

    private fun checkStoragePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestStoragePermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
            STORAGE_PERMISSION_CODE
        )
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            CAMERA_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera()
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
                }
            }
            STORAGE_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openGallery()
                } else {
                    Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
