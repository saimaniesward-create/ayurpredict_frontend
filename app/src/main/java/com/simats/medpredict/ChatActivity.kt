package com.simats.medpredict

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var adapter: ChatAdapter
    private val messageList = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        recyclerView = findViewById(R.id.recyclerView)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        adapter = ChatAdapter(messageList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnBack.setOnClickListener { finish() }

        // Initial Greeting
        addMessage(ChatMessage("Namaste! I am Dr. Ayur. I am connected online.", false))

        btnSend.setOnClickListener {
            val msg = etMessage.text.toString().trim()
            if (msg.isNotEmpty()) {
                sendMessage(msg)
            }
        }
    }

    private fun sendMessage(msg: String) {
        // 1. Add User Message
        addMessage(ChatMessage(msg, true))
        etMessage.setText("")

        // 2. Call API
        RetrofitClient.instance.chatBot(msg).enqueue(object : Callback<ChatResponse> {
            override fun onResponse(call: Call<ChatResponse>, response: Response<ChatResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val reply = response.body()!!.reply
                    addMessage(ChatMessage(reply, false))
                } else {
                    addMessage(ChatMessage("I'm having trouble reaching the server. (Code: ${response.code()})", false))
                }
            }

            override fun onFailure(call: Call<ChatResponse>, t: Throwable) {
                addMessage(ChatMessage("Network Error: ${t.message}", false))
            }
        })
    }

    private fun addMessage(message: ChatMessage) {
        messageList.add(message)
        adapter.notifyItemInserted(messageList.size - 1)
        recyclerView.scrollToPosition(messageList.size - 1)
    }
}
