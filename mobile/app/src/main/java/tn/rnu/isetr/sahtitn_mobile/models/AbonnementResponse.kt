package tn.rnu.isetr.sahtitn_mobile.models

data class AbonnementResponse(
    val id: Long? = null,
    val plan: String? = null,                  // MENSUEL | ANNUEL
    val statut: String = "AUCUN",              // AUCUN | ACTIF | EXPIRE | ANNULE
    val typeAccompagnement: String? = null,    // NUTRITIONNISTE | COACH
    val montant: Double? = null,
    val devise: String? = "TND",
    val dateDebut: String? = null,
    val dateFin: String? = null,
    val renouvellementAuto: Boolean = false
) {
    val estActif: Boolean
        get() = statut == "ACTIF"
}
