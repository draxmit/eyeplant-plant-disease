package com.example.eyeplant.utils

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.eyeplant.utils.ChatMessage

class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layoutRes = if (viewType == VIEW_TYPE_SENT) {
            com.example.eyeplant.R.layout.item_message_sent
        } else {
            com.example.eyeplant.R.layout.item_message_received
        }

        val view = LayoutInflater.from(parent.context)
            .inflate(layoutRes, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        holder.bind(message)
    }

    override fun getItemCount(): Int = messages.size

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isSent) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewMessage: TextView = itemView.findViewById(com.example.eyeplant.R.id.textViewMessage)
        private val textViewTime: TextView = itemView.findViewById(com.example.eyeplant.R.id.textViewTime)
        private val imageViewAttachment: ImageView = itemView.findViewById(com.example.eyeplant.R.id.imageViewAttachment)

        fun bind(message: ChatMessage) {
            textViewMessage.text = message.text
            textViewTime.text = message.timestamp

            if (message.imageUri != null) {
                imageViewAttachment.visibility = View.VISIBLE

                imageViewAttachment.setImageURI(message.imageUri)
            } else {
                imageViewAttachment.visibility = View.GONE
            }
        }
    }
}
