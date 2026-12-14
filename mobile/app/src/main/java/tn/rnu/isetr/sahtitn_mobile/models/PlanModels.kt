package tn.rnu.isetr.sahtitn_mobile.models

data class PlanLigne(
    val jour: String? = null,
    val titre: String? = null,
    val detail: String? = null
)

// Plan alimentaire (nutritionniste, BF19) ou programme sportif (coach, BF20)
data class PlanResponse(
    val id: Long,
    val type: String,                       // NUTRITION | SPORT
    val titre: String,
    val auteurNom: String? = null,
    val conseils: String? = null,
    val dateDebut: String? = null,
    val dateFin: String? = null,
    val lignes: List<PlanLigne> = emptyList(),
    val dateCreation: String? = null
)
