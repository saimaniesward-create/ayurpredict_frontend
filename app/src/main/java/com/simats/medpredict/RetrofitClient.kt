package com.simats.medpredict

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import java.util.Collections

object RetrofitClient {
    // IP Address from ipconfig
    private const val BASE_URL = "http://172.17.22.223/ayurpredict/"

    // Custom CookieJar to hold PHP Session ID in memory
    private val cookieJar = object : CookieJar {
        private val cookieStore = HashMap<String, List<Cookie>>()

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            cookieStore[url.host] = cookies
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val cookies = cookieStore[url.host]
            return cookies ?: ArrayList()
        }
    }

    private val client = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .addInterceptor(okhttp3.logging.HttpLoggingInterceptor().apply {
            level = okhttp3.logging.HttpLoggingInterceptor.Level.BODY
        })
        .build()

    val instance: ApiService by lazy {
        val gson = com.google.gson.GsonBuilder()
            .setLenient()
            .create()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        retrofit.create(ApiService::class.java)
    }
}



data class LoginResponse(
    val status: String,
    val message: String,
    val api_token: String? = null,
    val user_id: Int? = null, // Fallback if user object is missing
    val user: User?
)

data class SignupResponse(
    val status: String, // "success" or "error"
    val message: String,
    val field: String? = null, // "email", "password", etc.
    val next: String? = null   // "verify_otp"
)

data class User(
    val id: Int,
    @com.google.gson.annotations.SerializedName(value = "full_name", alternate = ["name"])
    val name: String,
    val email: String,
    val phone: String? = null,
    val gender: String? = null,
    val dob: String? = null,
    val country: String? = null,
    val profile_photo: String? = null,
    val api_token: String? = null
)

data class ResendOtpResponse(
    val status: String,
    val message: String
)

data class VerifyOtpResponse(
    val status: String,
    val message: String,
    val field: String? = null
)

data class ProfileResponse(
    val status: String,
    val message: String? = null,
    val user: User? // Reusing the User class, but be careful about fields
)

data class ForgotPasswordResponse(
    val status: String,
    val message: String,
    val field: String? = null
)

data class ResetPasswordResponse(
    val status: String,
    val message: String,
    val field: String? = null
)

data class DailyCheckinRequest(
    val user_id: Int,
    val sleep_hours: Int,
    val sleep_quality: String,
    val stress_level: String,
    val morning_energy: String,
    val evening_energy: String,
    val body_dryness: Int,
    val body_heat: Int,
    val body_heaviness: Int,
    val cold_body: Int,
    val sweet_craving: Int,
    val spicy_craving: Int,
    val elimination: String,
    val hydration_level: Int,
    val mood: String,
    val physical_activity: String,
    val digestion: String,
    val appetite: String
)

data class DailyCheckinResponse(
    val status: String,
    val message: String,
    val scores: Map<String, Int>?,
    val dominant: String?,
    val body_balance_score: Int?
)

data class GetDailyScoreResponse(
    val status: String,
    val message: String? = null,
    val scores: Map<String, Int>?,
    val dominant: String?,
    val body_balance_score: Int?
)

data class VataTrendResponse(
    val status: String,
    val history: List<VataHistoryItem>?,
    val insight: String?,
    val trend_text: String? = null
)

data class VataHistoryItem(
    val checkin_date: String,
    val vata_score: Int
)

data class PittaTrendResponse(
    val status: String,
    val history: List<PittaHistoryItem>?,
    val insight: String?,
    val trend_text: String? = null
)

data class PittaHistoryItem(
    val checkin_date: String,
    val pitta_score: Int
)

data class KaphaTrendResponse(
    val status: String,
    val history: List<KaphaHistoryItem>?,
    val insight: String?,
    val trend_text: String? = null
)

data class KaphaHistoryItem(
    val checkin_date: String,
    val kapha_score: Int
)

data class BodyBalanceTrendResponse(
    val status: String,
    val history: List<BodyBalanceHistoryItem>?,
    val insight: String?,
    val trend_text: String? = null,
    val forecast: List<BodyBalanceForecastItem>? = null,
    val forecast_status: String? = null,
    val forecast_trend_text: String? = null
)

data class BodyBalanceHistoryItem(
    val checkin_date: String,
    val body_balance_score: Int
)

data class BodyBalanceForecastItem(
    val day_label: String,
    val score: Int
)

data class BodyBalanceRequest(
    val user_id: Int,
    val vata: Int,
    val pitta: Int,
    val kapha: Int
)

data class BodyBalanceResponse(
    val status: String,
    val message: String,
    val body_balance_score: Int?
)

data class DailyInsightsResponse(
    val status: String,
    val data: List<DailyInsightItem>
)

data class DailyInsightItem(
    val date: String,
    val sleep_hours: Float,
    val hydration_liters: Float,
    val stress_level: Int,
    val dosha_score: Int,
    val sleep_trend: String? = null,
    val hydration_trend: String? = null,
    val stress_trend: String? = null,
    val dosha_trend: String? = null
)

data class WeeklyInsightsResponse(
    val status: String,
    val data: List<WeeklyInsightItem>
)

data class WeeklyInsightItem(
    val week_index: Int,
    val avg_sleep: Float,
    val avg_hydration: Float,
    val avg_stress: Float,
    val avg_dosha: Int,
    val sleep_trend: String? = null,
    val hydration_trend: String? = null,
    val stress_trend: String? = null,
    val dosha_trend: String? = null
)


data class GuidanceResponse(
    val status: String,
    val dominant_dosha: String,
    val recommendations: Map<String, DoshaRecommendation>
)

data class ConsistencyResponse(
    val status: String,
    val current_streak: Int,
    val next_goal: Int,
    val badges: List<Badge>
)

data class Badge(
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val milestone: Int
)

data class DoshaRecommendation(
    val food: List<String>?,
    val yoga: List<String>?,
    val lifestyle: List<String>?,
    val herbs: List<Herb>?
)

data class Herb(
    val name: String,
    val description: String?,
    val image: String?,
    val match_reason: String?,
    val benefits: String?,
    val usage_dosage: String?,
    val usage_preparation: String?,
    val usage_time: String?,
    val precautions: String?
)

data class PredictionResponse(
    val status: String,
    val forecast: List<BodyBalanceForecastItem>?,
    val forecast_status: String?,
    val forecast_trend_text: String?
)

data class DailySummaryResponse(
    val status: String,
    val data: DailySummaryData?
)

data class DailySummaryData(
    val sleep_hours: String?,
    val sleep_quality: String?,
    val stress_level: String?,
    val morning_energy: String?,
    val evening_energy: String?,
    val body_dryness: String?,
    val body_heat: String?,
    val body_heaviness: String?,
    val cold_body: String?,
    val sweet_craving: String?,
    val spicy_craving: String?,
    val elimination: String?,
    val hydration_level: String?,
    val mood: String?,
    val physical_activity: String?,
    val digestion: String?,
    val appetite: String?
)

data class NotificationResponse(
    val status: String,
    val data: List<NotificationItem>?
)

data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String?,
    val type: String?,
    val timestamp: String
)

data class ChatResponse(
    val reply: String
)
