package tn.rnu.isetr.sahtitn_mobile.models

data class PaiementResponse(
    val id: Long? = null,
    val montant: Double = 0.0,
    val devise: String? = "TND",
    val statut: String = "EN_ATTENTE",         // REUSSI | ECHOUE | EN_ATTENTE
    val methode: String? = "SIMULE",
    val reference: String? = null,
    val plan: String? = null,
    val datePaiement: String? = null
)
