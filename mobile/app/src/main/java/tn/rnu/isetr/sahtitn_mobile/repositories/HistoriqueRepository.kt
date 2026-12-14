package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.HistoriqueResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class HistoriqueRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    suspend fun historique(jours: Int): Result<HistoriqueResponse> =
        appelerApi("Impossible de charger l'historique") {
            RetrofitClient.progressApi.historique(jours)
        }
}
