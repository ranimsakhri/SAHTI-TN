package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import tn.rnu.isetr.sahtitn_mobile.models.CreneauResponse
import tn.rnu.isetr.sahtitn_mobile.models.ProfessionnelResponse

interface ProfessionnelApi {

    // Recherche parmi les professionnels VALIDÉS par l'administrateur (Premium requis)
    @GET("api/professionnels")
    suspend fun rechercher(
        @Query("type") type: String? = null,
        @Query("q") recherche: String? = null
    ): Response<List<ProfessionnelResponse>>

    @GET("api/professionnels/{id}")
    suspend fun detail(
        @Path("id") id: Long
    ): Response<ProfessionnelResponse>

    // Disponibilités libres d'un professionnel
    @GET("api/professionnels/{id}/creneaux")
    suspend fun creneaux(
        @Path("id") id: Long
    ): Response<List<CreneauResponse>>
}
