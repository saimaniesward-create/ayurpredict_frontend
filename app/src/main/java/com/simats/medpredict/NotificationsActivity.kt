package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

import android.view.View
import android.widget.Toast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificationsActivity : AppCompatActivity() {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var adapter: NotificationsAdapter
    private val notificationsList = mutableListOf<NotificationItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        rvNotifications = findViewById(R.id.rvNotifications)

        // Back
        btnBack.setOnClickListener { finish() }

        // Setup RecyclerView
        rvNotifications.layoutManager = LinearLayoutManager(this)
        adapter = NotificationsAdapter(notificationsList)
        rvNotifications.adapter = adapter

        // Bottom nav
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_home 
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, DashboardActivity::class.java)); true }
                R.id.nav_checkin -> { startActivity(Intent(this, SleepHoursActivity::class.java)); true }
                R.id.nav_guidance -> { startActivity(Intent(this, GuidanceActivity::class.java)); true }
                R.id.nav_insights -> { startActivity(Intent(this, InsightsActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }

        fetchNotifications()
    }

    private fun fetchNotifications() {
        val sharedPref = getSharedPreferences("medpredict_prefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) return

        RetrofitClient.instance.getNotifications(userId).enqueue(object : Callback<NotificationResponse> {
            override fun onResponse(call: Call<NotificationResponse>, response: Response<NotificationResponse>) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    val data = response.body()?.data
                    if (data != null) {
                        notificationsList.clear()
                        notificationsList.addAll(data)
                        adapter.notifyDataSetChanged()
                    }
                } else {
                    Toast.makeText(this@NotificationsActivity, "No notifications found.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<NotificationResponse>, t: Throwable) {
                Toast.makeText(this@NotificationsActivity, "Failed to load notifications: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
