package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class SleepQualityActivity : AppCompatActivity() {

    private var selectedQuality: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sleep_quality)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnGood = findViewById<Button>(R.id.btnGood)
        val btnModerate = findViewById<Button>(R.id.btnModerate)
        val btnPoor = findViewById<Button>(R.id.btnPoor)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Back
        btnBack.setOnClickListener { finish() }

        // Selection handlers
        fun select(button: Button, value: String) {
            listOf(btnGood, btnModerate, btnPoor).forEach {
                it.setBackgroundTintList(getColorStateList(R.color.light_green_bg))
            }
            button.setBackgroundTintList(getColorStateList(R.color.selected_green))
            selectedQuality = value
        }

        btnGood.setOnClickListener { select(btnGood, "Good") }
        btnModerate.setOnClickListener { select(btnModerate, "Moderate") }
        btnPoor.setOnClickListener { select(btnPoor, "Poor") }

        // Next
        btnNext.setOnClickListener {
            if (selectedQuality == null) {
                return@setOnClickListener
            }

            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putString("sleep_quality", selectedQuality)
                .apply()

            // Go to next step
            startActivity(Intent(this, StressLevelActivity::class.java))
        }

        // Bottom nav
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_checkin
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, DashboardActivity::class.java)); true }
                R.id.nav_checkin -> true
                R.id.nav_guidance -> { startActivity(Intent(this, GuidanceActivity::class.java)); true }
                R.id.nav_insights -> { startActivity(Intent(this, InsightsActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }
}
