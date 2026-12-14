package tn.rnu.isetr.sahtitn_mobile.models

data class SouscriptionRequest(
    val plan: String,                          // MENSUEL | ANNUEL
    val typeAccompagnement: String? = null,    // NUTRITIONNISTE | COACH
    // Paiement SIMULÉ : aucune donnée bancaire n'est envoyée.
    // Ce champ permet uniquement de démontrer le cas "paiement refusé".
    val simulerEchec: Boolean = false
)
