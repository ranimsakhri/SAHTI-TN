package tn.rnu.isetr.sahtitn_mobile.models

// Ingrédient estimé par l'IA (toujours rattaché à un aliment de la base SAHTI)
data class AiDetectedItem(
    val foodId: Long,
    val foodName: String,
    val quantityGrams: Double,
    val calories: Double,
    val confidence: Double
)

// Résultat de POST api/ai/analyze-food : c'est une ESTIMATION, à valider/corriger par l'utilisateur
data class AiAnalysisResponse(
    val analysisId: Long? = null,
    val mode: String? = null,               // IA | DEMO
    val dishName: String? = null,
    val items: List<AiDetectedItem> = emptyList(),
    val totalCalories: Double = 0.0,
    val confidence: Double = 0.0,
    val unrecognized: List<String> = emptyList(),
    val disclaimer: String? = null
)

// BF26 : proposition indicative de plan nutritionnel
data class AiPlanMeal(
    val type: String,
    val description: String,
    val calories: Int
)

data class AiPlanProposal(
    val caloriesCibles: Int,
    val source: String? = null,             // IA | REGLES
    val repas: List<AiPlanMeal> = emptyList(),
    val conseils: List<String> = emptyList(),
    val validationRecommandee: Boolean = true,
    val avertissement: String? = null
)
