package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousRequest
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class RendezVousRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    private val api = RetrofitClient.rendezVousApi

    suspend fun reserver(request: RendezVousRequest): Result<RendezVousResponse> {
        return appelerApi("Impossible de réserver ce créneau") {
            api.reserver(request)
        }
    }

    suspend fun mesRendezVous(): Result<List<RendezVousResponse>> {
        return appelerApi("Impossible de charger vos rendez-vous") {
            api.mesRendezVous()
        }
    }

    suspend fun annuler(id: Long): Result<RendezVousResponse> {
        return appelerApi("Impossible d'annuler le rendez-vous") {
            api.annuler(id)
        }
    }
}
