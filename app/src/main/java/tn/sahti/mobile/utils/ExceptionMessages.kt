package tn.sahti.mobile.utils

import retrofit2.HttpException

internal fun Exception.userMessage(): String {
    if (this is HttpException) {
        val body = runCatching { response()?.errorBody()?.string() }.getOrNull().orEmpty()
        val serverMessage = Regex("\"(?:message|detail)\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.getOrNull(1)
        if (!serverMessage.isNullOrBlank()) return serverMessage.replace("\\\"", "\"")
        return when (code()) {
            401 -> "E-mail ou mot de passe incorrect, ou session expirée."
            403 -> "Accès refusé. Vérifiez le rôle et les autorisations de ce compte."
            400 -> "Certaines informations sont invalides. Vérifiez les champs."
            409 -> "Cette demande ne peut pas être traitée dans son état actuel. Actualisez puis réessayez."
            503 -> "Le service est temporairement indisponible. Vérifiez la configuration du backend."
            else -> "Le serveur a répondu avec une erreur (${code()})."
        }
    }
    return if (this is IllegalArgumentException) message ?: "Vérifiez les informations saisies."
    else "Serveur injoignable. Vérifiez le backend et la connexion de l’émulateur."
}
