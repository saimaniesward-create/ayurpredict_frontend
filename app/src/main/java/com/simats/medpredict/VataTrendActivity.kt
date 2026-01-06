package com.simats.medpredict

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VataTrendActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vata_trend)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // Initialize Bottom Nav
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_home // Keep 'Home' selected as this is a sub-screen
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

        // Fetch Data from Server
        fetchVataTrend()
    }

    private fun fetchVataTrend() {
        val prefs = getSharedPreferences("medpredict_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)

        if (userId == -1) return

        RetrofitClient.instance.getVataTrend(userId).enqueue(object : Callback<VataTrendResponse> {
            override fun onResponse(call: Call<VataTrendResponse>, response: Response<VataTrendResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.status == "success" && res.history != null) {
                        updateUI(res.history, res.insight, res.trend_text)
                    }
                }
            }

            override fun onFailure(call: Call<VataTrendResponse>, t: Throwable) {
                t.printStackTrace()
            }
        })
    }

    private fun updateUI(history: List<VataHistoryItem>, insight: String?, trendText: String?) {
        val tvTrend = findViewById<TextView>(R.id.tvVataTrend)

        // 1. Update Latest Score
        // Get the latest NON-ZERO score if possible, or just the last item
        val latestValid = history.lastOrNull { it.vata_score > 0 } ?: history.lastOrNull()
        val tvScore = findViewById<TextView>(R.id.tvVataScoreValue)
        tvScore.text = (latestValid?.vata_score ?: 0).toString()

        // 2. Update Trend Text (From Server)
        if (!trendText.isNullOrEmpty()) {
            tvTrend.text = trendText
            if (trendText.contains("+")) {
                tvTrend.setTextColor(Color.parseColor("#FF5252")) // Red
            } else if (trendText.contains("-")) {
                tvTrend.setTextColor(Color.parseColor("#4B8869")) // Green
            } else {
                tvTrend.setTextColor(Color.GRAY)
            }
            tvTrend.visibility = android.view.View.VISIBLE
        } else {
             tvTrend.visibility = android.view.View.GONE
        }

        // 3. Update Insight
        if (!insight.isNullOrEmpty()) {
            findViewById<TextView>(R.id.tvVataInsights).text = insight
        }

        // 4. Draw Chart
        setupChart(history)
    }

    private fun setupChart(history: List<VataHistoryItem>) {
        val chart = findViewById<LineChart>(R.id.vataChart)
        
        val dayLabels = getDynamicDailyLabels()
        val dayDates = getLast7DaysDates() // yyyy-MM-dd
        
        val entries = ArrayList<Entry>()
        
        // Map history data to the 7-day window
        for (item in history) {
            val index = dayDates.indexOf(item.checkin_date)
            if (index != -1) {
                 if (item.vata_score > 0) {
                     entries.add(Entry(index.toFloat(), item.vata_score.toFloat()))
                 }
            }
        }
        
        // Sort entries by X index to ensure line draws correctly
        entries.sortBy { it.x }

        val dataSet = LineDataSet(entries, "")
        dataSet.color = Color.parseColor("#4B8869")
        dataSet.lineWidth = 3f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawCircles(true)
        dataSet.setCircleColor(Color.parseColor("#4B8869"))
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
        chart.axisLeft.isEnabled = false // Hidden as per original Vata/Pitta/Kapha design? Or enable grid?
        // Original code had axisLeft disabled. Keeping it disabled to match design.
        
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
