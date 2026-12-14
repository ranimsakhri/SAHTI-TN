package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.CreateMealLogRequest
import tn.rnu.isetr.sahtitn_mobile.models.MealLogResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.MealRepository

class MealViewModel(
    private val repository: MealRepository
) : ViewModel() {

    private val _mealsResult = MutableLiveData<Result<List<MealLogResponse>>>()
    val mealsResult: LiveData<Result<List<MealLogResponse>>> = _mealsResult

    private val _operationResult = MutableLiveData<Result<String>>()
    val operationResult: LiveData<Result<String>> = _operationResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Repas d'une journée (consultation autorisée pour les jours passés)
    fun chargerRepas(date: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _mealsResult.value = repository.repasDuJour(date)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Ajouter un repas composé d'ingrédients (calories = somme des ingrédients)
    fun ajouterRepas(request: CreateMealLogRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _operationResult.value = repository.ajouter(request)
                    .map { "Repas enregistré (${it.totalCalories.toInt()} kcal)" }
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Supprimer un repas (refusé par le backend pour un jour passé)
    fun supprimerRepas(id: Long, date: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val resultat = repository.supprimer(id)
                _operationResult.value = resultat.map { "Repas supprimé" }
                if (resultat.isSuccess) {
                    _mealsResult.value = repository.repasDuJour(date)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun modifierRepas(id: Long, request: CreateMealLogRequest) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val resultat = repository.modifier(id, request)

                resultat.onSuccess {
                    _operationResult.value =
                        Result.success("Repas modifié avec succès")

                    chargerRepas(request.date)
                }.onFailure { erreur ->
                    _operationResult.value = Result.failure(erreur)
                }

            } finally {
                _isLoading.value = false
            }
        }
    }

}
