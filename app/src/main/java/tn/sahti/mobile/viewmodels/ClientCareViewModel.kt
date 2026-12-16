package tn.sahti.mobile.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.sahti.mobile.repositories.SahtiRepository
import tn.sahti.mobile.models.*
import tn.sahti.mobile.utils.userMessage
import java.time.LocalDate

data class ClientCareUiState(
    val requests: List<CoachingRequestDto> = emptyList(),
    val subscriptions: List<SubscriptionDto> = emptyList(),
    val plans: List<PlanDto> = emptyList(),
    val appointments: List<AppointmentDto> = emptyList(),
    val notifications: List<NotificationDto> = emptyList(),
    val reports: List<ReportDto> = emptyList(),
    val messages: List<MessageDto> = emptyList(),
    val availableTimes: List<String> = emptyList(),
    val checkout: CheckoutResponse? = null,
    val paymentCompleted: Boolean = false,
    val loading: Boolean = false,
    val error: String = "",
    val notice: String = "",
)

class ClientCareViewModel(private val repository: SahtiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ClientCareUiState())
    val uiState = _uiState.asStateFlow()

    fun refresh() = launchRequest {
        val api = repository.api
        _uiState.update { it.copy(requests = api.myRequests(), subscriptions = api.subscriptions(), plans = api.plans(), appointments = api.appointments(), notifications = api.notifications()) }
    }

    fun createRequests(requests: List<CoachingItem>) = launchRequest {
        repository.api.createRequests(CoachingBatch(requests))
        _uiState.update { it.copy(notice = "Votre demande a été transmise. Aucun paiement n’a été effectué.") }
        refreshData()
    }

    fun updateConsent(id: Long, consentGiven: Boolean) = launchRequest {
        repository.api.updateConsent(id, ConsentRequest(consentGiven)); refreshData()
        _uiState.update { it.copy(notice = if (consentGiven) "Le partage est de nouveau autorisé." else "Votre consentement a été retiré.") }
    }

    fun startCheckout(request: CheckoutRequest) = launchRequest {
        val session = repository.api.checkout(request)
        _uiState.update { it.copy(checkout = session, paymentCompleted = false, notice = "") }
    }

    fun confirmPayment() = launchRequest {
        val purchase = _uiState.value.checkout ?: return@launchRequest
        val result = repository.api.verifyPayment(purchase.paymentReference)
        if (result.status == "ACTIF") {
            _uiState.update { it.copy(paymentCompleted = true, notice = "Abonnement activé.") }
            refreshData()
        } else _uiState.update { it.copy(error = "La simulation n’a pas été confirmée.") }
    }

    fun cancelCheckout() = _uiState.update { it.copy(checkout = null, paymentCompleted = false, error = "", notice = "") }

    fun loadAvailability(professionalId: Long, date: String) = launchRequest {
        val weekday = LocalDate.parse(date).dayOfWeek.value
        val slots = repository.api.availability(professionalId).filter { it.weekday == weekday }
        val times = slots.flatMap { slot ->
            val start = slot.startsAt.take(5).split(":").let { it[0].toInt() * 60 + it[1].toInt() }
            val end = slot.endsAt.take(5).split(":").let { it[0].toInt() * 60 + it[1].toInt() }
            (start until end step 30).filter { it + 30 <= end }.map { "%02d:%02d".format(it / 60, it % 60) }
        }
        _uiState.update { it.copy(availableTimes = times) }
    }

    fun book(request: AppointmentRequest) = launchRequest {
        repository.api.bookAppointment(request)
        _uiState.update { it.copy(notice = "Votre demande de rendez-vous a été envoyée.") }
        _uiState.update { it.copy(appointments = repository.api.appointments()) }
    }

    fun loadMessages(professionalId: Long) = launchRequest {
        _uiState.update { it.copy(messages = repository.api.messages(professionalId)) }
    }

    fun sendMessage(professionalId: Long, content: String) = launchRequest {
        repository.api.sendMessage(MessageRequest(professionalId, content.trim()))
        _uiState.update { it.copy(messages = repository.api.messages(professionalId)) }
    }

    fun loadReports() = launchRequest { _uiState.update { it.copy(reports = repository.api.reports()) } }

    fun submitReport(request: ReportRequest) = launchRequest {
        repository.api.submitReport(request)
        _uiState.update { it.copy(reports = repository.api.reports(), notice = "Votre réclamation a été envoyée.") }
    }

    fun markNotificationRead(id: Long) = launchRequest {
        repository.api.markNotificationRead(id)
        _uiState.update { it.copy(notifications = repository.api.notifications()) }
    }

    fun clearError() = _uiState.update { it.copy(error = "") }
    fun setError(message: String) = _uiState.update { it.copy(error = message) }
    fun clearAvailability() = _uiState.update { it.copy(availableTimes = emptyList()) }

    private suspend fun refreshData() {
        val api = repository.api
        _uiState.update { it.copy(requests = api.myRequests(), subscriptions = api.subscriptions(), plans = api.plans(), appointments = api.appointments(), notifications = api.notifications()) }
    }

    private fun launchRequest(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = "") }
            try { block() } catch (e: Exception) { _uiState.update { it.copy(error = e.userMessage()) } }
            finally { _uiState.update { it.copy(loading = false) } }
        }
    }
}
