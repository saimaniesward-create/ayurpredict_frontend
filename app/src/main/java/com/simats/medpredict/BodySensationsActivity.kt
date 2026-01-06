package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class BodySensationsActivity : AppCompatActivity() {

    private val selectedSensations = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_body_sensations)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnDryness = findViewById<Button>(R.id.btnDryness)
        val btnHeat = findViewById<Button>(R.id.btnHeat)
        val btnHeaviness = findViewById<Button>(R.id.btnHeaviness)
        val btnColdBody = findViewById<Button>(R.id.btnColdBody)
        val btnSweetCraving = findViewById<Button>(R.id.btnSweetCraving)
        val btnSpicyCraving = findViewById<Button>(R.id.btnSpicyCraving)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Back
        btnBack.setOnClickListener { finish() }

        // Selection handlers
        fun toggle(button: Button, value: String) {
            if (selectedSensations.contains(value)) {
                selectedSensations.remove(value)
                button.setBackgroundTintList(getColorStateList(R.color.light_green_bg))
            } else {
                selectedSensations.add(value)
                button.setBackgroundTintList(getColorStateList(R.color.selected_green))
            }
        }

        btnDryness.setOnClickListener { toggle(btnDryness, "Dryness") }
        btnHeat.setOnClickListener { toggle(btnHeat, "Heat") }
        btnHeaviness.setOnClickListener { toggle(btnHeaviness, "Heaviness") }
        btnColdBody.setOnClickListener { toggle(btnColdBody, "Cold Body") }
        btnSweetCraving.setOnClickListener { toggle(btnSweetCraving, "Sweet Craving") }
        btnSpicyCraving.setOnClickListener { toggle(btnSpicyCraving, "Spicy Craving") }

        // Next
        btnNext.setOnClickListener {
            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putStringSet("body_sensations", selectedSensations)
                .apply()

            // Go to next step
            startActivity(Intent(this, BowelMovementActivity::class.java))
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
