package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.AbonnementResponse
import tn.rnu.isetr.sahtitn_mobile.models.PaiementResponse
import tn.rnu.isetr.sahtitn_mobile.models.SouscriptionRequest
import tn.rnu.isetr.sahtitn_mobile.models.SouscriptionResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.AbonnementRepository

class AbonnementViewModel(
    private val repository: AbonnementRepository
) : ViewModel() {

    private val _abonnementResult = MutableLiveData<Result<AbonnementResponse>>()
    val abonnementResult: LiveData<Result<AbonnementResponse>> = _abonnementResult

    private val _souscriptionResult = MutableLiveData<Result<SouscriptionResponse>>()
    val souscriptionResult: LiveData<Result<SouscriptionResponse>> = _souscriptionResult

    private val _annulationResult = MutableLiveData<Result<AbonnementResponse>>()
    val annulationResult: LiveData<Result<AbonnementResponse>> = _annulationResult

    private val _paiementsResult = MutableLiveData<Result<List<PaiementResponse>>>()
    val paiementsResult: LiveData<Result<List<PaiementResponse>>> = _paiementsResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun chargerAbonnement() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _abonnementResult.value = repository.monAbonnement()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun souscrire(request: SouscriptionRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _souscriptionResult.value = repository.souscrire(request)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun annulerAbonnement() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _annulationResult.value = repository.annuler()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun chargerPaiements() {
        viewModelScope.launch {
            _paiementsResult.value = repository.paiements()
        }
    }
}
