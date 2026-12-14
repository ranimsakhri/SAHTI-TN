package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.ActiviteRequest
import tn.rnu.isetr.sahtitn_mobile.models.ActiviteResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApiSansCorps

class ActiviteRepository(
    context: Context,
    sessionManager: SessionManager
) {
    init {
        RetrofitClient.init(context, sessionManager)
    }

    suspend fun ajouterActivite(request: ActiviteRequest): Result<ActiviteResponse> =
        appelerApi("Impossible d'enregistrer l'activité") {
            RetrofitClient.activiteApi.ajouterActivite(request)
        }

    suspend fun modifierActivite(id: Long, request: ActiviteRequest): Result<ActiviteResponse> =
        appelerApi("Impossible de modifier l'activité") {
            RetrofitClient.activiteApi.modifierActivite(id, request)
        }

    // Activités d'un jour donné (aujourd'hui si la date est nulle)
    suspend fun recupererActivites(date: String? = null): Result<List<ActiviteResponse>> =
        appelerApi("Impossible de charger les activités") {
            RetrofitClient.activiteApi.recupererActivites(date)
        }

    suspend fun supprimerActivite(id: Long): Result<Unit> =
        appelerApiSansCorps("Impossible de supprimer l'activité") {
            RetrofitClient.activiteApi.supprimerActivite(id)
        }
}
