package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import tn.rnu.isetr.sahtitn_mobile.models.CreateMealLogRequest
import tn.rnu.isetr.sahtitn_mobile.models.MealLogResponse

interface MealApi {

    // Repas (avec leurs ingrédients) d'une journée
    @GET("api/meal-logs")
    suspend fun recupererRepas(
        @Query("date") date: String? = null
    ): Response<List<MealLogResponse>>

    // Ajouter un repas composé (jour courant uniquement)
    @POST("api/meal-logs")
    suspend fun ajouterRepas(
        @Body request: CreateMealLogRequest
    ): Response<MealLogResponse>

    // Supprimer un repas (jour courant uniquement)
    @DELETE("api/meal-logs/{id}")
    suspend fun supprimerRepas(
        @Path("id") id: Long
    ): Response<Unit>

    @PUT("api/meal-logs/{id}")
    suspend fun modifierRepas(
        @Path("id") id: Long,
        @Body request: CreateMealLogRequest
    ): MealLogResponse
}
