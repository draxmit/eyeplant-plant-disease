package com.example.eyeplant

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.eyeplant.utils.ChatInsertResponse
import com.example.eyeplant.utils.ChatListAdapter
import com.example.eyeplant.utils.ChatRequest
import com.example.eyeplant.utils.ChatResponse
import com.example.eyeplant.utils.RetrofitClient
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeActivity : AppCompatActivity(), ChatListAdapter.OnChatClickListener {
    private lateinit var recyclerViewChats: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var fabNewChat: FloatingActionButton
    private lateinit var imageIcon : ImageView
    private val chatListAdapter by lazy { ChatListAdapter(this) }
    private val userId = "0f759212-ec97-49c1-9eaf-895acc02dd16" // Replace with actual user ID from your authentication system

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Initialize views
        recyclerViewChats = findViewById(R.id.recyclerViewChats)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)
        fabNewChat = findViewById(R.id.fabNewChat)
        imageIcon = findViewById(R.id.toolbarIcon)

        imageIcon.setOnClickListener{
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
        // Set up RecyclerView
        recyclerViewChats.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = chatListAdapter
        }



        // Set up floating action button
        fabNewChat.setOnClickListener {
            startNewChat()
        }

        // Load chat list
        loadChats()
    }

    override fun onResume() {
        super.onResume()
        // Refresh chat list when returning to this activity
        loadChats()
    }

    private fun loadChats() {
        progressBar.visibility = View.VISIBLE

        RetrofitClient.chatApiService.getChats(userId).enqueue(object : Callback<List<ChatResponse>> {
            override fun onResponse(call: Call<List<ChatResponse>>, response: Response<List<ChatResponse>>) {
                progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val chats = response.body() ?: emptyList()
                    chatListAdapter.setChats(chats)

                    // Show empty view if no chats
                    if (chats.isEmpty()) {
                        tvEmpty.visibility = View.VISIBLE
                    } else {
                        tvEmpty.visibility = View.GONE
                    }
                } else {
                    Log.e("HomeActivity", "Error loading chats: ${response.code()}")
                    tvEmpty.text = "Error loading chats. Try again."
                    tvEmpty.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<List<ChatResponse>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Log.e("HomeActivity", "Failed to load chats", t)
                tvEmpty.text = "Error loading chats. Try again."
                tvEmpty.visibility = View.VISIBLE
            }
        })
    }

    private fun startNewChat() {
        // Create a new chat in the database
        val newChat = ChatRequest(userId, emptyList())

        RetrofitClient.chatApiService.insertChat(newChat).enqueue(object : Callback<ChatInsertResponse> {
            override fun onResponse(call: Call<ChatInsertResponse>, response: Response<ChatInsertResponse>) {
                if (response.isSuccessful) {
                    val chatId = response.body()?.chat_id
                    if (chatId != null) {
                        openChatActivity(chatId, "New Chat")


                    }
                } else {
                    Log.e("HomeActivity", "Error creating new chat: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ChatInsertResponse>, t: Throwable) {
                Log.e("HomeActivity", "Failed to create new chat", t)
            }
        })
    }

    override fun onChatClick(chat: ChatResponse) {
        openChatActivity(chat.chat_id, "Chat")
    }

    private fun openChatActivity(chatId: String, title: String) {
        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra(ChatActivity.EXTRA_CHAT_ID, chatId)
            putExtra(ChatActivity.EXTRA_USER_ID, userId)
            putExtra(ChatActivity.EXTRA_CHAT_TITLE, title)
        }
        startActivity(intent)
    }
}
