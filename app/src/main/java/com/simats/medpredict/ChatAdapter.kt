package com.simats.medpredict

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class ChatMessage(val text: String, val isUser: Boolean)

class ChatAdapter(private val messages: MutableList<ChatMessage>) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val layoutBot: LinearLayout = itemView.findViewById(R.id.layoutBot)
        val tvBotMessage: TextView = itemView.findViewById(R.id.tvBotMessage)
        val layoutUser: LinearLayout = itemView.findViewById(R.id.layoutUser)
        val tvUserMessage: TextView = itemView.findViewById(R.id.tvUserMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]
        
        if (message.isUser) {
            holder.layoutBot.visibility = View.GONE
            holder.layoutUser.visibility = View.VISIBLE
            holder.tvUserMessage.text = message.text
        } else {
            holder.layoutUser.visibility = View.GONE
            holder.layoutBot.visibility = View.VISIBLE
            holder.tvBotMessage.text = message.text
        }
    }

    override fun getItemCount(): Int = messages.size
}
