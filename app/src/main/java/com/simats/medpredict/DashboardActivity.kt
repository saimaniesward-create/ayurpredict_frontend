package com.simats.medpredict

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardActivity : AppCompatActivity() {

    override fun onResume() {
        super.onResume()
        // Ensure Home is always selected when we return to this screen
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (bottomNav.selectedItemId != R.id.nav_home) {
            bottomNav.selectedItemId = R.id.nav_home
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            setContentView(R.layout.activity_dashboard)

            val ivNotifications = findViewById<ImageView>(R.id.ivNotifications)
            ivNotifications.setOnClickListener {
                startActivity(Intent(this, NotificationsActivity::class.java))
            }

            val tvVata = findViewById<TextView>(R.id.tvVata)
            val tvPitta = findViewById<TextView>(R.id.tvPitta)
            val tvKapha = findViewById<TextView>(R.id.tvKapha)

            // Setup Card Click Listeners for Navigation
            findViewById<androidx.cardview.widget.CardView>(R.id.cardVata).setOnClickListener {
                startActivity(Intent(this, VataTrendActivity::class.java))
            }
            findViewById<androidx.cardview.widget.CardView>(R.id.cardPitta).setOnClickListener {
                startActivity(Intent(this, PittaTrendActivity::class.java))
            }
            findViewById<androidx.cardview.widget.CardView>(R.id.cardKapha).setOnClickListener {
                startActivity(Intent(this, KaphaTrendActivity::class.java))
            }

            // Keep TextView listeners as backup/redundancy if user clicks text specifically
            tvVata.setOnClickListener { startActivity(Intent(this, VataTrendActivity::class.java)) }
            tvPitta.setOnClickListener { startActivity(Intent(this, PittaTrendActivity::class.java)) }
            tvKapha.setOnClickListener { startActivity(Intent(this, KaphaTrendActivity::class.java)) }
            
            findViewById<android.widget.Button>(R.id.btnViewAllInsights).setOnClickListener {
                startActivity(Intent(this, GuidanceActivity::class.java))
            }
            
            // Set Dynamic Greeting based on time
            val prefs = getSharedPreferences("medpredict_prefs", MODE_PRIVATE)
            val userName = prefs.getString("user_name", "User") ?: "User"
            val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
            
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            val greeting = when (hour) {
                in 5..11 -> "Good Morning"
                in 12..16 -> "Good Afternoon"
                else -> "Good Evening"
            }
            tvGreeting.text = "$greeting, $userName"
            
            findViewById<android.widget.Button>(R.id.btnViewCheckinDetails).setOnClickListener {
                startActivity(Intent(this, DailyCheckinSummaryActivity::class.java))
            }

            setupDoshaChart()
            
            // Fetch Scores to display on the cards
            fetchDailyScores()

            // Initialize Daily Reminder
            setupDailyReminder()

            val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
            bottomNav.selectedItemId = R.id.nav_home

            bottomNav.setOnItemSelectedListener {
                when (it.itemId) {
                    R.id.nav_home -> true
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
                    R.id.nav_profile -> {
                        startActivity(Intent(this, ProfileActivity::class.java))
                        true
                    }
                    else -> false
                }
            }

            // Chatbot FAB
            findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabChat).setOnClickListener {
                startActivity(android.content.Intent(this, ChatActivity::class.java))
            }
        } catch (e: Exception) {
            e.printStackTrace()
             // Fallback to a simple view so we can see the Toast
            val errorView = TextView(this)
            errorView.text = "Crash detected! Check logcat."
            setContentView(errorView)
            
            android.widget.Toast.makeText(this, "Layout Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun setupDailyReminder() {
        val reminderManager = ReminderManager(this)
        
        // Schedule for 9:00 AM daily
        reminderManager.scheduleDailyReminder(9, 0)

        // Request permission for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                androidx.core.app.ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }

    private fun fetchDailyScores() {
        val prefs = getSharedPreferences("medpredict_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)

        if (userId == -1) {
            return
        }

        RetrofitClient.instance.getDailyScore(userId).enqueue(object : retrofit2.Callback<GetDailyScoreResponse> {
            override fun onResponse(call: retrofit2.Call<GetDailyScoreResponse>, response: retrofit2.Response<GetDailyScoreResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    val hasData = res.status == "success" && res.scores != null && res.scores.isNotEmpty()
                    
                    val scores = if (hasData) res.scores else null
                    updateDoshaCard(scores, res.dominant, null)
                    updateCheckinStatus(hasData)

                    // Always fetch trends regardless of today's checkin status
                    fetchBodyBalance(userId)
                    fetchForecast(userId)
                } else {
                    updateCheckinStatus(false)
                    updateBodyBalanceUI(null)
                    displayForecast(null, null, null)
                }
            }

            override fun onFailure(call: retrofit2.Call<GetDailyScoreResponse>, t: Throwable) {
                t.printStackTrace()
                updateCheckinStatus(false)
                updateBodyBalanceUI(null)
                displayForecast(null, null, null)
            }
        })
    }

    private fun updateCheckinStatus(isCompleted: Boolean) {
        val tvTitle = findViewById<TextView>(R.id.tvCheckinStatusTitle)
        val tvMessage = findViewById<TextView>(R.id.tvCheckinStatusMessage)
        val btnAction = findViewById<android.widget.Button>(R.id.btnViewCheckinDetails)
        val ivImage = findViewById<ImageView>(R.id.ivCheckinImage)

        if (isCompleted) {
            tvTitle.text = "Completed"
            tvMessage.text = "Your daily check-in is complete.\nKeep up the good work!"
            tvMessage.setTextColor(Color.parseColor("#1DE05A")) // Green
            btnAction.text = "View Details"
            btnAction.setOnClickListener {
                startActivity(Intent(this, DailyCheckinSummaryActivity::class.java))
            }
            ivImage.alpha = 1.0f
        } else {
            tvTitle.text = "Pending"
            tvMessage.text = "You haven't checked in today.\nTrack your health now!"
            tvMessage.setTextColor(Color.parseColor("#FF5252")) // Red
            btnAction.text = "Start Check-in"
            btnAction.setOnClickListener {
                startActivity(Intent(this, SleepHoursActivity::class.java))
            }
            ivImage.alpha = 0.7f
        }
    }

    private fun fetchForecast(userId: Int) {
        RetrofitClient.instance.getPrediction(userId).enqueue(object : retrofit2.Callback<PredictionResponse> {
            override fun onResponse(call: retrofit2.Call<PredictionResponse>, response: retrofit2.Response<PredictionResponse>) {
                 if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.status == "success" && res.forecast != null && res.forecast.isNotEmpty()) {
                        displayForecast(res.forecast, res.forecast_status, res.forecast_trend_text)
                    }
                 }
            }

            override fun onFailure(call: retrofit2.Call<PredictionResponse>, t: Throwable) {
                // Fail silently or clear graph
            }
        })
    }

    private fun fetchBodyBalance(userId: Int) {
         RetrofitClient.instance.getBodyBalanceTrend(userId).enqueue(object : retrofit2.Callback<BodyBalanceTrendResponse> {
            override fun onResponse(call: retrofit2.Call<BodyBalanceTrendResponse>, response: retrofit2.Response<BodyBalanceTrendResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.status == "success" && res.history != null && res.history.isNotEmpty()) {
                        // 1. Update Score UI
                        val validHistory = res.history.sortedBy { it.checkin_date }.filter { it.body_balance_score > 0 }
                        val latest = validHistory.lastOrNull() 
                        
                        if (latest != null) {
                            updateBodyBalanceUI(latest.body_balance_score)
                            
                            // 2. Generate Prediction based on history
                            // Forecast now handled by fetchForecast() separate call
                        } else {
                            updateBodyBalanceUI(null)
                        }
                    } else {
                        updateBodyBalanceUI(null)
                    }
                }
            }

            override fun onFailure(call: retrofit2.Call<BodyBalanceTrendResponse>, t: Throwable) {
                 updateBodyBalanceUI(null)
            }
        })
    }

    private fun displayForecast(forecast: List<BodyBalanceForecastItem>?, statusText: String?, trendText: String?) {
        val tvForecastStatus = findViewById<TextView>(R.id.tvForecastStatus)
        val tvForecastTrend = findViewById<TextView>(R.id.tvForecastTrend)
        val doshaChart = findViewById<LineChart>(R.id.doshaChart)

        if (forecast == null || forecast.isEmpty()) {
            doshaChart.clear()
            tvForecastStatus.text = "No Data"
            tvForecastTrend.text = ""
            return
        }

        val entries = ArrayList<Entry>()
        
        forecast.forEachIndexed { index, item ->
            entries.add(Entry(index.toFloat(), item.score.toFloat()))
        }
        
        // 3. Update Chart
        val dataSet = LineDataSet(entries, "Forecast")
        dataSet.color = Color.parseColor("#4B8869")
        dataSet.lineWidth = 4f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawCircles(false)
        dataSet.setDrawValues(false)
        dataSet.setDrawFilled(false)

        doshaChart.data = LineData(dataSet)
        doshaChart.description.isEnabled = false
        doshaChart.legend.isEnabled = false
        
        // Enable Touch & Highlight
        doshaChart.setTouchEnabled(true)
        doshaChart.isHighlightPerTapEnabled = true
        doshaChart.isHighlightPerDragEnabled = true
        
        // Set Marker
        val marker = CustomMarkerView(this, R.layout.custom_marker_view)
        marker.chartView = doshaChart
        doshaChart.marker = marker
        
        doshaChart.axisLeft.isEnabled = false
        doshaChart.axisRight.isEnabled = false
        
        val xAxis = doshaChart.xAxis
        xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(false)
        xAxis.textColor = Color.parseColor("#4B8869")
        xAxis.textSize = 10f
        xAxis.granularity = 1f
        xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val idx = value.toInt().coerceIn(0, forecast.size - 1)
                return forecast[idx].day_label.replace("Day ", "D") // Shorten to D1, D2
            }
        }
        doshaChart.invalidate()
        
        // 4. Update Prediction Text
        tvForecastStatus.text = statusText ?: "Balanced"
        tvForecastTrend.text = trendText ?: ""
        
        // Color for Trend (Red if declining, Green if improving/stable)
        if (statusText?.contains("Declining") == true) {
            tvForecastTrend.setTextColor(Color.parseColor("#FF5252"))
        } else {
             tvForecastTrend.setTextColor(Color.parseColor("#1DE05A"))
        }
    }

    private fun updateBodyBalanceUI(score: Int?) {
        val tvBodyBalance = findViewById<TextView>(R.id.tvBodyBalanceScore)
        val pbBodyBalance = findViewById<android.widget.ProgressBar>(R.id.pbBodyBalance)

        if (score != null && score > 0) {
            tvBodyBalance.text = "$score"
            pbBodyBalance.progress = score
            
            // Bell Curve Logic (Option B):
            // 0 - 30: Depletion (Red/Bad)
            // 31 - 70: Balanced (Green/Good)
            // 71 - 100: Aggravation (Red/Bad)
            
            val color = when {
                score in 31..70 -> Color.parseColor("#1DE05A") // Green (Balanced)
                score > 70 -> Color.parseColor("#FF5252") // Red (Aggravated)
                score <= 30 -> Color.parseColor("#FF9800") // Orange/Red (Depleted)
                else -> Color.GRAY
            }
            pbBodyBalance.progressTintList = android.content.res.ColorStateList.valueOf(color)

            pbBodyBalance.setOnClickListener { startActivity(Intent(this, BodyBalanceTrendActivity::class.java)) }
            tvBodyBalance.setOnClickListener { startActivity(Intent(this, BodyBalanceTrendActivity::class.java)) }
        } else {
            tvBodyBalance.text = "N/A"
            pbBodyBalance.progress = 0
            pbBodyBalance.progressTintList = android.content.res.ColorStateList.valueOf(Color.GRAY)
        }
    }

    private fun updateDoshaCard(scores: Map<String, Int>?, dominant: String?, bodyBalanceScore: Int?) {
        try {
            // Find the Score TextViews (Big Numbers), not the Labels
            val tvVataScore = findViewById<TextView>(R.id.tvVataScore)
            val tvPittaScore = findViewById<TextView>(R.id.tvPittaScore)
            val tvKaphaScore = findViewById<TextView>(R.id.tvKaphaScore)
            
            if (scores == null || scores.isEmpty()) {
                 tvVataScore.text = "--"
                 tvPittaScore.text = "--"
                 tvKaphaScore.text = "--"
                 return
            }
            
            // Map keys might be "Vata" or "vata" depending on PHP
            val vata = scores["Vata"] ?: scores["vata"] ?: 0
            val pitta = scores["Pitta"] ?: scores["pitta"] ?: 0
            val kapha = scores["Kapha"] ?: scores["kapha"] ?: 0

            // If all are zero, it's likely empty data
            if (vata == 0 && pitta == 0 && kapha == 0) {
                 tvVataScore.text = "N/A"
                 tvPittaScore.text = "N/A"
                 tvKaphaScore.text = "N/A"
            } else {
                tvVataScore.text = "$vata"
                tvPittaScore.text = "$pitta"
                tvKaphaScore.text = "$kapha"
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupDoshaChart() {
         // Initial Empty State or remove entirely if unused
    }

}
