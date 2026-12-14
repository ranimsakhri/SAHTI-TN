package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousRequest
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousResponse

interface RendezVousApi {

    @POST("api/rendez-vous")
    suspend fun reserver(
        @Body request: RendezVousRequest
    ): Response<RendezVousResponse>

    @GET("api/rendez-vous")
    suspend fun mesRendezVous(): Response<List<RendezVousResponse>>

    @PUT("api/rendez-vous/{id}/annuler")
    suspend fun annuler(
        @Path("id") id: Long
    ): Response<RendezVousResponse>
}
