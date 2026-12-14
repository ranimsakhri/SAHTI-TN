package tn.rnu.isetr.sahtitn_mobile.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import tn.rnu.isetr.sahtitn_mobile.models.AbonnementResponse
import tn.rnu.isetr.sahtitn_mobile.models.PaiementResponse
import tn.rnu.isetr.sahtitn_mobile.models.SouscriptionRequest
import tn.rnu.isetr.sahtitn_mobile.models.SouscriptionResponse

interface AbonnementApi {

    // État de l'abonnement du client connecté (statut AUCUN si aucun abonnement)
    @GET("api/abonnements/mon-abonnement")
    suspend fun monAbonnement(): Response<AbonnementResponse>

    // Souscription mensuelle / annuelle avec paiement simulé
    @POST("api/abonnements/souscrire")
    suspend fun souscrire(
        @Body request: SouscriptionRequest
    ): Response<SouscriptionResponse>

    // Résiliation de l'abonnement (l'accès reste valable jusqu'à la date de fin)
    @POST("api/abonnements/annuler")
    suspend fun annuler(): Response<AbonnementResponse>

    // Historique des paiements simulés
    @GET("api/abonnements/paiements")
    suspend fun paiements(): Response<List<PaiementResponse>>
}
