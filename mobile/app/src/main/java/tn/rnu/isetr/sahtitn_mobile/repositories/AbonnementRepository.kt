package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.AbonnementResponse
import tn.rnu.isetr.sahtitn_mobile.models.PaiementResponse
import tn.rnu.isetr.sahtitn_mobile.models.SouscriptionRequest
import tn.rnu.isetr.sahtitn_mobile.models.SouscriptionResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class AbonnementRepository(
    context: Context,
    private val sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    private val api = RetrofitClient.abonnementApi

    suspend fun monAbonnement(): Result<AbonnementResponse> {
        val resultat = appelerApi("Impossible de récupérer votre abonnement") {
            api.monAbonnement()
        }
        // Mettre à jour l'état Premium mis en cache
        resultat.onSuccess { sessionManager.saveAbonnement(it) }
        return resultat
    }

    suspend fun souscrire(request: SouscriptionRequest): Result<SouscriptionResponse> {
        val resultat = appelerApi("Le paiement n'a pas pu être effectué") {
            api.souscrire(request)
        }
        resultat.onSuccess { reponse ->
            reponse.abonnement?.let { sessionManager.saveAbonnement(it) }
        }
        return resultat
    }

    suspend fun annuler(): Result<AbonnementResponse> {
        val resultat = appelerApi("Impossible d'annuler l'abonnement") {
            api.annuler()
        }
        resultat.onSuccess { sessionManager.saveAbonnement(it) }
        return resultat
    }

    suspend fun paiements(): Result<List<PaiementResponse>> {
        return appelerApi("Impossible de récupérer l'historique des paiements") {
            api.paiements()
        }
    }
}
