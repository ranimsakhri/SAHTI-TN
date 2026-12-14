package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.FoodDto
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class FoodRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    // Tous les aliments, ou recherche par nom / catégorie
    suspend fun aliments(q: String? = null, category: String? = null): Result<List<FoodDto>> =
        appelerApi("Impossible de charger les aliments") {
            RetrofitClient.foodApi.rechercherAliments(q, category)
        }
}
