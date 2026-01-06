package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

import android.content.Context
import android.widget.TextView
import android.widget.Toast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class DailyCheckinSummaryActivity : AppCompatActivity() {

    private lateinit var tvSleepDuration: TextView
    private lateinit var tvSleepQuality: TextView
    private lateinit var tvStressLevel: TextView
    private lateinit var tvMorningEnergy: TextView
    private lateinit var tvEveningEnergy: TextView
    private lateinit var tvBodySensation: TextView
    private lateinit var tvBowelMovement: TextView
    private lateinit var tvHydration: TextView
    private lateinit var tvMood: TextView
    private lateinit var tvPhysicalActivity: TextView
    private lateinit var tvDigestion: TextView
    private lateinit var tvAppetite: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daily_checkin_summary)

        // Initialize Views
        tvSleepDuration = findViewById(R.id.tvSleepDuration)
        tvSleepQuality = findViewById(R.id.tvSleepQuality)
        tvStressLevel = findViewById(R.id.tvStressLevel)
        tvMorningEnergy = findViewById(R.id.tvMorningEnergy)
        tvEveningEnergy = findViewById(R.id.tvEveningEnergy)
        tvBodySensation = findViewById(R.id.tvBodySensation)
        tvBowelMovement = findViewById(R.id.tvBowelMovement)
        tvHydration = findViewById(R.id.tvHydration)
        tvMood = findViewById(R.id.tvMood)
        tvPhysicalActivity = findViewById(R.id.tvPhysicalActivity)
        tvDigestion = findViewById(R.id.tvDigestion)
        tvAppetite = findViewById(R.id.tvAppetite)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnViewForecast).setOnClickListener {
             startActivity(Intent(this, InsightsActivity::class.java))
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_checkin 

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, DashboardActivity::class.java))
                    true
                }
                R.id.nav_checkin -> true
                R.id.nav_guidance -> {
                    startActivity(Intent(this, GuidanceActivity::class.java))
                    true
                }
                R.id.nav_insights -> {
                    startActivity(Intent(this, InsightsActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }

        fetchDailySummary()
    }

    private fun fetchDailySummary() {
        val sharedPref = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        if (userId == -1) return

        RetrofitClient.instance.getDailySummary(userId, today).enqueue(object : Callback<DailySummaryResponse> {
            override fun onResponse(call: Call<DailySummaryResponse>, response: Response<DailySummaryResponse>) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    response.body()?.data?.let { updateUI(it) }
                } else {
                    Toast.makeText(this@DailyCheckinSummaryActivity, "No check-in record for today yet.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<DailySummaryResponse>, t: Throwable) {
                Toast.makeText(this@DailyCheckinSummaryActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(data: DailySummaryData) {
        tvSleepDuration.text = "${data.sleep_hours} hours"
        tvSleepQuality.text = data.sleep_quality
        tvStressLevel.text = data.stress_level
        tvMorningEnergy.text = data.morning_energy
        tvEveningEnergy.text = data.evening_energy
        
        // Combine body sensations
        val sensations = mutableListOf<String>()
        if (data.body_dryness == "1") sensations.add("Dryness")
        if (data.body_heat == "1") sensations.add("Heat")
        if (data.body_heaviness == "1") sensations.add("Heaviness")
        if (data.cold_body == "1") sensations.add("Cold")
        tvBodySensation.text = if (sensations.isEmpty()) "None" else sensations.joinToString(", ")

        tvBowelMovement.text = data.elimination
        tvHydration.text = "${data.hydration_level} liters"
        tvMood.text = data.mood
        tvPhysicalActivity.text = data.physical_activity
        tvDigestion.text = data.digestion
        tvAppetite.text = data.appetite
    }
}
