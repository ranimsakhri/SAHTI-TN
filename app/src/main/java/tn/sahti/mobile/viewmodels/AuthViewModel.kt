package tn.sahti.mobile.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.sahti.mobile.repositories.SahtiRepository
import tn.sahti.mobile.models.AuthResponse
import tn.sahti.mobile.utils.userMessage
import retrofit2.HttpException

data class AuthUiState(
    val token: String? = null,
    val loading: Boolean = false,
    val error: String = "",
    val recoveryStep: Int = 0,
)

class AuthViewModel(private val repository: SahtiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState(token = repository.savedToken()))
    val uiState = _uiState.asStateFlow()

    fun signIn(email: String, password: String) = authenticate { repository.login(email, password) }

    fun register(lastName: String, firstName: String, email: String, password: String, confirmation: String, acceptedTerms: Boolean) {
        if (!acceptedTerms) { setError("Veuillez accepter les CGU et la politique de confidentialité."); return }
        authenticate { repository.register(lastName, firstName, email, password, confirmation) }
    }

    private fun authenticate(block: suspend () -> AuthResponse) {
        _uiState.update { it.copy(loading = true, error = "") }
        viewModelScope.launch {
            try {
                val response = block()
                if (response.role != "CLIENT") {
                    _uiState.update { it.copy(error = "Cette application est réservée aux comptes clients SA7TI.") }
                } else {
                    repository.saveSession(response)
                    _uiState.update { it.copy(token = response.token, recoveryStep = 0) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.userMessage()) }
            } finally { _uiState.update { it.copy(loading = false) } }
        }
    }

    fun requestResetCode(email: String) {
        _uiState.update { it.copy(loading = true, error = "") }
        viewModelScope.launch {
            try { repository.sendResetCode(email); _uiState.update { it.copy(recoveryStep = 2) } }
            catch (e: Exception) {
                val message = if (e is HttpException && e.code() >= 500)
                    "L’e-mail n’a pas pu être envoyé. Vérifiez MAIL_USERNAME (adresse Gmail) et MAIL_PASSWORD (mot de passe d’application Google) dans la configuration du backend, puis redémarrez-le."
                else e.userMessage()
                _uiState.update { it.copy(error = message) }
            }
            finally { _uiState.update { it.copy(loading = false) } }
        }
    }

    fun resetPassword(token: String, password: String) {
        _uiState.update { it.copy(loading = true, error = "") }
        viewModelScope.launch {
            try { repository.resetPassword(token, password); _uiState.update { it.copy(recoveryStep = 3) } }
            catch (e: Exception) { _uiState.update { it.copy(error = e.userMessage()) } }
            finally { _uiState.update { it.copy(loading = false) } }
        }
    }

    fun openRecovery() = _uiState.update { it.copy(recoveryStep = 1, error = "") }
    fun closeRecovery() = _uiState.update { it.copy(recoveryStep = 0, error = "") }
    fun clearError() = _uiState.update { it.copy(error = "") }
    fun signOut() { repository.clearSession(); _uiState.update { AuthUiState() } }
    private fun setError(value: String) = _uiState.update { it.copy(error = value) }
}
