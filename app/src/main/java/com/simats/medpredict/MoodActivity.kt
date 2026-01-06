package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MoodActivity : AppCompatActivity() {

    private var selectedMood: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rgMood = findViewById<RadioGroup>(R.id.rgMood)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Back
        btnBack.setOnClickListener { finish() }

        // Selection handler
        rgMood.setOnCheckedChangeListener { _, checkedId ->
            val radioButton = findViewById<RadioButton>(checkedId)
            selectedMood = radioButton.text.toString().split("\n")[0] // Get only the main mood text
        }

        // Next
        btnNext.setOnClickListener {
            if (selectedMood == null) {
                return@setOnClickListener
            }

            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putString("mood", selectedMood)
                .apply()

            // Go to next step
            startActivity(Intent(this, PhysicalActivity::class.java))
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
