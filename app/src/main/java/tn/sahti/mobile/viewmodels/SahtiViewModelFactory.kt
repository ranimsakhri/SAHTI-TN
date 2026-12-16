package tn.sahti.mobile.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import tn.sahti.mobile.repositories.SahtiRepository

class SahtiViewModelFactory(private val repository: SahtiRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository) as T
        modelClass.isAssignableFrom(JournalViewModel::class.java) -> JournalViewModel(repository) as T
        modelClass.isAssignableFrom(ClientCareViewModel::class.java) -> ClientCareViewModel(repository) as T
        else -> error("Unsupported ViewModel: ${modelClass.name}")
    }
}
