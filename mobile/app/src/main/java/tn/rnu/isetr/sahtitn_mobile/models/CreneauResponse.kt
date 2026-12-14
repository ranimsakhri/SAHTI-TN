package tn.rnu.isetr.sahtitn_mobile.models

data class CreneauResponse(
    val id: Long,
    val date: String = "",                     // yyyy-MM-dd
    val heureDebut: String = "",               // HH:mm
    val heureFin: String = "",
    val disponible: Boolean = true
)
