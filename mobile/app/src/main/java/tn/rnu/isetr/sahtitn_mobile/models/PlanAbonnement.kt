package tn.rnu.isetr.sahtitn_mobile.models

data class PlanAbonnement(
    val code: String,                          // MENSUEL | ANNUEL
    val libelle: String,
    val prix: Double,
    val periode: String,
    val description: String
)

// Offres Premium proposées dans l'application (le backend valide le montant réel).
val PLANS_DISPONIBLES = listOf(
    PlanAbonnement(
        code = "MENSUEL",
        libelle = "Premium Mensuel",
        prix = 29.0,
        periode = "par mois",
        description = "Sans engagement, annulable à tout moment."
    ),
    PlanAbonnement(
        code = "ANNUEL",
        libelle = "Premium Annuel",
        prix = 290.0,
        periode = "par an",
        description = "2 mois offerts par rapport au mensuel."
    )
)
