package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class GuidanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guidance)


        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBar)
        val contentLayout = findViewById<android.widget.LinearLayout>(R.id.contentLayout)
        val tvDoshaTitle = findViewById<android.widget.TextView>(R.id.tvDoshaTitle)
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)

        // Back
        btnBack.setOnClickListener { finish() }

        // Fetch Data
        val userId = getSharedPreferences("medpredict_prefs", MODE_PRIVATE).getInt("user_id", -1)
        if (userId != -1) {
            fetchRecommendations(userId, progressBar, contentLayout, tvDoshaTitle, tabLayout, viewPager)
        } else {
             android.widget.Toast.makeText(this, "User ID not found", android.widget.Toast.LENGTH_SHORT).show()
             // Maybe redirect to login
        }

        // Bottom nav
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_guidance
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, DashboardActivity::class.java)); true }
                R.id.nav_checkin -> { startActivity(Intent(this, SleepHoursActivity::class.java)); true }
                R.id.nav_guidance -> true
                R.id.nav_insights -> { startActivity(Intent(this, InsightsActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }

    private fun fetchRecommendations(
        userId: Int,
        progressBar: android.widget.ProgressBar,
        contentLayout: android.view.View,
        tvDoshaTitle: android.widget.TextView,
        tabLayout: TabLayout,
        viewPager: ViewPager2
    ) {
        RetrofitClient.instance.getRecommendations(userId).enqueue(object : retrofit2.Callback<GuidanceResponse> {
            override fun onResponse(call: retrofit2.Call<GuidanceResponse>, response: retrofit2.Response<GuidanceResponse>) {
                progressBar.visibility = android.view.View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    contentLayout.visibility = android.view.View.VISIBLE

                    val dosha = data.dominant_dosha ?: "Vata"
                    tvDoshaTitle.text = "Your Personalized Guidance"

                    val recommendation = data.recommendations?.get(dosha)

                    // Setup ViewPager
                    viewPager.adapter = GuidanceViewPagerAdapter(this@GuidanceActivity, recommendation)
                    viewPager.isUserInputEnabled = false

                    TabLayoutMediator(tabLayout, viewPager) { tab, position ->
                        tab.text = when (position) {
                            0 -> "Food Plan"
                            1 -> "Herbal Recommendations"
                            2 -> "Lifestyle Guidance"
                            3 -> "Yoga & Breathing"
                            else -> null
                        }
                    }.attach()

                } else {
                    android.widget.Toast.makeText(this@GuidanceActivity, "Failed to load guidance", android.widget.Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<GuidanceResponse>, t: Throwable) {
                progressBar.visibility = android.view.View.GONE
                android.widget.Toast.makeText(this@GuidanceActivity, "Error: ${t.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (bottomNav.selectedItemId != R.id.nav_guidance) {
            bottomNav.selectedItemId = R.id.nav_guidance
        }
    }
}
