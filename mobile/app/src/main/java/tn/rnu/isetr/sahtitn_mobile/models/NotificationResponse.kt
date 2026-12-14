package tn.rnu.isetr.sahtitn_mobile.models

// BF21 : notification (abonnement, plan, message, rendez-vous…)
data class NotificationResponse(
    val id: Long,
    val type: String,
    val titre: String,
    val message: String? = null,
    val lue: Boolean = false,
    val dateCreation: String? = null
)
