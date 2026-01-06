package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class EducationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_education)

        // Setup Back Button
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        // Setup Dosha Clicks
        findViewById<android.view.View>(R.id.layoutVata).setOnClickListener {
            startActivity(Intent(this, DoshaDetailActivity::class.java).apply {
                putExtra("DOSHA_NAME", "Vata")
            })
        }
        findViewById<android.view.View>(R.id.layoutPitta).setOnClickListener {
            startActivity(Intent(this, DoshaDetailActivity::class.java).apply {
                putExtra("DOSHA_NAME", "Pitta")
            })
        }
        findViewById<android.view.View>(R.id.layoutKapha).setOnClickListener {
            startActivity(Intent(this, DoshaDetailActivity::class.java).apply {
                putExtra("DOSHA_NAME", "Kapha")
            })
        }

        // Setup Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_profile // Keep Profile highlighted or set to 0 to unselect

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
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
                    // Navigate back to profile specifically if needed, or just finish to go back
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
}
