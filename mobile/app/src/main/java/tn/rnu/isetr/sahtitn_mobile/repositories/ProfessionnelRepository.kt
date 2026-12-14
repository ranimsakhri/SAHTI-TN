package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.CreneauResponse
import tn.rnu.isetr.sahtitn_mobile.models.ProfessionnelResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class ProfessionnelRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    private val api = RetrofitClient.professionnelApi

    suspend fun rechercher(
        type: String?,
        recherche: String?
    ): Result<List<ProfessionnelResponse>> {
        return appelerApi("Impossible de charger les professionnels") {
            api.rechercher(
                type = type?.takeIf { it.isNotBlank() },
                recherche = recherche?.takeIf { it.isNotBlank() }
            )
        }
    }

    suspend fun detail(id: Long): Result<ProfessionnelResponse> {
        return appelerApi("Impossible de charger le profil du professionnel") {
            api.detail(id)
        }
    }

    suspend fun creneaux(id: Long): Result<List<CreneauResponse>> {
        return appelerApi("Impossible de charger les disponibilités") {
            api.creneaux(id)
        }
    }
}
