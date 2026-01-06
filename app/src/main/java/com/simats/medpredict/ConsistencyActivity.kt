package com.simats.medpredict

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ConsistencyActivity : AppCompatActivity() {

    private lateinit var tvStreakTitle: TextView
    private lateinit var tvStreakProgress: TextView
    private lateinit var pbStreak: ProgressBar
    private lateinit var cardBadge3: CardView
    private lateinit var cardBadge7: CardView
    private lateinit var cardBadge14: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_consistency)

        // Initialize Views
        tvStreakTitle = findViewById(R.id.tvStreakTitle)
        tvStreakProgress = findViewById(R.id.tvStreakProgress)
        pbStreak = findViewById(R.id.pbStreak)
        cardBadge3 = findViewById(R.id.cardBadge3)
        cardBadge7 = findViewById(R.id.cardBadge7)
        cardBadge14 = findViewById(R.id.cardBadge14)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_profile
        
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> { 
                    startActivity(Intent(this, DashboardActivity::class.java))
                    true 
                }
                R.id.nav_checkin -> { 
                    startActivity(Intent(this, SleepHoursActivity::class.java))
                    true
                }
                R.id.nav_guidance -> { 
                    startActivity(Intent(this, GuidanceActivity::class.java))
                    true
                }
                R.id.nav_insights -> { 
                    startActivity(Intent(this, InsightsActivity::class.java))
                    true 
                }
                R.id.nav_profile -> { 
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true 
                }
                else -> false
            }
        }

        fetchConsistencyData()
    }

    private fun fetchConsistencyData() {
        val sharedPref = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.instance.getConsistency(userId).enqueue(object : Callback<ConsistencyResponse> {
            override fun onResponse(call: Call<ConsistencyResponse>, response: Response<ConsistencyResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    updateUI(data)
                } else {
                    Toast.makeText(this@ConsistencyActivity, "Failed to load consistency data", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ConsistencyResponse>, t: Throwable) {
                Toast.makeText(this@ConsistencyActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(data: ConsistencyResponse) {
        val streak = data.current_streak
        val goal = data.next_goal

        // Update Text
        tvStreakTitle.text = "You're on a $streak-day streak!"
        tvStreakProgress.text = "$streak/$goal"

        // Update Progress Bar
        val progressPercent = (streak.toFloat() / goal.toFloat() * 100).toInt()
        pbStreak.progress = progressPercent

        // Update Badges
        data.badges.forEach { badge ->
            when (badge.milestone) {
                3 -> cardBadge3.alpha = if (badge.unlocked) 1.0f else 0.3f
                7 -> cardBadge7.alpha = if (badge.unlocked) 1.0f else 0.3f
                14 -> cardBadge14.alpha = if (badge.unlocked) 1.0f else 0.3f
            }
        }
    }
}
