package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.NotificationResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class NotificationRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    suspend fun mesNotifications(): Result<List<NotificationResponse>> =
        appelerApi("Impossible de charger les notifications") {
            RetrofitClient.notificationApi.mesNotifications()
        }

    suspend fun marquerLue(id: Long): Result<NotificationResponse> =
        appelerApi("Impossible de mettre à jour la notification") {
            RetrofitClient.notificationApi.marquerLue(id)
        }

    suspend fun toutMarquerLu(): Result<List<NotificationResponse>> =
        appelerApi("Impossible de mettre à jour les notifications") {
            RetrofitClient.notificationApi.toutMarquerLu()
        }
}
