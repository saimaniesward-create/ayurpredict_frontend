package com.simats.medpredict

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class SubscriptionActivity : AppCompatActivity() {

    private var selectedPlan = "annual" // Default

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subscription)

        val btnClose = findViewById<ImageView>(R.id.btnClose)
        val btnContinue = findViewById<Button>(R.id.btnContinue)
        val cardMonthly = findViewById<MaterialCardView>(R.id.cardMonthly)
        val cardAnnual = findViewById<MaterialCardView>(R.id.cardAnnual)
        val paymentOverlay = findViewById<View>(R.id.paymentOverlay)
        val paymentProgress = findViewById<ProgressBar>(R.id.paymentProgress)
        val ivSuccess = findViewById<ImageView>(R.id.ivSuccess)
        val tvPaymentStatus = findViewById<TextView>(R.id.tvPaymentStatus)

        btnClose.setOnClickListener { finish() }

        // Plan Selection Logic
        cardMonthly.setOnClickListener {
            selectedPlan = "monthly"
            updateUI()
        }

        cardAnnual.setOnClickListener {
            selectedPlan = "annual"
            updateUI()
        }

        btnContinue.setOnClickListener {
            startMockPayment(paymentOverlay, paymentProgress, ivSuccess, tvPaymentStatus)
        }

        findViewById<TextView>(R.id.tvTerms).setOnClickListener {
            startActivity(Intent(this, TermsOfServiceActivity::class.java))
        }

        updateUI()
    }

    private fun updateUI() {
        val cardMonthly = findViewById<MaterialCardView>(R.id.cardMonthly)
        val cardAnnual = findViewById<MaterialCardView>(R.id.cardAnnual)

        if (selectedPlan == "monthly") {
            cardMonthly.strokeColor = Color.parseColor("#1DE05A")
            cardMonthly.strokeWidth = 4
            cardAnnual.strokeColor = Color.TRANSPARENT
            cardAnnual.strokeWidth = 0
        } else {
            cardAnnual.strokeColor = Color.parseColor("#1DE05A")
            cardAnnual.strokeWidth = 4
            cardMonthly.strokeColor = Color.TRANSPARENT
            cardMonthly.strokeWidth = 0
        }
    }

    private fun startMockPayment(overlay: View, progress: ProgressBar, successIcon: ImageView, statusText: TextView) {
        overlay.visibility = View.VISIBLE
        progress.visibility = View.VISIBLE
        successIcon.visibility = View.GONE
        statusText.text = "Processing Payment..."

        Handler(Looper.getMainLooper()).postDelayed({
            // Phase 2: Success
            progress.visibility = View.GONE
            successIcon.visibility = View.VISIBLE
            statusText.text = "Payment Successful!"
            
            // Save premium status
            val prefs = getSharedPreferences("medpredict_prefs", MODE_PRIVATE)
            prefs.edit().putBoolean("is_premium", true).apply()

            Handler(Looper.getMainLooper()).postDelayed({
                Toast.makeText(this, "Welcome to AyurPredict Premium!", Toast.LENGTH_LONG).show()
                finish()
            }, 1500)

        }, 2500)
    }
}
