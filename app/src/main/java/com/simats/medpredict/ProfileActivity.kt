package com.simats.medpredict

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.bumptech.glide.Glide
import com.simats.medpredict.databinding.ActivityProfileBinding


class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)



        // --- Set On-Click Listeners ---
        binding.btnBack.setOnClickListener { finish() }
        binding.btnSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        binding.btnEditProfile.setOnClickListener { startActivity(Intent(this, EditProfileActivity::class.java)) }
        binding.cardAboutDoshas.setOnClickListener { startActivity(Intent(this, EducationActivity::class.java)) }
        binding.cardConsistency.setOnClickListener { startActivity(Intent(this, ConsistencyActivity::class.java)) }
        binding.btnLogout.setOnClickListener { logoutUser() }

        // --- Setup Dosha Score Items in Profile (Initial Placeholder / Listeners) ---
        // We set listeners here, but text will be updated by API
        setupDoshaItem(binding.includeVata.root, "Vata", 0, R.drawable.ic_vata, VataTrendActivity::class.java)
        setupDoshaItem(binding.includePitta.root, "Pitta", 0, R.drawable.ic_pitta, PittaTrendActivity::class.java)
        setupDoshaItem(binding.includeKapha.root, "Kapha", 0, R.drawable.ic_kapha, KaphaTrendActivity::class.java)

        // --- Bottom Navigation ---
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        // Load profile data every time the screen is shown
        loadUserProfile()
        fetchDailyScores()
        
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        if (bottomNav.selectedItemId != R.id.nav_profile) {
            bottomNav.selectedItemId = R.id.nav_profile
        }
    }
    
    private fun getAuthToken(): String? {
        val sharedPref = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        return sharedPref.getString("api_token", null)
    }

    private fun fetchDailyScores() {
        val prefs = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)

        if (userId != -1) {
            RetrofitClient.instance.getDailyScore(userId).enqueue(object : retrofit2.Callback<GetDailyScoreResponse> {
                override fun onResponse(call: retrofit2.Call<GetDailyScoreResponse>, response: retrofit2.Response<GetDailyScoreResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.status == "success" && res.scores != null) {
                            val vata = res.scores["Vata"] ?: res.scores["vata"] ?: 0
                            val pitta = res.scores["Pitta"] ?: res.scores["pitta"] ?: 0
                            val kapha = res.scores["Kapha"] ?: res.scores["kapha"] ?: 0
                            
                            updateDoshaUI(binding.includeVata.root, "Vata", vata)
                            updateDoshaUI(binding.includePitta.root, "Pitta", pitta)
                            updateDoshaUI(binding.includeKapha.root, "Kapha", kapha)
                        }
                    }
                }
                override fun onFailure(call: retrofit2.Call<GetDailyScoreResponse>, t: Throwable) {
                    // Fail silently
                }
            })
        }
    }
    
    private fun loadUserProfile() {
        val prefs = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)
        if (userId == -1) {
            Toast.makeText(this, "You are not logged in.", Toast.LENGTH_SHORT).show()
            logoutUser()
            return
        }

        RetrofitClient.instance.getProfile(userId).enqueue(object : retrofit2.Callback<ProfileResponse> {
            override fun onResponse(call: retrofit2.Call<ProfileResponse>, response: retrofit2.Response<ProfileResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val profileResponse = response.body()!!
                    if (profileResponse.status == "success" && profileResponse.user != null) {
                        val user = profileResponse.user
                        binding.tvName.text = user.name
                        
                        // Sync Name for Dashboard
                        val sharedPref = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("user_name", user.name)
                            apply()
                        }
                        
                        // Format details
                        val details = "Email: ${user.email}\nPhone: ${user.phone ?: "N/A"}\nCountry: ${user.country ?: "N/A"}"
                        binding.tvEmail.text = details

                        // Use Glide for profile photo
                        if (!user.profile_photo.isNullOrEmpty()) {
                            Glide.with(this@ProfileActivity)
                                .load(user.profile_photo)
                                .placeholder(R.drawable.profile_user)
                                .error(R.drawable.profile_user)
                                .into(binding.imgProfile)
                        } else {
                            binding.imgProfile.setImageResource(R.drawable.profile_user)
                        }
                    } else {
                         // Token might be invalid or expired
                         Toast.makeText(this@ProfileActivity, "Session invalid", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ProfileActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<ProfileResponse>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateDoshaUI(item: View, name: String, score: Int) {
        val tvName = item.findViewById<android.widget.TextView>(R.id.tvDoshaName)
        tvName.text = "$name: $score"
    }

    private fun setupDoshaItem(item: View, name: String, score: Int, iconResId: Int, targetActivity: Class<*>) {
        val ivIcon = item.findViewById<ImageView>(R.id.ivDoshaIcon)
        val tvName = item.findViewById<android.widget.TextView>(R.id.tvDoshaName)
        ivIcon.setImageResource(iconResId)
        tvName.text = "$name: $score" // Initial 0
        item.setOnClickListener { startActivity(Intent(this, targetActivity)) }
    }

    private fun logoutUser() {
        val sharedPref = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            remove("user_id")
            remove("api_token")
            apply()
        }
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.selectedItemId = R.id.nav_profile
        binding.bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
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
                R.id.nav_profile -> true
                else -> false
            }
        }
    }
}
