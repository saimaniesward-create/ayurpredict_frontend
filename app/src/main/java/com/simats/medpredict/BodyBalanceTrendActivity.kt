package com.simats.medpredict

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class BodyBalanceTrendActivity : AppCompatActivity() {

    private lateinit var tvScore: TextView
    private lateinit var tvTrend: TextView
    private lateinit var tvInsights: TextView
    private lateinit var tvPrediction: TextView
    private lateinit var chart: LineChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_body_balance_trend)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        tvScore = findViewById(R.id.tvBodyBalanceScoreValue)
        tvTrend = findViewById(R.id.tvBodyBalanceTrend)
        tvInsights = findViewById(R.id.tvBodyBalanceInsights)
        tvPrediction = findViewById(R.id.tvPrediction)
        chart = findViewById(R.id.chartBodyBalance)

        btnBack.setOnClickListener { finish() }

        fetchTrendData()
    }

    private fun fetchTrendData() {
        val userId = getSharedPreferences("medpredict_prefs", MODE_PRIVATE).getInt("user_id", -1)
        if (userId == -1) return

        RetrofitClient.instance.getBodyBalanceTrend(userId).enqueue(object : Callback<BodyBalanceTrendResponse> {
            override fun onResponse(call: Call<BodyBalanceTrendResponse>, response: Response<BodyBalanceTrendResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.status == "success" && res.history != null) {
                        updateUI(res.history, res.insight, res.trend_text)
                    } else {
                        Toast.makeText(this@BodyBalanceTrendActivity, "No data available", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<BodyBalanceTrendResponse>, t: Throwable) {
                Toast.makeText(this@BodyBalanceTrendActivity, "Connection error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(history: List<BodyBalanceHistoryItem>?, insight: String?, trendText: String?) {
        val tvTrend = findViewById<TextView>(R.id.tvBodyBalanceTrend)
        val tvPrediction = findViewById<TextView>(com.simats.medpredict.R.id.tvPrediction)

        if (history == null || history.isEmpty()) {
            tvScore.text = "N/A"
            tvScore.setTextColor(Color.GRAY)
            tvTrend.visibility = View.GONE
            tvInsights.text = "No insights available yet."
            tvPrediction.text = "Not enough data for prediction."
            setupChart(emptyList())
            return
        }

        // 1. Update Score (Latest non-zero)
        val sortedHistory = history.sortedBy { it.checkin_date }
        val latestValid = sortedHistory.lastOrNull { it.body_balance_score > 0 } ?: sortedHistory.lastOrNull()
        
        if (latestValid == null || latestValid.body_balance_score == 0) {
             tvScore.text = "N/A"
             tvScore.setTextColor(Color.GRAY)
        } else {
            val score = latestValid.body_balance_score
            tvScore.text = "$score"
            
            val color = when {
                score in 31..70 -> Color.parseColor("#1DE05A") // Green (Balanced)
                score > 70 -> Color.parseColor("#FF5252") // Red (Aggravated)
                score <= 30 -> Color.parseColor("#FF9800") // Orange/Red (Depleted)
                else -> Color.GRAY
            }
            tvScore.setTextColor(color)
        }

        // 2. Update Trend (From Server)
        if (!trendText.isNullOrEmpty()) {
            tvTrend.text = trendText
            if (trendText.contains("+")) {
               tvTrend.setTextColor(Color.parseColor("#4CAF50"))
            } else if (trendText.contains("-")) {
               tvTrend.setTextColor(Color.parseColor("#FF5252"))
            } else {
               tvTrend.setTextColor(Color.GRAY)
            }
            tvTrend.visibility = View.VISIBLE
        } else {
            tvTrend.visibility = View.GONE
        }
        
        // 3. Insight
        if (!insight.isNullOrEmpty()) {
            tvInsights.text = insight
        }
        
        // 4. Prediction Logic (Local approximation for display text only)
        // Since we are showing History graph, we can keep the text generic or based on last 2 points
        val validScores = history.filter { it.body_balance_score > 0 }
        if (validScores.size >= 2) {
            val last = validScores.last().body_balance_score
            val prev = validScores[validScores.size - 2].body_balance_score
            val diff = last - prev
            val direction = if (diff > 0) "improving" else if (diff < 0) "declining" else "stable"
            tvPrediction.text = "Based on your recent trend, your balance is $direction."
        } else {
            tvPrediction.text = "Track more days to see your balance prediction."
        }

        // Use sorted history for the chart
        setupChart(history.sortedBy { it.checkin_date }.takeLast(7))
    }

    private fun setupChart(history: List<BodyBalanceHistoryItem>) {
        val entries = ArrayList<Entry>()
        val dayLabels = getDynamicDailyLabels()
        val dayDates = getLast7DaysDates() // yyyy-MM-dd

        // Map history data to the 7-day window
        for (item in history) {
            val index = dayDates.indexOf(item.checkin_date)
            if (index != -1) {
                 if (item.body_balance_score > 0) {
                     entries.add(Entry(index.toFloat(), item.body_balance_score.toFloat()))
                 }
            }
        }
        
        // Sort entries by X index
        entries.sortBy { it.x }

        val dataSet = LineDataSet(entries, "History")
        dataSet.color = Color.parseColor("#4CAF50")
        dataSet.lineWidth = 3f
        dataSet.setCircleColor(Color.parseColor("#4CAF50"))
        dataSet.circleRadius = 5f
        dataSet.setDrawValues(false)
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#4CAF50")
        dataSet.fillAlpha = 50

        chart.data = LineData(dataSet)
        
        val xAxis = chart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.textColor = Color.parseColor("#666666")
        xAxis.textSize = 10f
        
        xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(dayLabels)
        xAxis.granularity = 1f
        xAxis.setLabelCount(7)
        xAxis.axisMinimum = -0.5f 
        xAxis.axisMaximum = 6.5f

        chart.axisRight.isEnabled = false
        val yAxis = chart.axisLeft
        yAxis.axisMinimum = 0f
        yAxis.axisMaximum = 100f
        yAxis.setDrawGridLines(true)

        // Enable Touch & Highlight
        chart.setTouchEnabled(true)
        chart.isHighlightPerTapEnabled = true
        chart.isHighlightPerDragEnabled = true
        
        // Set Marker
        val marker = CustomMarkerView(this, R.layout.custom_marker_view)
        marker.chartView = chart
        chart.marker = marker

        chart.description.isEnabled = false
        chart.legend.isEnabled = false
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
