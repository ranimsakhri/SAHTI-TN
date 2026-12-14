package tn.rnu.isetr.sahtitn_mobile.api

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import tn.rnu.isetr.sahtitn_mobile.models.AiAnalysisResponse
import tn.rnu.isetr.sahtitn_mobile.models.AiPlanProposal

interface AiApi {

    // BF11 : analyse d'une photo de plat (Premium)
    @Multipart
    @POST("api/ai/analyze-food")
    suspend fun analyserPlat(
        @Part image: MultipartBody.Part
    ): Response<AiAnalysisResponse>

    // BF26 : proposition indicative de plan nutritionnel (Premium)
    @POST("api/ai/nutrition-plan-proposal")
    suspend fun proposerPlan(): Response<AiPlanProposal>
}
