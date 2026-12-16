package tn.sahti.mobile.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.sahti.mobile.adapters.RecipeCardAdapter
import tn.sahti.mobile.repositories.SahtiRepository
import tn.sahti.mobile.models.*
import tn.sahti.mobile.utils.userMessage

data class JournalUiState(
    val foods: List<Food> = emptyList(),
    val meals: List<MealEntry> = emptyList(),
    val activities: List<ActivityEntry> = emptyList(),
    val progress: DailyProgress? = null,
    val profile: ProfileResponse? = null,
    val profileExtras: ClientProfileExtras = ClientProfileExtras(),
    val recipes: List<RecipeCardModel> = emptyList(),
    val mealEstimation: MealAiEstimate? = null,
    val estimatingMeal: Boolean = false,
    val loading: Boolean = true,
    val error: String = "",
)

class JournalViewModel(private val repository: SahtiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState = _uiState.asStateFlow()

    fun refresh(date: String, query: String? = null) {
        _uiState.update { it.copy(loading = true, error = "") }
        viewModelScope.launch {
            try {
                val api = repository.api
                val foods = api.foods(query?.takeIf(String::isNotBlank))
                val meals = api.meals(date)
                val activities = api.activities(date)
                val progress = api.progress(date)
                val oldProfile = _uiState.value.profile
                val profile = oldProfile ?: api.getProfile()
                _uiState.update { it.copy(foods = foods, meals = meals, activities = activities, progress = progress, profile = profile, loading = false, error = "") }
            } catch (e: Exception) { _uiState.update { it.copy(loading = false, error = e.userMessage()) } }
        }
    }

    fun searchFoods(query: String) = execute({ repository.api.foods(query.takeIf(String::isNotBlank)) }) { foods ->
        _uiState.update { it.copy(foods = foods, error = "") }
    }

    fun loadProfileExtras(email: String) = _uiState.update { it.copy(profileExtras = repository.profileExtras(email)) }

    fun saveProfileExtras(email: String, extras: ClientProfileExtras) {
        repository.saveProfileExtras(email, extras)
        _uiState.update { it.copy(profileExtras = extras) }
    }

    fun loadRecipes() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = "") }
            try {
                val published = RecipeCardAdapter.toCardModels(repository.api.recipes())
                val publishedNames = published.map { it.name.trim().lowercase() }.toSet()
                val recipes = published + RecipeCardAdapter.starterRecipes.filter { it.name.trim().lowercase() !in publishedNames }
                _uiState.update { it.copy(recipes = recipes, loading = false, error = "") }
            } catch (e: Exception) {
                _uiState.update { it.copy(recipes = RecipeCardAdapter.starterRecipes, loading = false, error = e.userMessage()) }
            }
        }
    }

    fun saveProfile(request: ProfileRequest) = execute({ repository.api.saveProfile(request) }) { profile ->
        _uiState.update { it.copy(profile = profile, error = "Profil enregistré.") }
    }

    fun addMeal(request: MealRequest, date: String) = mutate(date) { repository.api.addMeal(request); Unit }
    fun deleteMeal(id: Long, date: String) = mutate(date) { repository.api.deleteMeal(id) }
    fun estimateMeal(imageJpeg: ByteArray) {
        viewModelScope.launch {
            _uiState.update { it.copy(estimatingMeal = true, mealEstimation = null, error = "") }
            try {
                val result = repository.estimateMeal(imageJpeg)
                _uiState.update { it.copy(mealEstimation = result, error = "") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.userMessage()) }
            } finally {
                _uiState.update { it.copy(estimatingMeal = false) }
            }
        }
    }
    fun clearMealEstimation() = _uiState.update { it.copy(mealEstimation = null, error = "") }
    fun addActivity(request: ActivityRequest, date: String) = mutate(date) { repository.api.addActivity(request); Unit }
    fun deleteActivity(id: Long, date: String) = mutate(date) { repository.api.deleteActivity(id) }

    fun setError(message: String) = _uiState.update { it.copy(error = message) }
    fun clearError() = _uiState.update { it.copy(error = "") }

    private fun <T> execute(block: suspend () -> T, onSuccess: (T) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = "") }
            try { onSuccess(block()) } catch (e: Exception) { _uiState.update { it.copy(error = e.userMessage()) } }
            finally { _uiState.update { it.copy(loading = false) } }
        }
    }

    private fun mutate(date: String, action: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = "") }
            try {
                action()
                val api = repository.api
                _uiState.update { it.copy(meals = api.meals(date), activities = api.activities(date), progress = api.progress(date), loading = false) }
            } catch (e: Exception) { _uiState.update { it.copy(loading = false, error = e.userMessage()) } }
        }
    }
}
