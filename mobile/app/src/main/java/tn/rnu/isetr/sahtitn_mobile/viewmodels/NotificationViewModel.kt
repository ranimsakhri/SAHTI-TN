package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.NotificationResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.NotificationRepository

// BF21 : notifications
class NotificationViewModel(
    private val repository: NotificationRepository
) : ViewModel() {

    private val _notificationsResult = MutableLiveData<Result<List<NotificationResponse>>>()
    val notificationsResult: LiveData<Result<List<NotificationResponse>>> = _notificationsResult

    private val _nonLues = MutableLiveData(0)
    val nonLues: LiveData<Int> = _nonLues

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun charger() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                publier(repository.mesNotifications())
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun marquerLue(id: Long) {
        viewModelScope.launch {
            // Mise à jour locale immédiate, puis confirmation du serveur
            val actuelles = _notificationsResult.value?.getOrNull()
            if (actuelles != null) {
                publier(Result.success(actuelles.map { if (it.id == id) it.copy(lue = true) else it }))
            }
            repository.marquerLue(id)
        }
    }

    fun toutMarquerLu() {
        viewModelScope.launch {
            repository.toutMarquerLu().onSuccess { publier(Result.success(it)) }
        }
    }

    private fun publier(resultat: Result<List<NotificationResponse>>) {
        _notificationsResult.value = resultat
        resultat.onSuccess { liste -> _nonLues.value = liste.count { !it.lue } }
    }
}
