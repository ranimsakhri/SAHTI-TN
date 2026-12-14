package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.PlanResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.PlanRepository

// BF19 / BF20 : consultation du plan alimentaire et du programme sportif
class PlanViewModel(
    private val repository: PlanRepository
) : ViewModel() {

    private val _plansResult = MutableLiveData<Result<List<PlanResponse>>>()
    val plansResult: LiveData<Result<List<PlanResponse>>> = _plansResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun chargerPlansAlimentaires() = charger { repository.plansAlimentaires() }

    fun chargerProgrammesSportifs() = charger { repository.programmesSportifs() }

    private fun charger(appel: suspend () -> Result<List<PlanResponse>>) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _plansResult.value = appel()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
