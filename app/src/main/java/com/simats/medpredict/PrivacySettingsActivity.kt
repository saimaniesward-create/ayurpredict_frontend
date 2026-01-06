package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.switchmaterial.SwitchMaterial

class PrivacySettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy_settings)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // Setup SharedPreferences
        val prefs = getSharedPreferences("PrivacyPrefs", MODE_PRIVATE)

        // --- Setup Switches with Persistence ---

        // 1. Research Participation (Default: False)
        setupSwitch(
            R.id.settingResearch,
            R.drawable.ic_research,
            "Research Participation",
            "Allow sharing of anonymized data for research purposes",
            "pref_research",
            false,
            prefs
        )

        // 2. Partner Data Sharing (Default: False)
        setupSwitch(
            R.id.settingPartner,
            R.drawable.ic_partner_data,
            "Partner Data Sharing",
            "Share your wellness data with trusted partners for personalized offers",
            "pref_partner",
            false,
            prefs
        )

        // 3. Personalized Content (Default: True)
        setupSwitch(
            R.id.settingPersonalizedContent,
            R.drawable.ic_personalized_content,
            "Personalized Content",
            "Enable personalized content based on your wellness data",
            "pref_personal_content",
            true,
            prefs
        )

        // 4. Tailored Recommendations (Default: True)
        setupSwitch(
            R.id.settingTailoredRecommendations,
            R.drawable.ic_tailored_recommendations,
            "Tailored Recommendations",
            "Receive tailored recommendations based on your health patterns",
            "pref_tailored_recs",
            true,
            prefs
        )

        // --- Setup Action Buttons ---

        // Data Retention Period
        val dataRetentionView = findViewById<View>(R.id.settingDataRetention)
        dataRetentionView.setOnClickListener {
            showRetentionDialog()
        }

        // Request Data Copy
        val requestDataView = findViewById<View>(R.id.settingRequestData)
        requestDataView.setOnClickListener {
            simulateDataAction("Requesting Data Copy...", "Data export initiated. You will receive an email shortly.")
        }

        // Delete Account
        val deleteAccountView = findViewById<View>(R.id.settingDeleteAccount)
        deleteAccountView.setOnClickListener {
            showDeleteAccountDialog()
        }

        // --- Bottom Navigation ---
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_profile
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, DashboardActivity::class.java)); true }
                R.id.nav_checkin -> { startActivity(Intent(this, SleepHoursActivity::class.java)); true }
                R.id.nav_guidance -> { startActivity(Intent(this, GuidanceActivity::class.java)); true }
                R.id.nav_insights -> { 
                     // Navigate to Visual Insights
                    startActivity(Intent(this, InsightsActivity::class.java)); true
                }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }

    private fun setupSwitch(
        viewId: Int,
        iconRes: Int,
        title: String,
        subtitle: String,
        prefKey: String,
        defaultValue: Boolean,
        prefs: android.content.SharedPreferences
    ) {
        val parentView = findViewById<View>(viewId)
        parentView.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(iconRes)
        parentView.findViewById<TextView>(R.id.tvSettingTitle).text = title
        parentView.findViewById<TextView>(R.id.tvSettingSubtitle).text = subtitle
        
        val switch = parentView.findViewById<SwitchMaterial>(R.id.switchSetting)
        
        // Load saved state
        switch.isChecked = prefs.getBoolean(prefKey, defaultValue)

        // Save new state on change
        switch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(prefKey, isChecked).apply()
            val status = if (isChecked) "Enabled" else "Disabled"
            // Optional: Show toast for feedback
            // Toast.makeText(this, "$title $status", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showRetentionDialog() {
        val options = arrayOf("3 Months", "6 Months", "1 Year", "Forever")
        android.app.AlertDialog.Builder(this)
            .setTitle("Select Retention Period")
            .setItems(options) { _, which ->
                Toast.makeText(this, "Retention set to: ${options[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun simulateDataAction(loadingMsg: String, successMsg: String) {
        val progressDialog = android.app.ProgressDialog(this)
        progressDialog.setMessage(loadingMsg)
        progressDialog.setCancelable(false)
        progressDialog.show()

        // Simulate 2 second network delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            progressDialog.dismiss()
            android.app.AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage(successMsg)
                .setPositiveButton("OK", null)
                .show()
        }, 2000)
    }

    private fun showDeleteAccountDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to permanently delete your account? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                simulateDataAction("Deleting Account...", "Your account has been scheduled for deletion.")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
