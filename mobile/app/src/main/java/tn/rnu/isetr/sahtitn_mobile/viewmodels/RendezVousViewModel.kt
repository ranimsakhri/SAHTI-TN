package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousRequest
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.RendezVousRepository

class RendezVousViewModel(
    private val repository: RendezVousRepository
) : ViewModel() {

    private val _rendezVousResult = MutableLiveData<Result<List<RendezVousResponse>>>()
    val rendezVousResult: LiveData<Result<List<RendezVousResponse>>> = _rendezVousResult

    private val _reservationResult = MutableLiveData<Result<RendezVousResponse>>()
    val reservationResult: LiveData<Result<RendezVousResponse>> = _reservationResult

    private val _annulationResult = MutableLiveData<Result<RendezVousResponse>>()
    val annulationResult: LiveData<Result<RendezVousResponse>> = _annulationResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun chargerRendezVous() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _rendezVousResult.value = repository.mesRendezVous()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun reserver(request: RendezVousRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _reservationResult.value = repository.reserver(request)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun annuler(id: Long) {
        viewModelScope.launch {
            val resultat = repository.annuler(id)
            _annulationResult.value = resultat
            resultat.onSuccess { chargerRendezVous() }
        }
    }
}
