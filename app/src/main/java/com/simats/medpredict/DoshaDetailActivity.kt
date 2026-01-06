package com.simats.medpredict

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class DoshaDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dosha_detail)

        val doshaName = intent.getStringExtra("DOSHA_NAME") ?: "Vata"

        val imgHero = findViewById<ImageView>(R.id.imgHero)
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvQualities = findViewById<TextView>(R.id.tvQualities)
        val tvTriggers = findViewById<TextView>(R.id.tvTriggers)
        val tvTips = findViewById<TextView>(R.id.tvTips)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        tvTitle.text = doshaName

        when (doshaName) {
            "Vata" -> {
                imgHero.setImageResource(R.drawable.education_vata)
                tvQualities.text = "Vata is characterized by qualities like dry, light, cold, rough, subtle, mobile, clear, and astringent. These qualities manifest in the body and mind, influencing physical and mental characteristics."
                tvTriggers.text = "Vata can be aggravated by factors such as irregular routines, excessive travel, cold weather, dry foods, and emotional stress. These triggers disrupt the balance of Vata in the body."
                tvTips.text = "To balance Vata, focus on establishing routines, staying warm, consuming nourishing foods, practicing grounding activities like yoga, and managing stress through mindfulness and relaxation techniques."
                
                // Color Styling (Default Dark mainly)
                tvQualities.setTextColor(getColor(R.color.text_primary))
                tvTriggers.setTextColor(getColor(R.color.text_primary))
                tvTips.setTextColor(getColor(R.color.text_primary))
            }
            "Pitta" -> {
                imgHero.setImageResource(R.drawable.education_pitta)
                tvQualities.text = "Pitta is characterized by qualities like hot, sharp, light, oily, liquid, spreading, and sour. These qualities manifest in the body and mind, influencing physical and mental characteristics."
                tvTriggers.text = "Pitta can be aggravated by factors such as spicy foods, excessive heat, overexertion, anger, and criticism. These triggers disrupt the balance of Pitta in the body."
                tvTips.text = "To balance Pitta, focus on cooling foods, avoiding excessive heat, practicing relaxation techniques, cultivating patience, and engaging in calming activities like swimming or nature walks."
                
                // Green Styling
                val greenColor = Color.parseColor("#4B8869")
                tvQualities.setTextColor(greenColor)
                tvTriggers.setTextColor(greenColor)
                tvTips.setTextColor(greenColor)
            }
            "Kapha" -> {
                imgHero.setImageResource(R.drawable.education_kapha)
                tvQualities.text = "Kapha is characterized by qualities like heavy, slow, cool, oily, smooth, dense, soft, stable, and sweet. These qualities manifest in the body and mind, influencing physical and mental characteristics."
                tvTriggers.text = "Kapha can be aggravated by factors such as overeating, sedentary lifestyle, cold and damp environments, excessive sleep, and emotional stagnation. These triggers disrupt the balance of Kapha in the body."
                tvTips.text = "To balance Kapha, focus on staying active, eating light and warm foods, seeking warmth, engaging in stimulating activities, and promoting emotional expression and movement."

                // Orange Styling
                val orangeColor = Color.parseColor("#E69138")
                tvQualities.setTextColor(orangeColor)
                tvTriggers.setTextColor(orangeColor)
                tvTips.setTextColor(orangeColor)
            }
        }

        // Bottom Nav
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_profile 
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, DashboardActivity::class.java)); true }
                R.id.nav_checkin -> { startActivity(Intent(this, SleepHoursActivity::class.java)); true }
                R.id.nav_guidance -> { startActivity(Intent(this, GuidanceActivity::class.java)); true }
                R.id.nav_insights -> { startActivity(Intent(this, InsightsActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }
}
