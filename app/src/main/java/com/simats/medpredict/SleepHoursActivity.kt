package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class SleepHoursActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sleep_hours)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvHours = findViewById<TextView>(R.id.tvHours)
        val seekBar = findViewById<SeekBar>(R.id.sleepSeekBar)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Default value
        tvHours.text = seekBar.progress.toString()

        // SeekBar listener
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvHours.text = progress.toString()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Back button
        btnBack.setOnClickListener { finish() }

        // Next button
        btnNext.setOnClickListener {
            val sleepHours = seekBar.progress

            // Save temporarily
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putInt("sleep_hours", sleepHours)
                .apply()

            // Move to next step
            startActivity(Intent(this, SleepQualityActivity::class.java))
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

    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (bottomNav.selectedItemId != R.id.nav_checkin) {
            bottomNav.selectedItemId = R.id.nav_checkin
        }
    }
}
