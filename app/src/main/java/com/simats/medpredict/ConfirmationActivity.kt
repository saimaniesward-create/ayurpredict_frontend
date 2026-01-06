package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class ConfirmationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmation)

        val btnGoToDashboard = findViewById<Button>(R.id.btnGoToDashboard)
        val tvDominant = findViewById<android.widget.TextView>(R.id.tvDominant)
        val tvVata = findViewById<android.widget.TextView>(R.id.tvVata)
        val tvPitta = findViewById<android.widget.TextView>(R.id.tvPitta)
        val tvKapha = findViewById<android.widget.TextView>(R.id.tvKapha)

        // Get Data
        val dominant = intent.getStringExtra("dominant") ?: "Unknown"
        val vata = intent.getDoubleExtra("vata", 0.0)
        val pitta = intent.getDoubleExtra("pitta", 0.0)
        val kapha = intent.getDoubleExtra("kapha", 0.0)

        // Set Data
        tvDominant.text = "Dominant Dosha: $dominant"
        tvVata.text = "Vata: $vata"
        tvPitta.text = "Pitta: $pitta"
        tvKapha.text = "Kapha: $kapha"

        btnGoToDashboard.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onBackPressed() {
        // Prevent user from going back to the check-in flow
        val intent = Intent(this, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}
