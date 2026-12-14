package tn.rnu.isetr.sahtitn_mobile.models

data class ActiviteRequest(
    val type: String,
    val duree: Int,
    val caloriesDepensees: Int,
    val date: String? = null      // yyyy-MM-dd : doit être aujourd'hui
)
