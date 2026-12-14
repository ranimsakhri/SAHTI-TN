package tn.rnu.isetr.sahtitn_mobile.models

data class ProfessionnelResponse(
    val id: Long,
    val nom: String = "",
    val prenom: String = "",
    val type: String = "NUTRITIONNISTE",       // NUTRITIONNISTE | COACH
    val specialites: String? = null,
    val bio: String? = null,
    val ville: String? = null,
    val tarifConsultation: Double? = null,
    val anneesExperience: Int? = null,
    val noteMoyenne: Double? = null
) {
    val nomComplet: String
        get() = "$prenom $nom".trim()
}
