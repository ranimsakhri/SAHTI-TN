package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.FoodDto
import tn.rnu.isetr.sahtitn_mobile.repositories.FoodRepository

class FoodViewModel(
    private val repository: FoodRepository
) : ViewModel() {

    private val _foodsResult = MutableLiveData<Result<List<FoodDto>>>()
    val foodsResult: LiveData<Result<List<FoodDto>>> = _foodsResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Récupérer tous les aliments ou rechercher par nom/catégorie
    fun chargerAliments(q: String? = null, category: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _foodsResult.value = repository.aliments(
                    q?.takeIf { it.isNotBlank() },
                    category?.takeIf { it.isNotBlank() }
                )
            } finally {
                _isLoading.value = false
            }
        }
    }
}
