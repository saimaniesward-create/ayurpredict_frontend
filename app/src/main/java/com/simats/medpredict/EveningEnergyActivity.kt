package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class EveningEnergyActivity : AppCompatActivity() {

    private var selectedEnergy: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_evening_energy)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLow = findViewById<Button>(R.id.btnLow)
        val btnNormal = findViewById<Button>(R.id.btnNormal)
        val btnHigh = findViewById<Button>(R.id.btnHigh)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Back
        btnBack.setOnClickListener { finish() }

        // Selection handlers
        fun select(button: Button, value: String) {
            listOf(btnLow, btnNormal, btnHigh).forEach {
                it.setBackgroundTintList(getColorStateList(R.color.light_green_bg))
            }
            button.setBackgroundTintList(getColorStateList(R.color.selected_green))
            selectedEnergy = value
        }

        btnLow.setOnClickListener { select(btnLow, "Low") }
        btnNormal.setOnClickListener { select(btnNormal, "Normal") }
        btnHigh.setOnClickListener { select(btnHigh, "High") }

        // Next
        btnNext.setOnClickListener {
            if (selectedEnergy == null) {
                return@setOnClickListener
            }

            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putString("evening_energy", selectedEnergy)
                .apply()

            // Go to next step
            startActivity(Intent(this, BodySensationsActivity::class.java))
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
