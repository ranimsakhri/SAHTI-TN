package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import tn.rnu.isetr.sahtitn_mobile.models.ActiviteRequest
import tn.rnu.isetr.sahtitn_mobile.models.ActiviteResponse

interface ActiviteApi {

    @POST("api/activites")
    suspend fun ajouterActivite(
        @Body request: ActiviteRequest
    ): Response<ActiviteResponse>

    // Activités d'un jour (aujourd'hui si la date est omise)
    @GET("api/activites")
    suspend fun recupererActivites(
        @Query("date") date: String? = null
    ): Response<List<ActiviteResponse>>

    // Modification d'une activité du jour
    @PUT("api/activites/{id}")
    suspend fun modifierActivite(
        @Path("id") id: Long,
        @Body request: ActiviteRequest
    ): Response<ActiviteResponse>

    @DELETE("api/activites/{id}")
    suspend fun supprimerActivite(
        @Path("id") id: Long
    ): Response<Unit>
}
