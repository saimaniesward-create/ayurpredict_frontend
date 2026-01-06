package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HelpCenterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help_center)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupHubItems()
    }

    private fun setupHubItems() {
        // FAQ
        val itemFaq = findViewById<View>(R.id.itemFaq)
        setupItem(itemFaq, R.drawable.ic_help_center, "FAQs") {
            startActivity(Intent(this, FAQActivity::class.java))
        }

        // Contact Support
        val itemContact = findViewById<View>(R.id.itemContact)
        setupItem(itemContact, R.drawable.ic_support_headset, "Contact Support") {
            Toast.makeText(this, "Opening Support Chat...", Toast.LENGTH_SHORT).show()
        }

        // Troubleshooting
        val itemTroubleshoot = findViewById<View>(R.id.itemTroubleshoot)
        setupItem(itemTroubleshoot, R.drawable.ic_troubleshoot, "Troubleshooting") {
            Toast.makeText(this, "Troubleshooting Guide", Toast.LENGTH_SHORT).show()
        }

        // Guide
        val itemGuide = findViewById<View>(R.id.itemGuide)
        setupItem(itemGuide, R.drawable.ic_guide_book, "AyurPredict Guide") {
            Toast.makeText(this, "Loading User Guide...", Toast.LENGTH_SHORT).show()
        }

        // Community
        val itemCommunity = findViewById<View>(R.id.itemCommunity)
        setupItem(itemCommunity, R.drawable.ic_community_forum, "Community Forum") {
            Toast.makeText(this, "Joining Community...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupItem(view: View, iconRes: Int, title: String, onClick: () -> Unit) {
        view.findViewById<ImageView>(R.id.ivIcon).setImageResource(iconRes)
        view.findViewById<TextView>(R.id.tvTitle).text = title
        view.setOnClickListener { onClick() }
    }
}
