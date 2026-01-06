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

class InsightsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_insights)

        // Back Button
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // Tabs
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        tabLayout.addTab(tabLayout.newTab().setText("Daily"))
        tabLayout.addTab(tabLayout.newTab().setText("Weekly"))

        // Tabs Listener
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.text == "Weekly") {
                     // Switch to Weekly Activity
                    startActivity(Intent(this@InsightsActivity, WeeklyInsightsActivity::class.java))
                    overridePendingTransition(0, 0)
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
        setupDoshaChart()
        setupSleepChart()
        setupHydrationChart()
        setupStressChart()
        
        // Fetch Data
        fetchDailyInsights()
    }

    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (bottomNav.selectedItemId != R.id.nav_insights) {
            bottomNav.selectedItemId = R.id.nav_insights
        }
    }

    private fun setupDoshaChart() {
        val chart = findViewById<LineChart>(R.id.chartDosha)
        configureChartAppearance(chart)
        // Init with empty data
        val entries = ArrayList<Entry>()
        for (i in 0 until 7) entries.add(Entry(i.toFloat(), 0f))
        val dataSet = LineDataSet(entries, "")
        dataSet.color = Color.parseColor("#4B8869")
        dataSet.lineWidth = 3f
        dataSet.setDrawCircles(true)
        dataSet.setCircleColor(Color.parseColor("#4B8869"))
        dataSet.setDrawValues(false)
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#4B8869")
        dataSet.fillAlpha = 30 
        chart.data = LineData(dataSet)
        chart.invalidate()
    }

    private fun setupSleepChart() {
        val chart = findViewById<BarChart>(R.id.chartSleep)
        configureBarChart(chart)
        initBarChartDefaultData(chart, "Sleep")
    }

    private fun setupHydrationChart() {
        val chart = findViewById<BarChart>(R.id.chartHydration)
        configureBarChart(chart)
        initBarChartDefaultData(chart, "Hydration")
    }
    
    private fun setupStressChart() {
        val chart = findViewById<BarChart>(R.id.chartStress)
        configureBarChart(chart)
        initBarChartDefaultData(chart, "Stress")
    }
    
    private fun initBarChartDefaultData(chart: BarChart, label: String) {
        val entries = ArrayList<BarEntry>()
        for (i in 0 until 7) entries.add(BarEntry(i.toFloat(), 0f))
        val dataSet = BarDataSet(entries, label)
        dataSet.color = Color.parseColor("#E0E0E0") 
        dataSet.setDrawValues(false)
        chart.data = BarData(dataSet)
        chart.invalidate()
    }
    
    private fun fetchDailyInsights() {
        val prefs = getSharedPreferences("medpredict_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)

        android.util.Log.d("InsightsActivity", "Fetching data for user: $userId")

        if (userId != -1) {
            RetrofitClient.instance.getDailyInsights(userId).enqueue(object : retrofit2.Callback<DailyInsightsResponse> {
                override fun onResponse(call: retrofit2.Call<DailyInsightsResponse>, response: retrofit2.Response<DailyInsightsResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        android.util.Log.d("InsightsActivity", "Response: ${res.status}, Data Size: ${res.data.size}")
                        if (res.status == "success") {
                            updateAllCharts(res.data)
                        } else {
                            android.widget.Toast.makeText(this@InsightsActivity, "No data found", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        android.util.Log.e("InsightsActivity", "API Error: ${response.code()}")
                        android.widget.Toast.makeText(this@InsightsActivity, "Server Error: ${response.code()}", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: retrofit2.Call<DailyInsightsResponse>, t: Throwable) {
                    android.util.Log.e("InsightsActivity", "Network Fail: ${t.message}")
                    android.widget.Toast.makeText(this@InsightsActivity, "Network Error: ${t.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun updateAllCharts(data: List<DailyInsightItem>) {
         val dayLabels = getDynamicDailyLabels()
         val dayDates = getLast7DaysDates() // yyyy-MM-dd
         
         // Prepare Entries
         val doshaEntries = ArrayList<Entry>()
         val sleepEntries = ArrayList<BarEntry>()
         val hydrationEntries = ArrayList<BarEntry>()
         val stressEntries = ArrayList<BarEntry>()
         
         // Initialize Bar Entries with 0
         for (i in 0 until 7) {
             sleepEntries.add(BarEntry(i.toFloat(), 0f))
             hydrationEntries.add(BarEntry(i.toFloat(), 0f))
             stressEntries.add(BarEntry(i.toFloat(), 0f))
         }

         for (item in data) {
             val index = dayDates.indexOf(item.date)
             if (index != -1) {
                 val x = index.toFloat()
                 if (item.dosha_score > 0) {
                     doshaEntries.add(Entry(x, item.dosha_score.toFloat()))
                 }
                 sleepEntries[index] = BarEntry(x, item.sleep_hours)
                 hydrationEntries[index] = BarEntry(x, item.hydration_liters)
                 stressEntries[index] = BarEntry(x, item.stress_level.toFloat())
             }
         }
         
         doshaEntries.sortBy { it.x }
         
         // Update Headers with latest data
         updateHeaders(data)

         // Update Charts
         updateLineChart(findViewById(R.id.chartDosha), doshaEntries, dayLabels)
         updateBarChartWithData(findViewById(R.id.chartSleep), sleepEntries, "Sleep", dayLabels)
         updateBarChartWithData(findViewById(R.id.chartHydration), hydrationEntries, "Hydration", dayLabels)
         updateBarChartWithData(findViewById(R.id.chartStress), stressEntries, "Stress", dayLabels)
    }

    private fun updateHeaders(data: List<DailyInsightItem>) {
        if (data.isEmpty()) return
        
        // Data is sorted from API (Recent First or we sorted it)
        // Wait, updateAllCharts sorts doshaEntries by X, but `data` list order?
        // Let's ensure we pick the most recent date for the header.
        val current = data.maxByOrNull { it.date } ?: return
        
        // 1. Dosha Trend
        val tvDoshaTrend = findViewById<android.widget.TextView>(R.id.tvDoshaTrend)
        setTrend(tvDoshaTrend, current.dosha_trend)

        // 2. Sleep
        findViewById<android.widget.TextView>(R.id.tvSleepValue).text = "${current.sleep_hours} hours"
        setTrend(findViewById(R.id.tvSleepTrend), current.sleep_trend)

        // 3. Hydration
        findViewById<android.widget.TextView>(R.id.tvHydrationValue).text = "${current.hydration_liters} liters"
        setTrend(findViewById(R.id.tvHydrationTrend), current.hydration_trend)

        // 4. Stress
        val stressText = when {
            current.stress_level <= 3 -> "Low"
            current.stress_level <= 7 -> "Moderate"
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
        
        // Check for positive/negative indicators
        // For Sleep/Hydration/Dosha: "+" is Green, "-" (implied if not +?) usually explicit sign or just mismatched
        // Backend returns "+10%" or "-5%" or "10%"?
        // Script says: ($pct > 0 ? "+" : "") . round($pct) . "%" -> So it has + or -. 
        // If negative, it has "-".
        
        if (trend.startsWith("+") || trend.equals("Increased", ignoreCase = true)) {
             // For Stress, "Increased" is actually BAD (Red), but for others "Increased" might be good?
             // Actually, usually +Sleep is Good (Green), +Hydration is Good (Green).
             // But +Stress is Bad (Red).
             // Let's handle Stress specifically if the text is "Increased".
             if (trend.equals("Increased", ignoreCase = true)) {
                 tv.setTextColor(Color.parseColor("#FF5252")) // Red
             } else {
                 tv.setTextColor(Color.parseColor("#4B8869")) // Green
             }
        } else if (trend.startsWith("-") || trend.equals("Decreased", ignoreCase = true)) {
             // -Stress is Good (Green).
             if (trend.equals("Decreased", ignoreCase = true)) {
                 tv.setTextColor(Color.parseColor("#4B8869")) // Green
             } else {
                 tv.setTextColor(Color.parseColor("#FF5252")) // Red
             }
        } else {
             tv.setTextColor(Color.GRAY)
        }
    }

    private fun updateLineChart(chart: LineChart, entries: List<Entry>, labels: List<String>) {
        if (entries.isEmpty()) {
            return // Or clear chart
        }
        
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
        chart.data = LineData(dataSet)
        chart.invalidate()
    }
    
    private fun updateBarChartWithData(chart: BarChart, entries: List<BarEntry>, label: String, labels: List<String>) {
        val dataSet = BarDataSet(entries, label)
        dataSet.color = Color.parseColor("#E0E0E0") 
        // Highlight logic could go here (e.g. if Sleep < 5 red)
        dataSet.setDrawValues(false)
        chart.data = BarData(dataSet)
        chart.invalidate()
    }

    private fun configureChartAppearance(chart: LineChart) {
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
        chart.axisLeft.granularity = 20f // 0, 20, 40, 60, 80, 100
        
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
        
        val labels = getDynamicDailyLabels()
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.granularity = 1f
        chart.xAxis.setLabelCount(7)
        chart.xAxis.axisMinimum = -0.5f
        chart.xAxis.axisMaximum = 6.5f
    }

    private fun configureBarChart(chart: BarChart) {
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
        chart.axisLeft.axisMaximum = 10f // Fixed Max as requested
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

        val days = getDynamicDailyLabels()
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(days)
        chart.xAxis.textColor = Color.parseColor("#808080")
        chart.xAxis.textSize = 10f
        
        chart.xAxis.granularity = 1f
        chart.xAxis.setLabelCount(7)
        chart.xAxis.axisMinimum = -0.5f
        chart.xAxis.axisMaximum = 6.5f
        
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
