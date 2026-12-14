package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import tn.rnu.isetr.sahtitn_mobile.models.NotificationResponse

interface NotificationApi {

    @GET("api/notifications")
    suspend fun mesNotifications(): Response<List<NotificationResponse>>

    @PUT("api/notifications/{id}/lue")
    suspend fun marquerLue(@Path("id") id: Long): Response<NotificationResponse>

    @PUT("api/notifications/lire-tout")
    suspend fun toutMarquerLu(): Response<List<NotificationResponse>>
}
