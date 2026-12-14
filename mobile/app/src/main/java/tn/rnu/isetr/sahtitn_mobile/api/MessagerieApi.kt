package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import tn.rnu.isetr.sahtitn_mobile.models.ConversationResponse
import tn.rnu.isetr.sahtitn_mobile.models.MessageRequest
import tn.rnu.isetr.sahtitn_mobile.models.MessageResponse

interface MessagerieApi {

    @GET("api/conversations")
    suspend fun conversations(): Response<List<ConversationResponse>>

    @GET("api/conversations/{id}/messages")
    suspend fun messages(
        @Path("id") conversationId: Long
    ): Response<List<MessageResponse>>

    @POST("api/conversations/{id}/messages")
    suspend fun envoyer(
        @Path("id") conversationId: Long,
        @Body request: MessageRequest
    ): Response<MessageResponse>
}
