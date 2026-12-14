package tn.rnu.isetr.sahtitn_mobile.models

data class ConversationResponse(
    val id: Long,
    val professionnelNom: String = "",
    val professionnelType: String = "NUTRITIONNISTE",
    val dernierMessage: String? = null,
    val dateDernierMessage: String? = null,
    val nonLus: Int = 0
)
