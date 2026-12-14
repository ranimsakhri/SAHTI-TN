package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import tn.rnu.isetr.sahtitn_mobile.models.HistoriqueResponse

interface ProgressApi {

    // Historique avancé sur les N derniers jours (Premium requis)
    @GET("api/progress/history")
    suspend fun historique(
        @Query("jours") jours: Int
    ): Response<HistoriqueResponse>
}
