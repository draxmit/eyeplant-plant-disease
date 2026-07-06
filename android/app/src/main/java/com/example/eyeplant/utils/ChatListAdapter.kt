package com.example.eyeplant.utils

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.eyeplant.ChatActivity
import com.example.eyeplant.R
import retrofit2.Call
import retrofit2.Response
import javax.security.auth.callback.Callback

class ChatListAdapter(
    private val listener: OnChatClickListener
) : RecyclerView.Adapter<ChatListAdapter.ChatViewHolder>() {

    private val chats = mutableListOf<ChatResponse>()

    interface OnChatClickListener {
        fun onChatClick(chat: ChatResponse)
    }

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHidden : TextView = itemView.findViewById(R.id.hidden)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvChatTitle)
        private val tvPreview: TextView = itemView.findViewById(R.id.tvChatPreview)
        private val button : Button = itemView.findViewById((R.id.btnDelete))
        init {
            button.setOnClickListener{
                RetrofitClient.chatApiService.deleteChat(tvHidden.text.toString()).enqueue(object :
                    retrofit2.Callback<ChatDeleteResponse> {

                    override fun onResponse(
                        call: Call<ChatDeleteResponse>,
                        response: Response<ChatDeleteResponse>
                    ) {
                        Log.d("Response Deleter", "onResponse: ")
                        removeItemById(tvHidden.text.toString())
                    }

                    override fun onFailure(call: Call<ChatDeleteResponse>, t: Throwable) {
                        TODO("Not yet implemented")
                    }
                })
            }
                Log.d("CHAT VIEW HOLDER", tvHidden.text.toString())

            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    listener.onChatClick(chats[position])
                }
            }
        }


        fun bind(chat: ChatResponse) {
            val title = "Chat ${adapterPosition + 1}"
            tvTitle.text = title

            val deserializedMessages = chat.content
            val preview = if (deserializedMessages.isNotEmpty()) {
                val lastMessage = deserializedMessages.last()
                if (lastMessage.text.isNotEmpty()) {
                    lastMessage.text
                } else if (lastMessage.imageUri != null) {
                    "[Image]"
                } else {
                    "Empty message"
                }
            } else {
                "No messages"
            }

            tvPreview.text = preview
            tvHidden.text = chat.chat_id
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chats[position])
    }

    override fun getItemCount(): Int = chats.size

    fun setChats(newChats: List<ChatResponse>) {
        chats.clear()
        chats.addAll(newChats)
        notifyDataSetChanged()
    }
    fun removeItemById(chatId: String) {
        val position = chats.indexOfFirst { it.chat_id == chatId }
        if (position != -1) {
            chats.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, itemCount)
        }
    }
}
