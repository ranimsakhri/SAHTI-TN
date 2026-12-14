package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.ActiviteRequest
import tn.rnu.isetr.sahtitn_mobile.models.ActiviteResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.ActiviteRepository

class ActiviteViewModel(
    private val repository: ActiviteRepository
) : ViewModel() {

    private val _activites = MutableLiveData<List<ActiviteResponse>>()
    val activites: LiveData<List<ActiviteResponse>> = _activites

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _chargement = MutableLiveData<Boolean>()
    val chargement: LiveData<Boolean> = _chargement

    // Activités d'un jour donné (aujourd'hui si la date est nulle)
    fun recupererActivites(date: String? = null) {
        viewModelScope.launch {
            _chargement.value = true
            repository.recupererActivites(date)
                .onSuccess { _activites.value = it }
                .onFailure { _message.value = it.message ?: "Erreur lors du chargement des activités" }
            _chargement.value = false
        }
    }

    fun ajouterActivite(request: ActiviteRequest, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _chargement.value = true

            repository.ajouterActivite(request)
                .onSuccess {
                    _message.value = "Activité ajoutée avec succès"
                    onResult(true)
                }
                .onFailure {
                    _message.value = it.message ?: "Erreur lors de l'ajout de l'activité"
                    onResult(false)
                }

            _chargement.value = false
        }
    }

    fun modifierActivite(id: Long, request: ActiviteRequest, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _chargement.value = true

            repository.modifierActivite(id, request)
                .onSuccess {
                    _message.value = "Activité modifiée avec succès"
                    onResult(true)
                }
                .onFailure {
                    _message.value = it.message ?: "Erreur lors de la modification de l'activité"
                    onResult(false)
                }

            _chargement.value = false
        }
    }

    fun supprimerActivite(id: Long, date: String? = null) {
        viewModelScope.launch {
            repository.supprimerActivite(id)
                .onSuccess {
                    _message.value = "Activité supprimée avec succès"
                    recupererActivites(date)
                }
                .onFailure {
                    _message.value = it.message ?: "Erreur lors de la suppression"
                }
        }
    }
}
