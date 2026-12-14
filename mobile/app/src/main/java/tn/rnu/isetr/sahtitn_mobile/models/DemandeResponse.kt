package tn.rnu.isetr.sahtitn_mobile.models

data class DemandeResponse(
    val id: Long,
    val professionnelId: Long? = null,
    val professionnelNom: String = "",
    val professionnelType: String = "NUTRITIONNISTE",
    val objectif: String? = null,
    val message: String? = null,
    val statut: String = "EN_ATTENTE",         // EN_ATTENTE | ACCEPTEE | REFUSEE | ANNULEE
    val reponse: String? = null,               // motif / message du professionnel
    val dateCreation: String? = null,
    val conversationId: Long? = null           // renseigné quand la demande est acceptée
)
