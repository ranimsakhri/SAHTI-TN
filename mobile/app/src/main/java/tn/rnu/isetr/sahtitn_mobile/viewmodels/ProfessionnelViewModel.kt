package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.CreneauResponse
import tn.rnu.isetr.sahtitn_mobile.models.ProfessionnelResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.ProfessionnelRepository

class ProfessionnelViewModel(
    private val repository: ProfessionnelRepository
) : ViewModel() {

    private val _professionnelsResult = MutableLiveData<Result<List<ProfessionnelResponse>>>()
    val professionnelsResult: LiveData<Result<List<ProfessionnelResponse>>> = _professionnelsResult

    private val _detailResult = MutableLiveData<Result<ProfessionnelResponse>>()
    val detailResult: LiveData<Result<ProfessionnelResponse>> = _detailResult

    private val _creneauxResult = MutableLiveData<Result<List<CreneauResponse>>>()
    val creneauxResult: LiveData<Result<List<CreneauResponse>>> = _creneauxResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun rechercher(type: String?, recherche: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _professionnelsResult.value = repository.rechercher(type, recherche)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun chargerDetail(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _detailResult.value = repository.detail(id)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun chargerCreneaux(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _creneauxResult.value = repository.creneaux(id)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
