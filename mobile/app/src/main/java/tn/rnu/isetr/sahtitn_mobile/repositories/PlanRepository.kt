package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.PlanResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class PlanRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    suspend fun plansAlimentaires(): Result<List<PlanResponse>> =
        appelerApi("Impossible de charger vos plans alimentaires") {
            RetrofitClient.planApi.mesPlansAlimentaires()
        }

    suspend fun programmesSportifs(): Result<List<PlanResponse>> =
        appelerApi("Impossible de charger vos programmes sportifs") {
            RetrofitClient.planApi.mesProgrammesSportifs()
        }
}
