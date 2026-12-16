package tn.sahti.mobile.api

import android.content.Context
import tn.sahti.mobile.BuildConfig
import tn.sahti.mobile.database.SessionStore
import tn.sahti.mobile.models.*
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Multipart
import retrofit2.http.Part
import okhttp3.MultipartBody
interface SahtiApi {
    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Map<String, String>

    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Map<String, String>
    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("api/profile")
    suspend fun getProfile(): ProfileResponse

    @PUT("api/profile")
    suspend fun saveProfile(@Body request: ProfileRequest): ProfileResponse

    @GET("api/foods")
    suspend fun foods(@Query("q") query: String? = null): List<Food>

    @GET("api/meals")
    suspend fun meals(@Query("date") date: String): List<MealEntry>

    @POST("api/meals")
    suspend fun addMeal(@Body request: MealRequest): MealEntry

    @DELETE("api/meals/{id}")
    suspend fun deleteMeal(@Path("id") id: Long)

    @GET("api/activities")
    suspend fun activities(@Query("date") date: String): List<ActivityEntry>

    @POST("api/activities")
    suspend fun addActivity(@Body request: ActivityRequest): ActivityEntry

    @DELETE("api/activities/{id}")
    suspend fun deleteActivity(@Path("id") id: Long)

    @GET("api/progress")
    suspend fun progress(@Query("date") date: String): DailyProgress

    @GET("api/coaching-requests/mine") suspend fun myRequests(): List<CoachingRequestDto>
    @POST("api/coaching-requests/batch") suspend fun createRequests(@Body request: CoachingBatch): List<CoachingRequestDto>
    @PATCH("api/coaching-requests/{id}/consent") suspend fun updateConsent(@Path("id") id: Long, @Body request: ConsentRequest): CoachingRequestDto
    @GET("api/subscriptions/me") suspend fun subscriptions(): List<SubscriptionDto>
    @POST("api/payments/checkout") suspend fun checkout(@Body request: CheckoutRequest): CheckoutResponse
    @POST("api/payments/{reference}/verify") suspend fun verifyPayment(@Path("reference") reference: String): PaymentStatus
    @GET("api/plans") suspend fun plans(): List<PlanDto>
    @GET("api/appointments") suspend fun appointments(): List<AppointmentDto>
    @GET("api/professionals/{professionalId}/availability") suspend fun availability(@Path("professionalId") id: Long): List<AvailabilitySlot>
    @POST("api/appointments") suspend fun bookAppointment(@Body request: AppointmentRequest): AppointmentDto
    @GET("api/messages") suspend fun messages(@Query("withUserId") userId: Long): List<MessageDto>
    @POST("api/messages") suspend fun sendMessage(@Body request: MessageRequest): MessageDto
    @GET("api/reports/me") suspend fun reports(): List<ReportDto>
    @POST("api/reports") suspend fun submitReport(@Body request: ReportRequest): ReportDto
    @GET("api/notifications") suspend fun notifications(): List<NotificationDto>
    @PATCH("api/notifications/{id}/read") suspend fun markNotificationRead(@Path("id") id: Long): retrofit2.Response<Unit>
    @GET("api/recipes") suspend fun recipes(): List<CreateRecipeDto>

    @Multipart
    @POST("api/ai/estimate-meal")
    suspend fun estimateMeal(@Part image: MultipartBody.Part): MealAiEstimate
}

object ApiFactory {
    fun create(context: Context, sessionStore: SessionStore): SahtiApi {
        val appContext = context.applicationContext
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = sessionStore.token()
                val request = chain.request().newBuilder()
                    .apply { if (!token.isNullOrBlank()) header("Authorization", "Bearer $token") }
                    .build()
                chain.proceed(request)
            }
            .build()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SahtiApi::class.java)
    }
}

