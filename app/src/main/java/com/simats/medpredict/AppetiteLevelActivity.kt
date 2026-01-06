package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class AppetiteLevelActivity : AppCompatActivity() {

    private var selectedAppetite: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_appetite_level)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rgAppetite = findViewById<RadioGroup>(R.id.rgAppetite)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        // Back
        btnBack.setOnClickListener { finish() }

        // Selection handler
        rgAppetite.setOnCheckedChangeListener { _, checkedId ->
            val radioButton = findViewById<RadioButton>(checkedId)
            selectedAppetite = radioButton.text.toString()
        }

        // Submit
        btnSubmit.setOnClickListener {
            if (selectedAppetite == null) {
                return@setOnClickListener
            }

            // Save locally
            val prefs = getSharedPreferences("DailyCheckin", MODE_PRIVATE)
            prefs.edit().putString("appetite_level", selectedAppetite).apply()

            // ---- SUBMIT TO BACKEND ----
            val userId = getSharedPreferences("medpredict_prefs", MODE_PRIVATE).getInt("user_id", -1)
            
            if (userId == -1) {
                // Handle not logged in (though unlikely if they got here)
                android.widget.Toast.makeText(this, "User ID not found. Please relogin.", android.widget.Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Gather all data
            val sleepHours = prefs.getInt("sleep_hours", 7)
            val sleepQuality = prefs.getString("sleep_quality", "Moderate") ?: "Moderate"
            val stressLevel = prefs.getString("stress_level", "Medium") ?: "Medium"
            val morningEnergy = prefs.getString("morning_energy", "Normal") ?: "Normal"
            val eveningEnergy = prefs.getString("evening_energy", "Normal") ?: "Normal"
            
            // Body Sensations: Set<String> -> Individual Ints
            val sensations = prefs.getStringSet("body_sensations", emptySet()) ?: emptySet()
            val bodyDryness = if (sensations.contains("Dryness")) 1 else 0
            val bodyHeat = if (sensations.contains("Heat")) 1 else 0
            val bodyHeaviness = if (sensations.contains("Heaviness")) 1 else 0
            val coldBody = if (sensations.contains("Cold Body")) 1 else 0
            val sweetCraving = if (sensations.contains("Sweet Craving")) 1 else 0
            val spicyCraving = if (sensations.contains("Spicy Craving")) 1 else 0

            val bowelMovement = prefs.getString("bowel_movement", "Regular") ?: "Regular"
            val hydrationLevel = prefs.getInt("hydration_level", 4)
            val mood = prefs.getString("mood", "Neutral") ?: "Neutral"
            val physicalActivity = prefs.getString("physical_activity", "Moderate") ?: "Moderate"
            val digestion = prefs.getString("digestion", "Normal") ?: "Normal"
            val appetite = selectedAppetite ?: "Normal"

            // Create Request Object
            val request = DailyCheckinRequest(
                user_id = userId,
                sleep_hours = sleepHours,
                sleep_quality = sleepQuality,
                stress_level = stressLevel,
                morning_energy = morningEnergy,
                evening_energy = eveningEnergy,
                body_dryness = bodyDryness,
                body_heat = bodyHeat,
                body_heaviness = bodyHeaviness,
                cold_body = coldBody,
                sweet_craving = sweetCraving,
                spicy_craving = spicyCraving,
                elimination = bowelMovement,
                hydration_level = hydrationLevel,
                mood = mood,
                physical_activity = physicalActivity,
                digestion = digestion,
                appetite = appetite
            )

            // Show Loading
             android.widget.Toast.makeText(this, "Submitting...", android.widget.Toast.LENGTH_SHORT).show()
             btnSubmit.isEnabled = false

            RetrofitClient.instance.submitDailyCheckin(request).enqueue(object : retrofit2.Callback<DailyCheckinResponse> {
                override fun onResponse(call: retrofit2.Call<DailyCheckinResponse>, response: retrofit2.Response<DailyCheckinResponse>) {
                    btnSubmit.isEnabled = true
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.status == "success") {
                            // Extract Scores from Response
                            val vata = res.scores?.get("Vata") ?: 0
                            val pitta = res.scores?.get("Pitta") ?: 0
                            val kapha = res.scores?.get("Kapha") ?: 0
                            
                            // ---- NEW: Save Body Balance Score using Custom Script ----
                            val balanceRequest = BodyBalanceRequest(
                                user_id = userId,
                                vata = vata,
                                pitta = pitta,
                                kapha = kapha
                            )
                            
                            RetrofitClient.instance.saveBodyBalance(balanceRequest).enqueue(object : retrofit2.Callback<BodyBalanceResponse> {
                                override fun onResponse(call: retrofit2.Call<BodyBalanceResponse>, balanceRes: retrofit2.Response<BodyBalanceResponse>) {
                                    if (balanceRes.isSuccessful && balanceRes.body() != null) {
                                         if (balanceRes.body()!!.status == "success") {
                                             android.util.Log.d("BodyBalance", "Success: ${balanceRes.body()!!.body_balance_score}")
                                             android.widget.Toast.makeText(this@AppetiteLevelActivity, "Balance Score: ${balanceRes.body()!!.body_balance_score}", android.widget.Toast.LENGTH_LONG).show()
                                         } else {
                                             android.util.Log.e("BodyBalance", "Failed: ${balanceRes.body()!!.message}")
                                             android.widget.Toast.makeText(this@AppetiteLevelActivity, "Balance Error: ${balanceRes.body()!!.message}", android.widget.Toast.LENGTH_LONG).show()
                                         }
                                    } else {
                                        android.util.Log.e("BodyBalance", "Server Error: ${balanceRes.code()}")
                                        android.widget.Toast.makeText(this@AppetiteLevelActivity, "Balance Server Error: ${balanceRes.code()}", android.widget.Toast.LENGTH_LONG).show()
                                    }

                                    // Proceed to confirmation screen
                                    val intent = Intent(this@AppetiteLevelActivity, ConfirmationActivity::class.java)
                                    intent.putExtra("vata", vata.toDouble())
                                    intent.putExtra("pitta", pitta.toDouble())
                                    intent.putExtra("kapha", kapha.toDouble())
                                    intent.putExtra("dominant", res.dominant ?: "Pending")

                                    startActivity(intent)
                                    finishAffinity()
                                }

                                override fun onFailure(call: retrofit2.Call<BodyBalanceResponse>, t: Throwable) {
                                     android.util.Log.e("BodyBalance", "Network Failure: ${t.message}")
                                     android.widget.Toast.makeText(this@AppetiteLevelActivity, "Balance Network Error: ${t.message}", android.widget.Toast.LENGTH_LONG).show()

                                    // Proceed to confirmation
                                    val intent = Intent(this@AppetiteLevelActivity, ConfirmationActivity::class.java)
                                    intent.putExtra("vata", vata.toDouble())
                                    intent.putExtra("pitta", pitta.toDouble())
                                    intent.putExtra("kapha", kapha.toDouble())
                                    intent.putExtra("dominant", res.dominant ?: "Pending")

                                    startActivity(intent)
                                    finishAffinity()
                                }
                            })
                            
                        } else {
                            btnSubmit.isEnabled = true
                            android.widget.Toast.makeText(this@AppetiteLevelActivity, "Failed: ${res.message}", android.widget.Toast.LENGTH_LONG).show()
                        }
                    } else {
                        btnSubmit.isEnabled = true
                        android.widget.Toast.makeText(this@AppetiteLevelActivity, "Server Error: ${response.code()}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<DailyCheckinResponse>, t: Throwable) {
                    btnSubmit.isEnabled = true
                    android.widget.Toast.makeText(this@AppetiteLevelActivity, "Connection Error: ${t.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            })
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
