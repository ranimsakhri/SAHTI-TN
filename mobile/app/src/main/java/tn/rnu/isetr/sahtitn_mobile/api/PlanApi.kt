package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.GET
import tn.rnu.isetr.sahtitn_mobile.models.PlanResponse

interface PlanApi {

    @GET("api/nutrition-plans/mine")
    suspend fun mesPlansAlimentaires(): Response<List<PlanResponse>>

    @GET("api/workout-plans/mine")
    suspend fun mesProgrammesSportifs(): Response<List<PlanResponse>>
}
