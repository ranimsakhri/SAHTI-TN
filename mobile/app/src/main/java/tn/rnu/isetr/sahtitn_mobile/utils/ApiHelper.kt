package tn.rnu.isetr.sahtitn_mobile.utils

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.Response

// Erreur levée quand le backend refuse l'accès car l'abonnement Premium est absent/expiré.
class PremiumRequiredException(message: String) : Exception(message)

// Transforme un appel Retrofit en Result<T> avec un message d'erreur lisible.
suspend fun <T> appelerApi(
    messageParDefaut: String,
    appel: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = appel()

        if (response.isSuccessful) {
            val corps = response.body()
            if (corps != null) {
                Result.success(corps)
            } else {
                Result.failure(Exception("Réponse vide du serveur"))
            }
        } else {
            Result.failure(erreurDepuisReponse(response, messageParDefaut))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(Exception("Impossible de contacter le serveur : ${e.message}"))
    }
}

// Variante pour les réponses sans corps (DELETE → 204 No Content).
suspend fun appelerApiSansCorps(
    messageParDefaut: String,
    appel: suspend () -> Response<Unit>
): Result<Unit> {
    return try {
        val response = appel()

        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(erreurDepuisReponse(response, messageParDefaut))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(Exception("Impossible de contacter le serveur : ${e.message}"))
    }
}

private fun erreurDepuisReponse(response: Response<*>, messageParDefaut: String): Exception {
    val brut = response.errorBody()?.string()
    val (code, message) = extraireErreur(brut)
    val texte = message ?: messageParDefaut

    val premiumRequis = code == AccompagnementConstants.CODE_PREMIUM_REQUIS ||
            response.code() == 402

    return if (premiumRequis) PremiumRequiredException(texte) else Exception(texte)
}

// Lit { "code": "...", "message": "..." } renvoyé par Spring Boot.
private fun extraireErreur(brut: String?): Pair<String?, String?> {
    if (brut.isNullOrBlank()) return Pair(null, null)
    return try {
        val json = JsonParser.parseString(brut).asJsonObject
        val code = json.get("code")?.takeIf { !it.isJsonNull }?.asString
        val message = (json.get("message") ?: json.get("error"))
            ?.takeIf { !it.isJsonNull }?.asString
        Pair(code, message)
    } catch (e: Exception) {
        // Réponse non JSON : on affiche le texte brut
        Pair(null, brut)
    }
}
