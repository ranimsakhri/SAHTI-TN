package tn.rnu.isetr.sahtitn_mobile.models

// Historique avancé et progression (Premium) : un enregistrement par jour de la période
data class JourHistorique(
    val date: String = "",                       // yyyy-MM-dd
    val caloriesConsommees: Double = 0.0,
    val caloriesDepensees: Int = 0,
    val bilan: Double = 0.0,
    val nbRepas: Int = 0,
    val nbActivites: Int = 0,
    val minutesActives: Int = 0
) {
    val aDesDonnees: Boolean
        get() = nbRepas > 0 || nbActivites > 0
}

data class HistoriqueResponse(
    val dateDebut: String = "",
    val dateFin: String = "",
    val nbJours: Int = 0,
    val joursAvecDonnees: Int = 0,
    val moyenneCaloriesConsommees: Double = 0.0,   // par jour avec repas saisis
    val moyenneCaloriesDepensees: Double = 0.0,    // par jour avec activité
    val moyenneBilan: Double = 0.0,
    val totalRepas: Int = 0,
    val totalActivites: Int = 0,
    val totalMinutesActives: Int = 0,
    val totalCaloriesDepensees: Double = 0.0,
    val poids: Double? = null,
    val objectif: String? = null,
    val jours: List<JourHistorique> = emptyList()
)
