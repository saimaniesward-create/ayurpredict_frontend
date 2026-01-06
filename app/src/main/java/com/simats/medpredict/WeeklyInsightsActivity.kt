package com.simats.medpredict

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.tabs.TabLayout

class WeeklyInsightsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weekly_insights)

        // Back Button
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // Tabs
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val dailyTab = tabLayout.newTab().setText("Daily")
        val weeklyTab = tabLayout.newTab().setText("Weekly")
        tabLayout.addTab(dailyTab)
        tabLayout.addTab(weeklyTab)
        
        // Select Weekly by default
        weeklyTab.select()

        // Tabs Listener
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.text == "Daily") {
                    // Switch to Daily Activity
                    startActivity(Intent(this@WeeklyInsightsActivity, InsightsActivity::class.java))
                    overridePendingTransition(0, 0) // No animation for "tab" feel
                    finish()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Bottom Nav
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_insights
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, DashboardActivity::class.java)); true }
                R.id.nav_checkin -> { startActivity(Intent(this, SleepHoursActivity::class.java)); true }
                R.id.nav_guidance -> { startActivity(Intent(this, GuidanceActivity::class.java)); true }
                R.id.nav_insights -> true
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }

        // Charts
        setupCharts()
    }

    private fun setupCharts() {
        val weeks = arrayOf("1W", "2W", "3W", "4W")
        
        setupDoshaChart(weeks)
        setupBarChart(findViewById(R.id.chartSleep), "Sleep", weeks)
        setupBarChart(findViewById(R.id.chartHydration), "Hydration", weeks)
        setupBarChart(findViewById(R.id.chartStress), "Stress", weeks)
        
        fetchWeeklyInsights()
    }

    private fun fetchWeeklyInsights() {
        val prefs = getSharedPreferences("medpredict_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)

        if (userId != -1) {
            RetrofitClient.instance.getWeeklyInsights(userId).enqueue(object : retrofit2.Callback<WeeklyInsightsResponse> {
                override fun onResponse(call: retrofit2.Call<WeeklyInsightsResponse>, response: retrofit2.Response<WeeklyInsightsResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.status == "success") {
                            updateAllCharts(res.data)
                        }
                    }
                }
                override fun onFailure(call: retrofit2.Call<WeeklyInsightsResponse>, t: Throwable) {}
            })
        }
    }

    private fun updateAllCharts(data: List<WeeklyInsightItem>) {
         // Update Headers (using raw data: Index 0 is Recent)
         updateHeaders(data)
    
         // API returns [Week1(Recent), Week2, Week3, Week4(Oldest)]
         val chronologicalData = data.reversed()
         
         // Filter out leading "empty" weeks to find when user started
         val filteredData = ArrayList<WeeklyInsightItem>()
         var hasStarted = false
         
         for (item in chronologicalData) {
             val totalScore = item.avg_dosha + item.avg_sleep + item.avg_stress + item.avg_hydration
             if (totalScore > 0) {
                 hasStarted = true
             }
             if (hasStarted) {
                 filteredData.add(item)
             }
         }
         
         // If completely empty, show at least one blank if needed, or just 0 entries
         if (filteredData.isEmpty() && chronologicalData.isNotEmpty()) {
             // Just take the recent one to avoid crash/empty, or handle empty gracefully
             filteredData.add(chronologicalData.last())
         }

         // FIXED LABELS: Always 1W, 2W, 3W, 4W
         val weeks = arrayOf("1W", "2W", "3W", "4W")

         val doshaEntries = ArrayList<Entry>()
         val sleepEntries = ArrayList<BarEntry>()
         val hydrationEntries = ArrayList<BarEntry>()
         val stressEntries = ArrayList<BarEntry>()

         // Map filtered data to indices 0, 1, 2...
         // filteredData[0] is the First Week the user started -> Plot at x=0 (1W)
         for (i in filteredData.indices) {
             if (i >= 4) break // Limit to 4 weeks just in case
             
             val item = filteredData[i]
             val x = i.toFloat()
             
             doshaEntries.add(Entry(x, item.avg_dosha.toFloat()))
             sleepEntries.add(BarEntry(x, item.avg_sleep))
             hydrationEntries.add(BarEntry(x, item.avg_hydration))
             stressEntries.add(BarEntry(x, item.avg_stress))
         }
         
         // Update Charts with FIXED labels
         updateLineChart(findViewById(R.id.chartDosha), doshaEntries, weeks)
         updateBarChartWithData(findViewById(R.id.chartSleep), sleepEntries, "Sleep", weeks)
         updateBarChartWithData(findViewById(R.id.chartHydration), hydrationEntries, "Hydration", weeks)
         updateBarChartWithData(findViewById(R.id.chartStress), stressEntries, "Stress", weeks)
    }

    private fun updateHeaders(data: List<WeeklyInsightItem>) {
        if (data.isEmpty()) return
        
        // Data is already sorted Descending (Recent first) by API
        val current = data[0]
        
        // 1. Dosha Trend
        val tvDoshaTrend = findViewById<android.widget.TextView>(R.id.tvDoshaTrend)
        setTrend(tvDoshaTrend, current.dosha_trend)

        // 2. Sleep
        findViewById<android.widget.TextView>(R.id.tvSleepValue).text = String.format("%.1f hours", current.avg_sleep)
        setTrend(findViewById(R.id.tvSleepTrend), current.sleep_trend)

        // 3. Hydration
        findViewById<android.widget.TextView>(R.id.tvHydrationValue).text = String.format("%.1f liters", current.avg_hydration)
        setTrend(findViewById(R.id.tvHydrationTrend), current.hydration_trend)

        // 4. Stress
        val stressText = when {
            current.avg_stress <= 3 -> "Low"
            current.avg_stress <= 7 -> "Moderate"
            else -> "High"
        }
        findViewById<android.widget.TextView>(R.id.tvStressValue).text = stressText
        setTrend(findViewById(R.id.tvStressTrend), current.stress_trend)
    }

    private fun setTrend(tv: android.widget.TextView, trend: String?) {
        if (trend.isNullOrEmpty() || trend == "N/A" || trend == "Stable") {
            tv.text = trend ?: "N/A"
            tv.setTextColor(Color.GRAY)
            return
        }
        
        tv.text = trend
        
        if (trend.startsWith("+") || trend.equals("Increased", ignoreCase = true)) {
             if (trend.equals("Increased", ignoreCase = true)) {
                 tv.setTextColor(Color.parseColor("#FF5252")) // Red
             } else {
                 tv.setTextColor(Color.parseColor("#4B8869")) // Green
             }
        } else if (trend.startsWith("-") || trend.equals("Decreased", ignoreCase = true)) {
             if (trend.equals("Decreased", ignoreCase = true)) {
                 tv.setTextColor(Color.parseColor("#4B8869")) // Green
             } else {
                 tv.setTextColor(Color.parseColor("#FF5252")) // Red
             }
        } else {
             tv.setTextColor(Color.GRAY)
        }
    }

    private fun updateLineChart(chart: LineChart, entries: List<Entry>, labels: Array<String>) {
        val dataSet = LineDataSet(entries, "")
        dataSet.color = Color.parseColor("#4B8869")
        dataSet.lineWidth = 3f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawCircles(true)
        dataSet.setCircleColor(Color.parseColor("#4B8869"))
        dataSet.setDrawValues(false)
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#4B8869")
        dataSet.fillAlpha = 30
        
        // Update Axis
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.granularity = 1f
        chart.xAxis.setLabelCount(labels.size) // Removed force=true
        chart.xAxis.axisMaximum = (labels.size - 1).toFloat() + 0.5f
        
        chart.data = LineData(dataSet)
        chart.invalidate()
    }
    
    private fun updateBarChartWithData(chart: BarChart, entries: List<BarEntry>, label: String, labels: Array<String>) {
        val dataSet = BarDataSet(entries, label)
        dataSet.color = Color.parseColor("#E0E0E0") 
        dataSet.setDrawValues(false)
        
        // Update Axis
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.granularity = 1f
        chart.xAxis.setLabelCount(labels.size)
        chart.xAxis.axisMaximum = (labels.size - 1).toFloat() + 0.5f
        
        chart.data = BarData(dataSet)
        chart.invalidate()
    }

    private fun setupDoshaChart(labels: Array<String>) {
         val chart = findViewById<LineChart>(R.id.chartDosha)
         configureChartAppearance(chart, labels)
    }

    private fun setupBarChart(chart: BarChart, label: String, labels: Array<String>) {
        configureBarChartAppearance(chart, labels)
    }

    private fun configureChartAppearance(chart: LineChart, labels: Array<String>) {
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.axisRight.isEnabled = false
        
        // Y-Axis (Left)
        chart.axisLeft.isEnabled = true
        chart.axisLeft.setDrawGridLines(true)
        chart.axisLeft.gridColor = Color.parseColor("#E0E0E0")
        chart.axisLeft.textColor = Color.parseColor("#808080")
        chart.axisLeft.textSize = 10f
        chart.axisLeft.axisMinimum = 0f
        chart.axisLeft.axisMaximum = 100f
        chart.axisLeft.granularity = 20f
        
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.setDrawGridLines(false)
        chart.xAxis.setDrawAxisLine(false)
        chart.xAxis.textColor = Color.parseColor("#4B8869")
        chart.xAxis.textSize = 12f
        
        // Enable Touch & Highlight
        chart.setTouchEnabled(true)
        chart.isHighlightPerTapEnabled = true
        chart.isHighlightPerDragEnabled = true
        
        // Set Marker
        val marker = CustomMarkerView(chart.context, R.layout.custom_marker_view)
        marker.chartView = chart
        chart.marker = marker
        
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.granularity = 1f
        chart.xAxis.setLabelCount(4, true)
        chart.xAxis.axisMinimum = -0.5f 
        chart.xAxis.axisMaximum = 3.5f 
    }
    
    private fun configureBarChartAppearance(chart: BarChart, labels: Array<String>) {
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.axisRight.isEnabled = false
        
        // Y-Axis (Left)
        chart.axisLeft.isEnabled = true
        chart.axisLeft.setDrawGridLines(true)
        chart.axisLeft.gridColor = Color.parseColor("#E0E0E0")
        chart.axisLeft.textColor = Color.parseColor("#808080")
        chart.axisLeft.textSize = 10f
        chart.axisLeft.axisMinimum = 0f
        chart.axisLeft.axisMaximum = 10f // Fixed Max (0-10 scale)
        chart.axisLeft.granularity = 2f  // 0, 2, 4, 6, 8, 10
        
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.setDrawGridLines(false)
        chart.axisLeft.setDrawGridLines(true)
        
        // Enable Touch & Highlight
        chart.setTouchEnabled(true)
        chart.isHighlightPerTapEnabled = true
        chart.isHighlightPerDragEnabled = true
        
        // Set Marker
        val marker = CustomMarkerView(chart.context, R.layout.custom_marker_view)
        marker.chartView = chart
        chart.marker = marker
        
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.textColor = Color.parseColor("#808080")
        chart.xAxis.textSize = 10f
        
        chart.xAxis.setLabelCount(labels.size)
        // chart.xAxis.granularity = 1f // Removed locally to use one from updateBarChartWithData if needed, 
        // but here we are configuring initial appearance. 
        // Actually, let's keep it consistent with Daily
        chart.xAxis.granularity = 1f
        chart.xAxis.axisMinimum = -0.5f 
        chart.xAxis.axisMaximum = 3.5f
        
        chart.invalidate()
    }
}

