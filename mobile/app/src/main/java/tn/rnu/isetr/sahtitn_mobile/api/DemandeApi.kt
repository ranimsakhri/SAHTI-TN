package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import tn.rnu.isetr.sahtitn_mobile.models.DemandeRequest
import tn.rnu.isetr.sahtitn_mobile.models.DemandeResponse

interface DemandeApi {

    @POST("api/demandes")
    suspend fun envoyer(
        @Body request: DemandeRequest
    ): Response<DemandeResponse>

    @GET("api/demandes")
    suspend fun mesDemandes(): Response<List<DemandeResponse>>

    @PUT("api/demandes/{id}/annuler")
    suspend fun annuler(
        @Path("id") id: Long
    ): Response<DemandeResponse>
}
