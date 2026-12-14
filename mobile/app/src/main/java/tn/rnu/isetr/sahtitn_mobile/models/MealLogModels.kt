package tn.rnu.isetr.sahtitn_mobile.models

// Un ingrédient envoyé au backend : aliment de la base + quantité en grammes
data class MealItemRequest(
    val foodId: Long,
    val quantityGrams: Double
)

// Un repas = un plat composé d'ingrédients (les calories sont recalculées par le backend)
data class CreateMealLogRequest(
    val name: String,
    val type: String,          // PETIT_DEJEUNER | DEJEUNER | DINER | COLLATION
    val date: String,          // yyyy-MM-dd (obligatoirement aujourd'hui)
    val source: String,        // MANUAL | IA
    val analysisId: Long? = null,
    val items: List<MealItemRequest>
)

data class MealItemResponse(
    val foodId: Long,
    val foodName: String,
    val quantityGrams: Double,
    val calories: Double
)

data class MealLogResponse(
    val id: Long,
    val name: String,
    val type: String,
    val date: String,
    val source: String,
    val totalCalories: Double,
    val editable: Boolean? = null,
    val items: List<MealItemResponse> = emptyList()
)
