package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.AiPlanProposal
import tn.rnu.isetr.sahtitn_mobile.repositories.AiRepository

// BF26 : proposition indicative de plan nutritionnel
class PlanIaViewModel(
    private val repository: AiRepository
) : ViewModel() {

    private val _propositionResult = MutableLiveData<Result<AiPlanProposal>>()
    val propositionResult: LiveData<Result<AiPlanProposal>> = _propositionResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun generer() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _propositionResult.value = repository.proposerPlan()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
