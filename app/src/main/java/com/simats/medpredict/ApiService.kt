package com.simats.medpredict

import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.Part
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody

import retrofit2.http.Body

interface ApiService {

    @FormUrlEncoded
    @POST("login.php")
    fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<LoginResponse>

    @FormUrlEncoded
    @POST("signup.php")
    fun signup(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("phone") phone: String
    ): Call<SignupResponse>

    @FormUrlEncoded
    @POST("resend_otp.php")
    fun resendOtp(
        @Field("email") email: String
    ): Call<ResendOtpResponse>

    @FormUrlEncoded
    @POST("verify_account.php")
    fun verifyOtp(
        @Field("email") email: String,
        @Field("otp") otp: String
    ): Call<VerifyOtpResponse>

    @GET("get_profile.php")
    fun getProfile(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<ProfileResponse>

    @Multipart
    @POST("update_profile.php")
    fun updateProfile(
        @Part("user_id") userId: RequestBody,
        @Part("full_name") name: RequestBody,
        @Part("email") email: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("dob") dob: RequestBody,
        @Part("country") country: RequestBody,
        @Part profile_photo: MultipartBody.Part?
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("forgot_password.php")
    fun forgotPassword(
        @Field("email") email: String
    ): Call<ForgotPasswordResponse>

    @FormUrlEncoded
    @POST("verify_otp.php")
    fun verifyResetOtp(
        @Field("email") email: String,
        @Field("otp") otp: String
    ): Call<VerifyOtpResponse> // Reusing VerifyOtpResponse as structure is similar

    @FormUrlEncoded
    @POST("reset_password.php")
    fun resetPassword(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<ResetPasswordResponse>

    @POST("save_daily_checkin.php")
    fun submitDailyCheckin(
        @Body request: DailyCheckinRequest
    ): Call<DailyCheckinResponse>

    @GET("get_daily_score.php")
    fun getDailyScore(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<GetDailyScoreResponse>

    @GET("get_vata_history.php")
    fun getVataTrend(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<VataTrendResponse>

    @GET("get_pitta_history.php")
    fun getPittaTrend(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<PittaTrendResponse>

    @GET("get_kapha_history.php")
    fun getKaphaTrend(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<KaphaTrendResponse>

    @GET("get_body_balance_history.php")
    fun getBodyBalanceTrend(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<BodyBalanceTrendResponse>

    @POST("save_body_balance.php")
    fun saveBodyBalance(
        @retrofit2.http.Body request: BodyBalanceRequest
    ): Call<BodyBalanceResponse>

    @GET("get_daily_insights.php")
    fun getDailyInsights(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<DailyInsightsResponse>

    @GET("get_weekly_insights.php")
    fun getWeeklyInsights(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<WeeklyInsightsResponse>

    @GET("get_prediction.php")
    fun getPrediction(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<PredictionResponse>

    @GET("get_recommendations.php")
    fun getRecommendations(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<GuidanceResponse>

    @GET("get_consistency.php")
    fun getConsistency(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<ConsistencyResponse>

    @GET("get_daily_summary.php")
    fun getDailySummary(
        @retrofit2.http.Query("user_id") userId: Int,
        @retrofit2.http.Query("date") date: String
    ): Call<DailySummaryResponse>

    @GET("get_notifications.php")
    fun getNotifications(
        @retrofit2.http.Query("user_id") userId: Int
    ): Call<NotificationResponse>

    @FormUrlEncoded
    @POST("chat_bot.php")
    fun getChatReply(
        @Field("message") message: String
    ): Call<ChatResponse>
}
