package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.AiAnalysisResponse
import tn.rnu.isetr.sahtitn_mobile.models.AiPlanProposal
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi
import java.io.File

class AiRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    // BF11 : envoie la photo (JPEG) au service d'analyse
    suspend fun analyserPlat(photo: File): Result<AiAnalysisResponse> {
        val corps = photo.asRequestBody("image/jpeg".toMediaType())
        val partie = MultipartBody.Part.createFormData("image", "plat.jpg", corps)
        return appelerApi("L'analyse du plat a échoué") {
            RetrofitClient.aiApi.analyserPlat(partie)
        }
    }

    // BF26 : proposition indicative de plan nutritionnel
    suspend fun proposerPlan(): Result<AiPlanProposal> =
        appelerApi("Impossible de générer la proposition") {
            RetrofitClient.aiApi.proposerPlan()
        }
}
