package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.DemandeRequest
import tn.rnu.isetr.sahtitn_mobile.models.DemandeResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.DemandeRepository

class DemandeViewModel(
    private val repository: DemandeRepository
) : ViewModel() {

    private val _demandesResult = MutableLiveData<Result<List<DemandeResponse>>>()
    val demandesResult: LiveData<Result<List<DemandeResponse>>> = _demandesResult

    private val _envoiResult = MutableLiveData<Result<DemandeResponse>>()
    val envoiResult: LiveData<Result<DemandeResponse>> = _envoiResult

    private val _annulationResult = MutableLiveData<Result<DemandeResponse>>()
    val annulationResult: LiveData<Result<DemandeResponse>> = _annulationResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun chargerDemandes() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _demandesResult.value = repository.mesDemandes()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun envoyerDemande(request: DemandeRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _envoiResult.value = repository.envoyer(request)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun annulerDemande(id: Long) {
        viewModelScope.launch {
            val resultat = repository.annuler(id)
            _annulationResult.value = resultat
            // Rafraîchir la liste après annulation
            resultat.onSuccess { chargerDemandes() }
        }
    }
}
