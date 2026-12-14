package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.CreateMealLogRequest
import tn.rnu.isetr.sahtitn_mobile.models.MealLogResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApiSansCorps

class MealRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    suspend fun repasDuJour(date: String?): Result<List<MealLogResponse>> =
        appelerApi("Impossible de charger les repas") {
            RetrofitClient.mealApi.recupererRepas(date)
        }

    suspend fun ajouter(request: CreateMealLogRequest): Result<MealLogResponse> =
        appelerApi("Impossible d'enregistrer le repas") {
            RetrofitClient.mealApi.ajouterRepas(request)
        }

    suspend fun supprimer(id: Long): Result<Unit> =
        appelerApiSansCorps("Impossible de supprimer le repas") {
            RetrofitClient.mealApi.supprimerRepas(id)
        }


    suspend fun modifier(id: Long, request: CreateMealLogRequest): Result<MealLogResponse> {
        return try {
            val repasModifie = RetrofitClient.mealApi.modifierRepas(id, request)
            Result.success(repasModifie)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}
