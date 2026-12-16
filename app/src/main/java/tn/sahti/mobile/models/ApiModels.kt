package tn.sahti.mobile.models

data class AuthRequest(val email: String, val password: String)
data class ForgotPasswordRequest(val email: String)
data class ResetPasswordRequest(val token: String, val newPassword: String)
data class RegisterRequest(val nom: String, val prenom: String, val email: String, val password: String, val confirmPassword: String)
data class AuthResponse(val token: String, val role: String, val nom: String, val prenom: String, val email: String, val id: Long = 0)
data class ProfileRequest(val gender: String, val birthDate: String, val heightCm: Double, val weightKg: Double, val goal: String, val activityLevel: String, val dietaryPreferences: String, val allergies: String)
data class ProfileResponse(val email: String, val firstName: String, val lastName: String, val roles: List<String>, val gender: String?, val birthDate: String?, val heightCm: Double?, val weightKg: Double?, val goal: String?, val activityLevel: String?, val dietaryPreferences: String?, val allergies: String?)
data class Food(val id: Long, val name: String, val category: String, val origin: String, val serving: String, val caloriesPer100g: Double, val proteinPer100g: Double?, val carbohydratesPer100g: Double?, val fatPer100g: Double?)
data class MealRequest(
    val foodId: Long? = null,
    val type: String,
    val date: String,
    val quantityGrams: Double,
    val customFoodName: String? = null,
    val customCaloriesPer100g: Double? = null,
)
data class MealAiEstimate(
    val name: String,
    val quantityGrams: Double,
    val caloriesPer100g: Double,
    val estimatedCalories: Int,
    val confidence: Double,
    val note: String,
)
data class MealEntry(val id: Long, val foodId: Long, val foodName: String, val type: String, val date: String, val quantityGrams: Double, val caloriesEstimated: Double)
data class ActivityRequest(val type: String, val date: String, val durationMinutes: Int, val intensity: String, val notes: String)
data class ActivityEntry(val id: Long, val type: String, val date: String, val durationMinutes: Int, val intensity: String, val notes: String?)
data class DailyProgress(val date: String, val caloriesEstimated: Double, val mealEntries: Int, val activeMinutes: Int, val activities: Int)
data class CoachingRequestDto(val id: Long, val type: String, val message: String?, val status: String, val professionalId: Long?, val professionalName: String?, val consentGiven: Boolean, val createdAt: String)
data class CoachingItem(val type: String, val message: String, val consentGiven: Boolean)
data class CoachingBatch(val requests: List<CoachingItem>)
data class ConsentRequest(val consentGiven: Boolean)
data class SubscriptionDto(val id: Long, val service: String, val period: String, val status: String, val startDate: String, val endDate: String)
data class CheckoutRequest(val service: String, val professionalId: Long? = null, val period: String, val acceptedTerms: Boolean)
data class CheckoutResponse(val paymentReference: String, val service: String, val period: String, val amountTnd: Int)
data class PaymentStatus(val status: String)
data class PlanDto(val id: Long, val type: String, val title: String, val details: String, val startsOn: String, val endsOn: String)
data class AppointmentDto(val id: Long, val professionalId: Long, val professionalName: String, val startsAt: String, val status: String, val mode: String, val note: String?)
data class AppointmentRequest(val professionalId: Long, val startsAt: String, val mode: String, val note: String?)
data class AvailabilitySlot(val weekday: Int, val startsAt: String, val endsAt: String)
data class MessageDto(val id: Long, val senderId: Long, val receiverId: Long, val content: String, val sentAt: String)
data class MessageRequest(val receiverId: Long, val content: String)
data class ReportDto(val id: Long, val category: String, val details: String, val status: String, val createdAt: String, val reportedUserId: Long?)
data class ReportRequest(val category: String, val reportedUserId: Long?, val details: String)
data class NotificationDto(val id: Long, val title: String, val body: String, val read: Boolean, val createdAt: String)
data class CreateRecipeDto(val id: Long, val name: String, val category: String, val description: String, val ingredients: String, val instructions: String?, val prepMinutes: Int, val imageUrl: String?)

data class RecipeCardModel(val id: Long, val name: String, val category: String, val description: String, val ingredients: String, val instructions: String?, val prepMinutes: Int, val imageUrl: String?, val caloriesPerPortion: Int? = null)
