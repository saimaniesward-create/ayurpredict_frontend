package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class PhysicalActivity : AppCompatActivity() {

    private var selectedActivity: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_physical_activity)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        // Initialize RadioButtons manually since we removed RadioGroup to support custom layout
        val btnNext = findViewById<Button>(R.id.btnNext)
        val rbNone = findViewById<RadioButton>(R.id.rbNone)
        val rbLight = findViewById<RadioButton>(R.id.rbLight)
        val rbModerate = findViewById<RadioButton>(R.id.rbModerate)
        val rbIntense = findViewById<RadioButton>(R.id.rbIntense)
        
        val radioButtons = listOf(rbNone, rbLight, rbModerate, rbIntense)

        // Helper to handle selection
        fun selectActivity(selectedRb: RadioButton) {
            // Uncheck all
            radioButtons.forEach { it.isChecked = false }
            // Check selected
            selectedRb.isChecked = true
            // Save value
            selectedActivity = selectedRb.text.toString().split("\n")[0]
        }

        // Set Listeners
        radioButtons.forEach { rb ->
            rb.setOnClickListener {
                selectActivity(rb)
            }
        }

        // Next
        btnNext.setOnClickListener {
            if (selectedActivity == null) {
                // Optional: Show toast "Please select an activity"
                return@setOnClickListener
            }

            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putString("physical_activity", selectedActivity)
                .apply()

            // Go to next step
            startActivity(Intent(this, DigestionActivity::class.java))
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
