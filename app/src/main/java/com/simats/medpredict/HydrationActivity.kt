package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class HydrationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hydration)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvHydrationLevel = findViewById<TextView>(R.id.tvHydrationLevel)
        val seekBar = findViewById<SeekBar>(R.id.hydrationSeekBar)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // Back
        btnBack.setOnClickListener { finish() }

        // SeekBar listener
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvHydrationLevel.text = progress.toString()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Next
        btnNext.setOnClickListener {
            val hydrationLevel = seekBar.progress

            // Save locally
            getSharedPreferences("DailyCheckin", MODE_PRIVATE)
                .edit()
                .putInt("hydration_level", hydrationLevel)
                .apply()

            // Go to next step
            startActivity(Intent(this, MoodActivity::class.java))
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
