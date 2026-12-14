package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.ConversationResponse
import tn.rnu.isetr.sahtitn_mobile.models.MessageResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.MessagerieRepository

class MessagerieViewModel(
    private val repository: MessagerieRepository
) : ViewModel() {

    private val _conversationsResult = MutableLiveData<Result<List<ConversationResponse>>>()
    val conversationsResult: LiveData<Result<List<ConversationResponse>>> = _conversationsResult

    private val _messagesResult = MutableLiveData<Result<List<MessageResponse>>>()
    val messagesResult: LiveData<Result<List<MessageResponse>>> = _messagesResult

    private val _envoiResult = MutableLiveData<Result<MessageResponse>>()
    val envoiResult: LiveData<Result<MessageResponse>> = _envoiResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun chargerConversations() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _conversationsResult.value = repository.conversations()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Le rafraîchissement périodique du chat se fait sans indicateur de chargement
    fun chargerMessages(conversationId: Long) {
        viewModelScope.launch {
            _messagesResult.value = repository.messages(conversationId)
        }
    }

    fun envoyerMessage(conversationId: Long, contenu: String) {
        viewModelScope.launch {
            val resultat = repository.envoyer(conversationId, contenu)
            _envoiResult.value = resultat
            resultat.onSuccess { chargerMessages(conversationId) }
        }
    }
}
