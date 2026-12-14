package tn.rnu.isetr.sahtitn_mobile.models

data class SouscriptionResponse(
    val abonnement: AbonnementResponse? = null,
    val paiement: PaiementResponse? = null,
    val message: String? = null
)
