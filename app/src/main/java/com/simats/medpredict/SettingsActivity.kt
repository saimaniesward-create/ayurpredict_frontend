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

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // --- Setup each setting item ---

        // Subscription
        val subscriptionView = findViewById<View>(R.id.settingSubscription)
        subscriptionView.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(R.drawable.ic_subscription)
        subscriptionView.findViewById<TextView>(R.id.tvSettingTitle).text = "Subscription"
        subscriptionView.findViewById<TextView>(R.id.tvSettingSubtitle).text = "Manage your subscription"
        subscriptionView.setOnClickListener {
            startActivity(Intent(this, SubscriptionActivity::class.java))
        }

        // Notifications
        val notificationsView = findViewById<View>(R.id.settingNotifications)
        notificationsView.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(R.drawable.ic_profile) // Placeholder
        notificationsView.findViewById<TextView>(R.id.tvSettingTitle).text = "Notifications"
        notificationsView.findViewById<TextView>(R.id.tvSettingSubtitle).text = "Customize your notification settings"
        notificationsView.findViewById<SwitchMaterial>(R.id.switchSetting).isChecked = true

        // Language
        val languageView = findViewById<View>(R.id.settingLanguage)
        languageView.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(R.drawable.ic_language)
        languageView.findViewById<TextView>(R.id.tvSettingTitle).text = "Language"
        languageView.findViewById<TextView>(R.id.tvSettingSubtitle).text = "Choose your preferred language"
        languageView.setOnClickListener {
            Toast.makeText(this, "Language settings coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Privacy
        val privacyView = findViewById<View>(R.id.settingPrivacy)
        privacyView.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(R.drawable.ic_privacy)
        privacyView.findViewById<TextView>(R.id.tvSettingTitle).text = "Privacy"
        privacyView.findViewById<TextView>(R.id.tvSettingSubtitle).text = "Adjust your privacy settings"
        privacyView.setOnClickListener {
            startActivity(Intent(this, PrivacySettingsActivity::class.java))
        }

        // Help Center
        val helpCenterView = findViewById<View>(R.id.settingHelpCenter)
        helpCenterView.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(R.drawable.ic_help_center)
        helpCenterView.findViewById<TextView>(R.id.tvSettingTitle).text = "Help Center"
        helpCenterView.findViewById<TextView>(R.id.tvSettingSubtitle).text = "Get help and support"
        helpCenterView.setOnClickListener {
            startActivity(Intent(this, HelpCenterActivity::class.java))
        }

        // Terms of Service
        val termsView = findViewById<View>(R.id.settingTerms)
        termsView.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(R.drawable.ic_terms_of_service)
        termsView.findViewById<TextView>(R.id.tvSettingTitle).text = "Terms of Service"
        termsView.findViewById<TextView>(R.id.tvSettingSubtitle).text = "Read our terms of service"
        termsView.setOnClickListener {
            startActivity(Intent(this, TermsOfServiceActivity::class.java))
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
                    startActivity(Intent(this, InsightsActivity::class.java))
                    true 
                }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }
}
