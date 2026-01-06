package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class BowelMovementActivity : AppCompatActivity() {

    private var selectedMovement: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bowel_movement)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rgBowelMovement = findViewById<RadioGroup>(R.id.rgBowelMovement)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Back
        btnBack.setOnClickListener { finish() }

        // Selection handler
        rgBowelMovement.setOnCheckedChangeListener { _, checkedId ->
            val radioButton = findViewById<RadioButton>(checkedId)
            selectedMovement = radioButton.text.toString()
        }

        // Next
        btnNext.setOnClickListener {
            if (selectedMovement == null) {
                return@setOnClickListener
            }

            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putString("bowel_movement", selectedMovement)
                .apply()

            // Go to next step
            startActivity(Intent(this, HydrationActivity::class.java))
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
