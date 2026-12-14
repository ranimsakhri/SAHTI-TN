package tn.rnu.isetr.sahtitn_mobile.repositories

import android.content.Context
import tn.rnu.isetr.sahtitn_mobile.api.RetrofitClient
import tn.rnu.isetr.sahtitn_mobile.models.ConversationResponse
import tn.rnu.isetr.sahtitn_mobile.models.MessageRequest
import tn.rnu.isetr.sahtitn_mobile.models.MessageResponse
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.appelerApi

class MessagerieRepository(
    context: Context,
    sessionManager: SessionManager
) {

    init {
        RetrofitClient.init(context, sessionManager)
    }

    private val api = RetrofitClient.messagerieApi

    suspend fun conversations(): Result<List<ConversationResponse>> {
        return appelerApi("Impossible de charger vos conversations") {
            api.conversations()
        }
    }

    suspend fun messages(conversationId: Long): Result<List<MessageResponse>> {
        return appelerApi("Impossible de charger les messages") {
            api.messages(conversationId)
        }
    }

    suspend fun envoyer(conversationId: Long, contenu: String): Result<MessageResponse> {
        return appelerApi("Le message n'a pas pu être envoyé") {
            api.envoyer(conversationId, MessageRequest(contenu))
        }
    }
}
