package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class StressLevelActivity : AppCompatActivity() {

    private var selectedLevel: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stress_level)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLow = findViewById<Button>(R.id.btnLow)
        val btnMedium = findViewById<Button>(R.id.btnMedium)
        val btnHigh = findViewById<Button>(R.id.btnHigh)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Back
        btnBack.setOnClickListener { finish() }

        // Selection handlers
        fun select(button: Button, value: String) {
            listOf(btnLow, btnMedium, btnHigh).forEach {
                it.setBackgroundTintList(getColorStateList(R.color.light_green_bg))
            }
            button.setBackgroundTintList(getColorStateList(R.color.selected_green))
            selectedLevel = value
        }

        btnLow.setOnClickListener { select(btnLow, "Low") }
        btnMedium.setOnClickListener { select(btnMedium, "Medium") }
        btnHigh.setOnClickListener { select(btnHigh, "High") }

        // Next
        btnNext.setOnClickListener {
            if (selectedLevel == null) {
                return@setOnClickListener
            }

            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putString("stress_level", selectedLevel)
                .apply()

            // Go to next step
            startActivity(Intent(this, MorningEnergyActivity::class.java))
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
