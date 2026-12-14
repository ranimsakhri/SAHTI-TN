package tn.rnu.isetr.sahtitn_mobile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.models.AiAnalysisResponse
import tn.rnu.isetr.sahtitn_mobile.repositories.AiRepository
import java.io.File

// BF11 : analyse d'une photo de plat (Premium)
class ScanViewModel(
    private val repository: AiRepository
) : ViewModel() {

    private val _analyseResult = MutableLiveData<Result<AiAnalysisResponse>>()
    val analyseResult: LiveData<Result<AiAnalysisResponse>> = _analyseResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun analyser(photo: File) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _analyseResult.value = repository.analyserPlat(photo)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
