package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.HistoriqueResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.HistoriqueRepository

// Historique avancé et progression
class HistoriqueViewModel(
    private val repository: HistoriqueRepository
) : ViewModel() {

    private val _historiqueResult = MutableLiveData<Result<HistoriqueResponse>>()
    val historiqueResult: LiveData<Result<HistoriqueResponse>> = _historiqueResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun charger(jours: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _historiqueResult.value = repository.historique(jours)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
