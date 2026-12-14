package tn.rnu.isetr.sahtitn_mobile.models

data class MessageResponse(
    val id: Long,
    val contenu: String = "",
    val expediteurRole: String = "CLIENT",     // CLIENT | NUTRITIONNISTE | COACH
    val dateEnvoi: String? = null,
    val lu: Boolean = false
) {
    val estEnvoyeParClient: Boolean
        get() = expediteurRole == "CLIENT"
}
