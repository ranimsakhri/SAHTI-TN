package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.DemandeRequest
import tn.rnu.isetr.sahtitn_mobile.models.DemandeResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class DemandeRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    private val api = RetrofitClient.demandeApi

    suspend fun envoyer(request: DemandeRequest): Result<DemandeResponse> {
        return appelerApi("Impossible d'envoyer la demande") {
            api.envoyer(request)
        }
    }

    suspend fun mesDemandes(): Result<List<DemandeResponse>> {
        return appelerApi("Impossible de charger vos demandes") {
            api.mesDemandes()
        }
    }

    suspend fun annuler(id: Long): Result<DemandeResponse> {
        return appelerApi("Impossible d'annuler la demande") {
            api.annuler(id)
        }
    }
}
