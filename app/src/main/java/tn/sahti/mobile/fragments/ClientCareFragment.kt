package tn.sahti.mobile.fragments

import tn.sahti.mobile.models.*
import tn.sahti.mobile.utils.ChoiceField
import tn.sahti.mobile.utils.SahtiDateField
import tn.sahti.mobile.viewmodels.ClientCareViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate

private val SahtiGreen = Color(0xFF214B39)
private val SahtiMuted = Color(0xFF68756D)
private val SahtiCream = Color(0xFFFFFEFA)

@Composable
internal fun ClientCareScreen(viewModel: ClientCareViewModel) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs = listOf("Demandes", "Plans", "Rendez-vous", "Messages", "Réclamations", "Notifications")
    var tab by remember { mutableStateOf(tabs.first()) }
    var professional by remember { mutableStateOf<Long?>(null) }
    var date by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var time by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("EN_LIGNE") }
    var note by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("AUTRE") }
    var reportText by remember { mutableStateOf("") }
    var requestText by remember { mutableStateOf("") }
    var coach by remember { mutableStateOf(false) }
    var nutrition by remember { mutableStateOf(true) }
    var consent by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }
    var billing by remember { mutableStateOf("MENSUEL") }

    fun active(service: String? = null): Boolean = ui.subscriptions.any {
        it.status == "ACTIF" && it.endDate >= LocalDate.now().toString() &&
            (service == null || it.service == service || it.service == "DUO")
    }
    val allowedRequests = ui.requests.filter { it.status == "ACCEPTEE" && it.consentGiven && it.professionalId != null && active(it.type) }
    val acceptedRequests = ui.requests.filter { it.status == "ACCEPTEE" && it.consentGiven }
    val appointmentRequests = if (active()) acceptedRequests.filter { it.professionalId != null } else emptyList()
    val canAppointments = appointmentRequests.isNotEmpty()
    val canMessages = allowedRequests.isNotEmpty()

    LaunchedEffect(Unit) { viewModel.refresh() }

    ui.checkout?.let { checkout ->
        PaymentCheckoutScreen(
            checkout = checkout,
            loading = ui.loading,
            error = ui.error,
            completed = ui.paymentCompleted,
            onConfirm = viewModel::confirmPayment,
            onCancel = viewModel::cancelCheckout,
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = SahtiGreen), shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("MON ACCOMPAGNEMENT", color = Color(0xFFF3EAD4), fontWeight = FontWeight.Bold)
                Text("Demandes, professionnels et suivi au même endroit.", color = Color.White.copy(alpha = .86f))
                Text("${if (active()) "Premium actif" else "Compte client"} · ${ui.requests.size} demande(s)", color = Color.White, modifier = Modifier.padding(top = 8.dp))
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            tabs.forEach { label ->
                val locked = (label == "Rendez-vous" && !canAppointments) || (label == "Messages" && !canMessages)
                FilterChip(selected = tab == label, onClick = {
                    if (locked) { tab = "Demandes"; viewModel.setError("Une demande acceptée, le consentement actif et un abonnement Premium sont nécessaires pour cette rubrique.") }
                    else { tab = label; viewModel.clearError(); if (label == "Réclamations") viewModel.loadReports() }
                }, enabled = !locked, label = { Text(label) })
            }
        }
        if (ui.error.isNotBlank()) Text(ui.error, color = MaterialTheme.colorScheme.error)
        if (ui.notice.isNotBlank()) Text(ui.notice, color = SahtiGreen)
        if (ui.loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = SahtiGreen)

        when (tab) {
            "Demandes" -> {
                CareCard("Mes demandes d’accompagnement", "La transmission est soumise à votre consentement. Le paiement est demandé uniquement après acceptation.") {
                    Text("Choisissez un suivi", fontWeight = FontWeight.SemiBold, color = SahtiGreen)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row { Checkbox(nutrition, { nutrition = it }, colors = CheckboxDefaults.colors(checkedColor = SahtiGreen)); Text("Nutrition", modifier = Modifier.padding(top = 12.dp)) }
                        Row { Checkbox(coach, { coach = it }, colors = CheckboxDefaults.colors(checkedColor = SahtiGreen)); Text("Coaching", modifier = Modifier.padding(top = 12.dp)) }
                    }
                    OutlinedTextField(requestText, { requestText = it }, label = { Text("Votre objectif ou besoin (10 caractères minimum)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row { Checkbox(consent, { consent = it }, colors = CheckboxDefaults.colors(checkedColor = SahtiGreen)); Text("J’autorise le partage de mes coordonnées avec le(s) professionnel(s) sélectionné(s).", modifier = Modifier.padding(top = 12.dp)) }
                    Button(enabled = !ui.loading && consent && (coach || nutrition) && requestText.trim().length >= 10, onClick = {
                        val choices = buildList { if (nutrition) add(CoachingItem("NUTRITIONNISTE", requestText.trim(), true)); if (coach) add(CoachingItem("COACH", requestText.trim(), true)) }
                        viewModel.createRequests(choices); requestText = ""; consent = false
                    }, colors = ButtonDefaults.buttonColors(containerColor = SahtiGreen)) { Text("Envoyer ma demande") }
                    if (ui.requests.isEmpty()) Text("Aucune demande pour le moment.", color = SahtiMuted)
                    ui.requests.forEach { item ->
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        Text(if (item.type == "COACH") "Coaching sportif" else "Suivi nutritionnel", fontWeight = FontWeight.Bold)
                        Text("${careStatus(item.status)} · ${item.createdAt.take(10)}${item.professionalName?.let { " · $it" } ?: ""}", color = SahtiMuted)
                        item.message?.let { Text(it) }
                        if (item.status == "ACCEPTEE") {
                            Row { Checkbox(item.consentGiven, { value -> viewModel.updateConsent(item.id, value) }, colors = CheckboxDefaults.colors(checkedColor = SahtiGreen)); Text(if (item.consentGiven) "Consentement actif" else "Consentement retiré", modifier = Modifier.padding(top = 12.dp)) }
                        }
                        if (item.status == "ACCEPTEE" && item.consentGiven && !active(item.type)) {
                            ChoiceField("Durée Premium", billing, listOf("MENSUEL" to "Mensuel · 20 TND", "ANNUEL" to "Annuel · 200 TND")) { billing = it }
                            Row { Checkbox(acceptedTerms, { acceptedTerms = it }, colors = CheckboxDefaults.colors(checkedColor = SahtiGreen)); Text("J’accepte le montant et les conditions.", modifier = Modifier.padding(top = 12.dp)) }
                            Button(enabled = acceptedTerms && !ui.loading, onClick = {
                                viewModel.startCheckout(CheckoutRequest(item.type, item.professionalId, billing, true))
                            }, colors = ButtonDefaults.buttonColors(containerColor = SahtiGreen)) { Text("Continuer vers le paiement") }
                        }
                    }
                    val canDuo = acceptedRequests.any { it.type == "COACH" } && acceptedRequests.any { it.type == "NUTRITIONNISTE" } && !active("COACH") && !active("NUTRITIONNISTE")
                    if (canDuo) {
                        Text("Formule Duo · Coach + nutrition", fontWeight = FontWeight.Bold, color = SahtiGreen)
                        ChoiceField("Durée", billing, listOf("MENSUEL" to "Mensuel · 35 TND", "ANNUEL" to "Annuel · 400 TND")) { billing = it }
                        Row { Checkbox(acceptedTerms, { acceptedTerms = it }, colors = CheckboxDefaults.colors(checkedColor = SahtiGreen)); Text("J’accepte les conditions de souscription.", modifier = Modifier.padding(top = 12.dp)) }
                        Button(enabled = acceptedTerms && !ui.loading, onClick = { viewModel.startCheckout(CheckoutRequest("DUO", null, billing, true)) }, colors = ButtonDefaults.buttonColors(containerColor = SahtiGreen)) { Text("Souscrire à la formule Duo") }
                    }
                }
                CareCard("Abonnements actifs", "Les services Premium débloquent les rendez-vous et les échanges avec votre professionnel.") {
                    val current = ui.subscriptions.filter { it.status == "ACTIF" && it.endDate >= LocalDate.now().toString() }
                    if (current.isEmpty()) Text("Aucun abonnement actif.", color = SahtiMuted)
                    current.forEach { Text("Premium ${it.service} · valable jusqu’au ${it.endDate}", color = SahtiGreen) }
                    Text("Aucun paiement réel n’est collecté dans cette simulation.", color = SahtiMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
            "Plans" -> CareCard("Mes plans personnalisés", "Les plans publiés par votre professionnel apparaîtront ici.") {
                if (ui.plans.isEmpty()) Text("Aucun plan pour le moment.", color = SahtiMuted)
                ui.plans.forEach { item -> Text("${item.title} · ${if (item.type == "SPORT") "Programme sportif" else "Plan nutritionnel"}\n${item.startsOn} – ${item.endsOn}\n${item.details}", modifier = Modifier.padding(vertical = 6.dp)) }
            }
            "Rendez-vous" -> CareCard("Demander un rendez-vous", "Choisissez un professionnel lié à une demande acceptée avec un abonnement actif.") {
                ChoiceField("Professionnel", professional?.toString().orEmpty(), appointmentRequests.mapNotNull { it.professionalId?.let { id -> id.toString() to (it.professionalName ?: "Professionnel") } }.distinctBy { it.first }) { professional = it.toLongOrNull(); time = ""; viewModel.clearAvailability() }
                SahtiDateField(date, { date = it; time = ""; viewModel.clearAvailability() }, "Date du rendez-vous", minToday = true)
                Button(enabled = professional != null && !ui.loading, onClick = { professional?.let { viewModel.loadAvailability(it, date) } }, colors = ButtonDefaults.buttonColors(containerColor = SahtiGreen)) { Text("Voir les disponibilités") }
                if (ui.availableTimes.isEmpty()) Text("Chargez les créneaux publiés pour cette date.", color = SahtiMuted)
                if (ui.availableTimes.isNotEmpty()) ChoiceField("Créneau", time, ui.availableTimes.map { it to it }) { time = it }
                ChoiceField("Format", mode, listOf("EN_LIGNE" to "En ligne", "PRESENTIEL" to "Présentiel")) { mode = it }
                OutlinedTextField(note, { note = it }, label = { Text("Note facultative") }, modifier = Modifier.fillMaxWidth())
                Button(enabled = professional != null && time.isNotBlank() && !ui.loading, onClick = { professional?.let { viewModel.book(AppointmentRequest(it, "${date}T${time}:00", mode, note.ifBlank { null })); note = "" } }, colors = ButtonDefaults.buttonColors(containerColor = SahtiGreen)) { Text("Envoyer la demande") }
                Text("Mes rendez-vous", fontWeight = FontWeight.Bold, color = SahtiGreen)
                ui.appointments.forEach { Text("${it.professionalName} · ${it.startsAt.replace('T', ' ')} · ${careStatus(it.status)} · ${if (it.mode == "EN_LIGNE") "En ligne" else "Présentiel"}") }
            }
            "Messages" -> CareCard("Messagerie sécurisée", "Échangez avec un professionnel associé à votre abonnement actif.") {
                ChoiceField("Conversation", professional?.toString().orEmpty(), allowedRequests.mapNotNull { it.professionalId?.let { id -> id.toString() to (it.professionalName ?: "Professionnel") } }.distinctBy { it.first }) { value ->
                    professional = value.toLongOrNull()
                    professional?.let(viewModel::loadMessages)
                }
                ui.messages.forEach { Text("${it.content}\n${it.sentAt.replace('T', ' ')}", modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) }
                OutlinedTextField(messageText, { messageText = it }, label = { Text("Votre message") }, modifier = Modifier.fillMaxWidth())
                Button(enabled = professional != null && messageText.isNotBlank() && !ui.loading, onClick = { professional?.let { viewModel.sendMessage(it, messageText); messageText = "" } }, colors = ButtonDefaults.buttonColors(containerColor = SahtiGreen)) { Text("Envoyer") }
            }
            "Réclamations" -> CareCard("Mes réclamations", "Envoyez un signalement à l’équipe SAHTI et suivez son traitement.") {
                ChoiceField("Sujet", category, listOf("RENDEZ_VOUS" to "Rendez-vous", "PLAN" to "Plan / accompagnement", "COMPORTEMENT" to "Comportement", "PAIEMENT" to "Paiement / abonnement", "AUTRE" to "Autre sujet")) { category = it }
                OutlinedTextField(reportText, { reportText = it.take(1000) }, label = { Text("Décrivez le problème (1000 caractères maximum)") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                Button(enabled = reportText.isNotBlank() && !ui.loading, onClick = { viewModel.submitReport(ReportRequest(category, null, reportText.trim())); reportText = "" }, colors = ButtonDefaults.buttonColors(containerColor = SahtiGreen)) { Text("Envoyer la réclamation") }
                ui.reports.forEach { Text("${it.category} · ${if (it.status == "TRAITE") "Traitée" else "En cours"}\n${it.createdAt.replace('T', ' ')}\n${it.details}", modifier = Modifier.padding(vertical = 6.dp)) }
            }
            "Notifications" -> CareCard("Mes notifications", "Retrouvez les nouvelles liées à votre accompagnement.") {
                if (ui.notifications.isEmpty()) Text("Aucune notification.", color = SahtiMuted)
                ui.notifications.forEach { item ->
                    Text("${item.title}\n${item.createdAt.replace('T', ' ')}\n${item.body}", modifier = Modifier.padding(vertical = 5.dp))
                    if (!item.read) TextButton(onClick = { viewModel.markNotificationRead(item.id) }) { Text("Marquer comme lue", color = SahtiGreen) }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun PaymentCheckoutScreen(
    checkout: CheckoutResponse,
    loading: Boolean,
    error: String,
    completed: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    var method by remember(checkout.paymentReference) { mutableStateOf("card") }
    var accepted by remember(checkout.paymentReference) { mutableStateOf(false) }
    val service = when (checkout.service) {
        "COACH" -> "Coaching sportif"
        "NUTRITIONNISTE" -> "Suivi nutritionnel"
        "DUO" -> "Formule Duo"
        else -> "Abonnement SAHTI"
    }
    val period = if (checkout.period == "ANNUEL") "Formule annuelle" else "Formule mensuelle"
    val green = Color(0xFF315B41)
    val muted = Color(0xFF798579)

    // ClientCareScreen is hosted inside the app's outer scroll column; avoid nesting a second verticalScroll here.
    Column(Modifier.fillMaxWidth().background(Color(0xFFF8F7F3)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = onCancel) { Text("‹  Retour aux suivis", color = green) }
        Text("MON ACCOMPAGNEMENT · COMMANDE ${checkout.paymentReference.takeLast(8).uppercase()}", color = muted, style = MaterialTheme.typography.labelSmall)
        Text(if (completed) "Abonnement activé" else "Finaliser votre abonnement", color = Color(0xFF244733), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        if (completed) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFA)), shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("✓  Confirmation", color = green, style = MaterialTheme.typography.titleLarge)
                    Text("La simulation est terminée. Aucun paiement réel n’a été effectué.", color = muted)
                    Text("$service · ${checkout.amountTnd} TND\nRéférence : ${checkout.paymentReference}", color = Color(0xFF244733))
                    Button(onClick = onCancel, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = green)) { Text("Continuer vers mes suivis") }
                }
            }
            return
        }
        Text("Vérifiez votre formule et choisissez le mode de simulation.", color = muted)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFA)), shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("1  ·  Mode de paiement", color = Color(0xFF244733), fontWeight = FontWeight.SemiBold)
                Text("Choisissez un moyen pour la simulation", color = muted, style = MaterialTheme.typography.bodySmall)
                listOf(
                    "card" to ("Carte bancaire" to "Simulation de carte"),
                    "edinar" to ("e-Dinar" to "Simulation e-Dinar"),
                ).forEach { (id, details) ->
                    val (title, description) = details
                    OutlinedButton(onClick = { method = id }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = green)) {
                        Text((if (method == id) "●  " else "○  ") + title + "  ·  " + description)
                    }
                }
                Text("Mode démonstration : aucune donnée bancaire n’est collectée et aucun débit réel ne sera effectué.", color = muted, style = MaterialTheme.typography.bodySmall)
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(accepted, { accepted = it }, colors = CheckboxDefaults.colors(checkedColor = green))
                    Text("J’accepte les conditions de souscription affichées sur la page précédente.", color = muted, style = MaterialTheme.typography.bodySmall)
                }
                Button(enabled = accepted && !loading, onClick = onConfirm, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = green)) {
                    if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White) else Text("Confirmer la simulation")
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFA)), shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("RÉCAPITULATIF", color = muted, style = MaterialTheme.typography.labelSmall)
                Text(service, color = Color(0xFF244733), fontWeight = FontWeight.Bold)
                Text(period, color = muted, style = MaterialTheme.typography.bodySmall)
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Abonnement"); Text("${checkout.amountTnd} TND") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Frais"); Text("0 TND") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total simulé", color = green, fontWeight = FontWeight.Bold); Text("${checkout.amountTnd} TND", color = green, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun CareCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SahtiCream)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = SahtiGreen, fontWeight = FontWeight.Bold)
            Text(subtitle, color = SahtiMuted, style = MaterialTheme.typography.bodySmall)
            content()
        }
    }
}

private fun careStatus(value: String) = when (value) {
    "EN_ATTENTE" -> "En attente"; "ACCEPTEE" -> "Acceptée"; "REFUSEE" -> "Refusée"; "DEMANDE" -> "Demandé"; "CONFIRMEE" -> "Confirmé"; "ANNULEE" -> "Annulé"; "TRAITE" -> "Traitée"; else -> value
}
