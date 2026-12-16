package tn.sahti.mobile.repositories

import android.content.Context
import tn.sahti.mobile.api.ApiFactory
import tn.sahti.mobile.api.SahtiApi
import tn.sahti.mobile.database.SessionStore
import tn.sahti.mobile.database.ClientProfileExtrasStore
import tn.sahti.mobile.models.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Single data boundary for the SAHTI REST API and the persisted client session. */
class SahtiRepository(context: Context) {
    private val appContext = context.applicationContext
    private val sessionStore = SessionStore(appContext)
    private val profileExtrasStore = ClientProfileExtrasStore(appContext)
    val api: SahtiApi = ApiFactory.create(appContext, sessionStore)

    fun savedToken(): String? = sessionStore.token()
    fun saveSession(auth: AuthResponse) = sessionStore.saveToken(auth.token)
    fun clearSession() = sessionStore.clear()
    fun profileExtras(email: String) = profileExtrasStore.read(email)
    fun saveProfileExtras(email: String, extras: ClientProfileExtras) = profileExtrasStore.save(email, extras)

    suspend fun login(email: String, password: String) = api.login(AuthRequest(normalizeEmail(email), password))
    suspend fun register(lastName: String, firstName: String, email: String, password: String, confirmation: String): AuthResponse {
        require(password.length >= 8 && password.any(Char::isLetter) && password.any(Char::isDigit)) {
            "Le mot de passe doit contenir au moins 8 caractères, avec des lettres et des chiffres."
        }
        require(password == confirmation) { "Les mots de passe ne correspondent pas." }
        return api.register(RegisterRequest(lastName.trim(), firstName.trim(), normalizeEmail(email), password, confirmation))
    }

    suspend fun sendResetCode(email: String) = api.forgotPassword(ForgotPasswordRequest(normalizeEmail(email)))
    suspend fun resetPassword(token: String, newPassword: String) {
        require(newPassword.length >= 8 && newPassword.any(Char::isLetter) && newPassword.any(Char::isDigit)) {
            "Le mot de passe doit contenir au moins 8 caractères, avec des lettres et des chiffres."
        }
        api.resetPassword(ResetPasswordRequest(token.trim(), newPassword))
    }

    suspend fun estimateMeal(imageJpeg: ByteArray): MealAiEstimate {
        val body = imageJpeg.toRequestBody("image/jpeg".toMediaType())
        return api.estimateMeal(MultipartBody.Part.createFormData("image", "repas.jpg", body))
    }

    private fun normalizeEmail(value: String): String = value.trim().let { if ('@' in it) it else "$it@gmail.com" }
}
