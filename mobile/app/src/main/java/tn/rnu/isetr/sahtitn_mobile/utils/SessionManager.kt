package tn.rnu.isetr.sahtitn_mobile.utils

import android.content.Context
import android.content.SharedPreferences
import tn.rnu.isetr.sahtitn_mobile.models.AbonnementResponse
import tn.rnu.isetr.sahtitn_mobile.models.AuthResponse
import java.time.LocalDate

class SessionManager(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(
            "sahti_session",
            Context.MODE_PRIVATE
        )

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_ROLE = "role"
        private const val KEY_EMAIL = "email"
        private const val KEY_NOM = "nom"
        private const val KEY_PRENOM = "prenom"

        // Sprint 3 : état Premium mis en cache
        private const val KEY_ABO_STATUT = "abo_statut"
        private const val KEY_ABO_PLAN = "abo_plan"
        private const val KEY_ABO_DATE_FIN = "abo_date_fin"
        private const val KEY_TYPE_ACCOMPAGNEMENT = "type_accompagnement"
    }

    // Sauvegarder la session après une authentification réussie
    fun saveSession(response: AuthResponse) {
        preferences.edit()
            .putString(KEY_TOKEN, response.token)
            .putString(KEY_ROLE, response.role)
            .putString(KEY_EMAIL, response.email)
            .putString(KEY_NOM, response.nom)
            .putString(KEY_PRENOM, response.prenom)
            .apply()
    }

    // Récupérer le token JWT
    fun getToken(): String? {
        return preferences.getString(KEY_TOKEN, null)
    }

    // Vérifier si l'utilisateur est connecté
    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrEmpty()
    }

    // Récupérer le rôle
    fun getRole(): String? {
        return preferences.getString(KEY_ROLE, null)
    }

    // Déconnexion : supprimer les informations de session
    fun clearSession() {
        preferences.edit().clear().apply()
    }

    // ---------- Sprint 3 : abonnement Premium ----------

    // Mémoriser l'état de l'abonnement renvoyé par le backend
    fun saveAbonnement(abonnement: AbonnementResponse) {
        preferences.edit()
            .putString(KEY_ABO_STATUT, abonnement.statut)
            .putString(KEY_ABO_PLAN, abonnement.plan)
            .putString(KEY_ABO_DATE_FIN, abonnement.dateFin)
            .apply()
    }

    fun getAbonnementStatut(): String {
        return preferences.getString(KEY_ABO_STATUT, "AUCUN") ?: "AUCUN"
    }

    fun getAbonnementPlan(): String? {
        return preferences.getString(KEY_ABO_PLAN, null)
    }

    // Premium = abonnement ACTIF et non expiré
    fun isPremium(): Boolean {
        if (getAbonnementStatut() != "ACTIF") return false

        val dateFin = preferences.getString(KEY_ABO_DATE_FIN, null)
        if (dateFin.isNullOrBlank()) return true

        return try {
            !LocalDate.parse(dateFin.take(10)).isBefore(LocalDate.now())
        } catch (e: Exception) {
            true
        }
    }

    // Type d'accompagnement choisi par le client (BF05)
    fun saveTypeAccompagnement(type: String) {
        preferences.edit().putString(KEY_TYPE_ACCOMPAGNEMENT, type).apply()
    }

    fun getTypeAccompagnement(): String? {
        return preferences.getString(KEY_TYPE_ACCOMPAGNEMENT, null)
    }
}
