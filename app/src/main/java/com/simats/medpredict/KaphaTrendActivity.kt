package com.simats.medpredict

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class KaphaTrendActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kapha_trend)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        setupBottomNav()
        fetchKaphaTrend()
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.menu.findItem(R.id.nav_home).isChecked = false
        
        bottomNav.setOnItemSelectedListener {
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
                R.id.nav_profile -> { 
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true 
                }
                else -> false
            }
        }
    }

    private fun fetchKaphaTrend() {
        val sharedPref = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.instance.getKaphaTrend(userId).enqueue(object : Callback<KaphaTrendResponse> {
            override fun onResponse(call: Call<KaphaTrendResponse>, response: Response<KaphaTrendResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val resp = response.body()!!
                    if (resp.status == "success" && resp.history != null) {
                        updateUI(resp.history, resp.insight, resp.trend_text)
                    } else {
                        Toast.makeText(applicationContext, "No data available", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<KaphaTrendResponse>, t: Throwable) {
                Toast.makeText(applicationContext, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(history: List<KaphaHistoryItem>, insight: String?, trendText: String?) {
        val tvTrend = findViewById<TextView>(R.id.tvKaphaTrend)

        val latestValid = history.lastOrNull { it.kapha_score > 0 } ?: history.lastOrNull()
        val tvScore = findViewById<TextView>(R.id.tvKaphaScoreValue)
        tvScore.text = (latestValid?.kapha_score ?: 0).toString()

        if (!trendText.isNullOrEmpty()) {
            tvTrend.text = trendText
            if (trendText.contains("+")) {
                tvTrend.setTextColor(Color.parseColor("#FF5252"))
            } else if (trendText.contains("-")) {
                tvTrend.setTextColor(Color.parseColor("#4B8869"))
            } else {
                tvTrend.setTextColor(Color.GRAY)
            }
            tvTrend.visibility = View.VISIBLE
        } else {
             tvTrend.visibility = View.GONE
        }

        if (!insight.isNullOrEmpty()) {
            findViewById<TextView>(R.id.tvKaphaInsights).text = insight
        }

        setupChart(history)
    }

    private fun setupChart(history: List<KaphaHistoryItem>) {
        val chart = findViewById<com.github.mikephil.charting.charts.LineChart>(R.id.kaphaChart)
        
        val dayLabels = getDynamicDailyLabels()
        val dayDates = getLast7DaysDates() // yyyy-MM-dd
        
        val entries = ArrayList<Entry>()
        
        // Map history data to the 7-day window
        for (item in history) {
            val index = dayDates.indexOf(item.checkin_date)
            if (index != -1) {
                 if (item.kapha_score > 0) {
                     entries.add(Entry(index.toFloat(), item.kapha_score.toFloat()))
                 }
            }
        }
        
        // Sort entries by X index
        entries.sortBy { it.x }

        val dataSet = LineDataSet(entries, "")
        dataSet.color = Color.parseColor("#2196F3")
        dataSet.lineWidth = 3f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawCircles(true)
        dataSet.setCircleColor(Color.parseColor("#2196F3"))
        dataSet.circleRadius = 5f
        dataSet.setDrawValues(false)
        dataSet.setDrawFilled(false)

        chart.data = LineData(dataSet)
        
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setTouchEnabled(false)
        chart.setDrawBorders(false)
        chart.axisRight.isEnabled = false
        
        // Y-Axis
        chart.axisLeft.isEnabled = false
        
        // X-Axis
        val xAxis = chart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(false)
        xAxis.textColor = Color.parseColor("#666666")
        xAxis.textSize = 10f
        
        xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(dayLabels)
        xAxis.granularity = 1f
        xAxis.setLabelCount(7)
        xAxis.axisMinimum = -0.5f 
        xAxis.axisMaximum = 6.5f
        
        // Enable Touch & Highlight
        chart.setTouchEnabled(true)
        chart.isHighlightPerTapEnabled = true
        chart.isHighlightPerDragEnabled = true
        
        // Set Marker
        val marker = CustomMarkerView(this, R.layout.custom_marker_view)
        marker.chartView = chart
        chart.marker = marker
        
        chart.extraBottomOffset = 10f
        chart.invalidate()
    }
    
    private fun getDynamicDailyLabels(): List<String> {
        val labels = ArrayList<String>()
        val calendar = java.util.Calendar.getInstance()
        val sdf = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
        
        // Window of last 7 days including today
        calendar.add(java.util.Calendar.DAY_OF_YEAR, -6)
        
        for (i in 0 until 7) {
            labels.add(sdf.format(calendar.time))
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return labels
    }
    
    private fun getLast7DaysDates(): List<String> {
        val dates = ArrayList<String>()
        val calendar = java.util.Calendar.getInstance()
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        
        calendar.add(java.util.Calendar.DAY_OF_YEAR, -6)
        
        for (i in 0 until 7) {
            dates.add(sdf.format(calendar.time))
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return dates
    }
}
