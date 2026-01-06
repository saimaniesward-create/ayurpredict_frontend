package com.simats.medpredict

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatActivity : AppCompatActivity() {

    private lateinit var rvChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageView
    private lateinit var btnBack: ImageView
    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<Pair<String, Int>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        rvChat = findViewById(R.id.rvChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        btnBack = findViewById(R.id.btnBack)

        // Initialize Adapter
        chatAdapter = ChatAdapter(messageList)
        rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true // Start from bottom
        }
        rvChat.adapter = chatAdapter

        // Initial Greeting
        chatAdapter.addMessage("Namaste! I am Dr. Ayur. How can I help you today?", ChatAdapter.VIEW_TYPE_RECEIVED)

        btnSend.setOnClickListener {
            val message = etMessage.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessage(message)
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun sendMessage(message: String) {
        // 1. Add User Message to UI
        chatAdapter.addMessage(message, ChatAdapter.VIEW_TYPE_SENT)
        etMessage.text.clear()
        rvChat.smoothScrollToPosition(messageList.size - 1)

        // 2. Call API
        RetrofitClient.instance.getChatReply(message)
            .enqueue(object : Callback<ChatResponse> {
                override fun onResponse(call: Call<ChatResponse>, response: Response<ChatResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val reply = response.body()?.reply ?: "I didn't quite catch that."
                        receiveMessage(reply)
                    } else {
                        receiveMessage("Error: Could not connect to Dr. Ayur.")
                    }
                }

                override fun onFailure(call: Call<ChatResponse>, t: Throwable) {
                    receiveMessage("Connection failed: ${t.message}")
                }
            })
    }

    private fun receiveMessage(message: String) {
        chatAdapter.addMessage(message, ChatAdapter.VIEW_TYPE_RECEIVED)
        rvChat.smoothScrollToPosition(messageList.size - 1)
    }
}
