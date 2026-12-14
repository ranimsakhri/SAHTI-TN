package tn.rnu.isetr.sahtitn_mobile.models

data class RendezVousResponse(
    val id: Long,
    val professionnelId: Long? = null,
    val professionnelNom: String = "",
    val professionnelType: String = "NUTRITIONNISTE",
    val date: String = "",
    val heureDebut: String = "",
    val heureFin: String = "",
    val statut: String = "EN_ATTENTE",        // EN_ATTENTE | CONFIRME | ANNULE | TERMINE
    val motif: String? = null
)
