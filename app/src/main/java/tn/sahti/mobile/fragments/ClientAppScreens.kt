package tn.sahti.mobile.fragments

import tn.sahti.mobile.BuildConfig
import tn.sahti.mobile.R
import tn.sahti.mobile.api.*
import tn.sahti.mobile.repositories.SahtiRepository
import tn.sahti.mobile.models.*
import tn.sahti.mobile.viewmodels.*
import tn.sahti.mobile.utils.ChoiceField
import tn.sahti.mobile.utils.SahtiDateField

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.produceState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import kotlin.math.roundToInt
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.text.Normalizer
import java.util.Locale
import okhttp3.OkHttpClient

@Composable
internal fun SahtiApp() {
    val context = LocalContext.current.applicationContext
    val repository = remember { SahtiRepository(context) }
    val factory = remember(repository) { SahtiViewModelFactory(repository) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val journalViewModel: JournalViewModel = viewModel(factory = factory)
    val careViewModel: ClientCareViewModel = viewModel(factory = factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(colorScheme = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF214B39), onPrimary = Color.White, secondary = Color(0xFFC3A66B),
        background = Color(0xFFF4F3EE), surface = Color(0xFFFFFEFA), onSurface = Color(0xFF1D2B24),
        error = Color(0xFFA64B3F),
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (authState.token.isNullOrBlank()) {
                SignInScreen(authViewModel)
            } else {
                JournalScreen(journalViewModel, careViewModel, authViewModel::signOut)
            }
        }
    }
}

@Composable
private fun SignInScreen(viewModel: AuthViewModel) {
    val authState by viewModel.uiState.collectAsStateWithLifecycle()
    var registering by remember { mutableStateOf(false) }
    var recoveryToken by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var recoveryPasswordVisible by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().imePadding(), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Image(painterResource(R.drawable.sahti_nutrition), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Color(0x1A153528)))
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(18.dp),
            color = Color(0xB8FAF9F5),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 14.dp,
        ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
        Surface(modifier = Modifier.width(180.dp).height(88.dp), color = Color(0xFF315B41), shape = RoundedCornerShape(12.dp)) {
            Image(painterResource(R.drawable.sahti_logo_original), contentDescription = "SA7TI", modifier = Modifier.padding(8.dp), contentScale = ContentScale.Fit)
        }
        Spacer(Modifier.height(12.dp))
        Text("Votre équilibre, au quotidien", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF153528), fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        if (authState.recoveryStep > 0) {
            Text("Mot de passe oublié ?", style = MaterialTheme.typography.titleLarge, color = Color(0xFF214B39))
            if (authState.recoveryStep == 1) {
                Text("Entrez l’adresse e-mail de votre compte. Si elle existe, vous recevrez un code.", color = Color(0xFF68756D))
                OutlinedTextField(email, { email = it.trimStart() }, label = { Text("E-mail") }, trailingIcon = { if (!email.contains("@")) Text("@gmail.com", color = Color(0xFF68756D)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused && email.isNotBlank() && '@' !in email) email = "$email@gmail.com" })
                Text("Le code expire après 30 minutes. Vérifiez aussi vos courriers indésirables.", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
            } else if (authState.recoveryStep == 2) {
                Text("Saisissez le code reçu et choisissez un nouveau mot de passe.", color = Color(0xFF68756D))
                OutlinedTextField(recoveryToken, { recoveryToken = it }, label = { Text("Code de réinitialisation") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("Nouveau mot de passe") }, visualTransformation = if (recoveryPasswordVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { TextButton(onClick = { recoveryPasswordVisible = !recoveryPasswordVisible }) { Text(if (recoveryPasswordVisible) "Masquer" else "Voir") } }, modifier = Modifier.fillMaxWidth())
            } else Text("Mot de passe modifié avec succès. Vous pouvez vous connecter.", color = Color(0xFF214B39))
            if (authState.error.isNotBlank()) Text(authState.error, color = MaterialTheme.colorScheme.error)
            Button(enabled = !authState.loading && authState.recoveryStep < 3, onClick = {
                if (authState.recoveryStep == 1) viewModel.requestResetCode(email)
                else viewModel.resetPassword(recoveryToken, password)
            }, modifier = Modifier.fillMaxWidth()) { Text(if (authState.recoveryStep == 1) "Recevoir le code" else "Changer le mot de passe") }
            TextButton(onClick = viewModel::closeRecovery) { Text("Retour à la connexion") }
            return@Column
        }
        if (registering) {
            OutlinedTextField(firstName, { firstName = it }, label = { Text("Prénom") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(lastName, { lastName = it }, label = { Text("Nom") }, modifier = Modifier.fillMaxWidth())
            Text("Espace client : repas, activité et suivi au quotidien.", color = Color(0xFF68756D))
        }
        OutlinedTextField(email, { email = it.trimStart() }, label = { Text("E-mail") }, trailingIcon = { if (!email.contains("@")) Text("@gmail.com", color = Color(0xFF68756D)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused && email.isNotBlank() && '@' !in email) email = "$email@gmail.com" })
        OutlinedTextField(
            password,
            { password = it },
            label = { Text("Mot de passe") },
            visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { TextButton(onClick = { passwordVisible = !passwordVisible }) { Text(if (passwordVisible) "Masquer" else "Voir") } },
            modifier = Modifier.fillMaxWidth(),
        )
        if (registering) {
            OutlinedTextField(confirmPassword, { confirmPassword = it }, label = { Text("Confirmer le mot de passe") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Row { Checkbox(acceptedTerms, { acceptedTerms = it }); Text("J’accepte les CGU et la politique de confidentialité.", modifier = Modifier.padding(top = 12.dp)) }
        }
        if (authState.error.isNotBlank()) Text(authState.error, color = MaterialTheme.colorScheme.error)
        Button(
            enabled = !authState.loading,
            onClick = {
                if (registering) viewModel.register(lastName, firstName, email, password, confirmPassword, acceptedTerms)
                else viewModel.signIn(email, password)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (authState.loading) CircularProgressIndicator()
            else Text(if (registering) "Créer mon compte" else "Se connecter")
        }
        OutlinedButton(onClick = { registering = !registering; viewModel.clearError(); acceptedTerms = false }, modifier = Modifier.fillMaxWidth()) {
            Text(if (registering) "J’ai déjà un compte" else "Créer un compte")
        }
        if (!registering) TextButton(onClick = viewModel::openRecovery, modifier = Modifier.fillMaxWidth()) { Text("Mot de passe oublié ?", color = Color(0xFF214B39)) }
        Text("Les données sont associées à votre compte SA7TI.")
        }
        }
    }
}

@Composable
private fun JournalScreen(viewModel: JournalViewModel, careViewModel: ClientCareViewModel, onLogout: () -> Unit) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val careUi by careViewModel.uiState.collectAsStateWithLifecycle()
    var currentPage by remember { mutableStateOf("Accueil") }
    var profileSetupPending by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
    val foods = ui.foods
    val meals = ui.meals
    val activities = ui.activities
    val progress = ui.progress
    val profile = ui.profile
    var selectedFood by remember { mutableStateOf<Food?>(null) }
    var quantity by remember { mutableStateOf("100") }
    var mealType by remember { mutableStateOf("DEJEUNER") }
    var activityType by remember { mutableStateOf("Marche") }
    var duration by remember { mutableStateOf("30") }
    var intensity by remember { mutableStateOf("MODEREE") }
    var search by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf("") }
    val error = formError.ifBlank { ui.error }
    val loading = ui.loading
    val premiumActive = careUi.subscriptions.any { it.status == "ACTIF" && it.endDate >= java.time.LocalDate.now().toString() }
    var birthDate by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("FEMME") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("MAINTENIR") }
    var activityLevel by remember { mutableStateOf("SEDENTAIRE") }
    var preferences by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var targetWeight by remember { mutableStateOf("") }
    var lastPeriodStart by remember { mutableStateOf("") }
    var cycleLength by remember { mutableStateOf("28") }
    var periodDuration by remember { mutableStateOf("5") }
    val extras = ui.profileExtras
    val today = LocalDate.now()
    val formAge = remember(birthDate) { ageAt(birthDate) }
    val isChildProfile = formAge != null && formAge < 18
    val profileAge = profile?.birthDate?.let(::ageAt)
    val dashboardBmi = profile?.let { saved ->
        val heightCm = saved.heightCm ?: return@let null
        val weightKg = saved.weightKg ?: return@let null
        if ((profileAge ?: 18) < 18 || heightCm <= 0 || weightKg <= 0) null
        else weightKg / ((heightCm / 100.0) * (heightCm / 100.0))
    }
    val childDashboardBmi = profile?.let { saved ->
        val heightCm = saved.heightCm ?: return@let null
        val weightKg = saved.weightKg ?: return@let null
        if (profileAge == null || profileAge !in 2..17 || heightCm !in 70.0..220.0 || weightKg !in 5.0..200.0) null
        else weightKg / ((heightCm / 100.0) * (heightCm / 100.0))
    }
    val bmiLabel = dashboardBmi?.let { when { it < 18.5 -> "Insuffisance pondérale"; it < 25 -> "Corpulence normale"; it < 30 -> "Surpoids"; else -> "Obésité" } }
    val cycleEstimate = if (profile?.gender == "FEMME" && extras.lastPeriodStart.isNotBlank()) {
        estimateCycle(extras.lastPeriodStart, extras.cycleLength, extras.periodDuration)
    } else null
    fun saveClientProfile() {
        formError = ""
        if (profile == null) {
            formError = "Chargement du profil en cours. Patientez puis réessayez."
            return
        }
        val parsedBirthDate = runCatching { LocalDate.parse(birthDate) }.getOrNull()
        val age = parsedBirthDate?.let { Period.between(it, today).years }
        val child = age != null && age < 18
        val h = height.replace(',', '.').toDoubleOrNull()
        val w = weight.replace(',', '.').toDoubleOrNull()
        val hMin = if (child) 70.0 else 100.0
        val hMax = if (child) 220.0 else 230.0
        val wMin = if (child) 5.0 else 25.0
        val wMax = if (child) 200.0 else 350.0
        val target = targetWeight.replace(',', '.').toDoubleOrNull()
        val cycle = cycleLength.toIntOrNull()
        val period = periodDuration.toIntOrNull()
        val periodDate = lastPeriodStart.takeIf(String::isNotBlank)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        when {
            parsedBirthDate == null || parsedBirthDate.isBefore(today.minusYears(110)) || !parsedBirthDate.isBefore(today) -> formError = "Choisissez une date de naissance valide, antérieure à aujourd’hui et dans les 110 dernières années."
            child && gender !in setOf("FILLE", "GARCON") -> formError = "Choisissez fille ou garçon pour le repère de croissance enfant."
            !child && gender !in setOf("FEMME", "HOMME", "AUTRE") -> formError = "Choisissez une option de sexe valide."
            h == null || !h.isFinite() || h !in hMin..hMax -> formError = "La taille doit être comprise entre ${hMin.toInt()} et ${hMax.toInt()} cm."
            w == null || !w.isFinite() || w !in wMin..wMax -> formError = "Le poids doit être compris entre ${wMin.toInt()} et ${wMax.toInt()} kg."
            preferences.length > 500 || allergies.length > 500 -> formError = "Les préférences et allergies sont limitées à 500 caractères chacune."
            !child && goal !in setOf("PERDRE", "MAINTENIR", "PRENDRE") -> formError = "Choisissez un objectif valide."
            !child && gender == "FEMME" && (cycle == null || cycle !in 15..60 || period == null || period !in 1..10) -> formError = "La durée du cycle doit être de 15 à 60 jours et les règles de 1 à 10 jours."
            !child && gender == "FEMME" && lastPeriodStart.isNotBlank() && (periodDate == null || periodDate.isAfter(today)) -> formError = "Choisissez une date valide pour le début de vos dernières règles."
            !child && goal != "MAINTENIR" && targetWeight.isNotBlank() && (target == null || !target.isFinite() || target !in 25.0..350.0) -> formError = "Le poids objectif facultatif doit être compris entre 25 et 350 kg."
            else -> {
                val normalizedGoal = if (child) "MAINTENIR" else goal
                viewModel.saveProfileExtras(
                    profile?.email.orEmpty(),
                    ClientProfileExtras(
                        targetWeightKg = if (!child && normalizedGoal != "MAINTENIR") target else null,
                        lastPeriodStart = if (!child && gender == "FEMME") lastPeriodStart else "",
                        cycleLength = cycle ?: 28,
                        periodDuration = period ?: 5,
                    ),
                )
                viewModel.saveProfile(ProfileRequest(gender, birthDate, h!!, w!!, normalizedGoal, activityLevel, preferences.trim(), allergies.trim()))
            }
        }
    }
    var mealPhoto by remember { mutableStateOf<Bitmap?>(null) }
    val mealEstimation = ui.mealEstimation
    val scanning = ui.estimatingMeal
    val scanMessage = when {
        scanning -> "Analyse visuelle du plat en cours…"
        mealEstimation != null -> "${mealEstimation.name} · ${mealEstimation.note}"
        ui.error.isNotBlank() -> ui.error
        else -> "Prenez une photo pour identifier le plat et estimer sa valeur calorique."
    }
    val estimatedMealCalories = quantity.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }?.let { amount ->
        val caloriesPer100g = mealEstimation?.caloriesPer100g ?: selectedFood?.caloriesPer100g
        caloriesPer100g?.let { (it * amount / 100).roundToInt() }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap == null) {
            // Camera cancelled; keep the previous screen state.
        } else {
            mealPhoto = bitmap
            selectedFood = null
            viewModel.clearMealEstimation()
            quantity = "300"
            val bytes = java.io.ByteArrayOutputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
                output.toByteArray()
            }
            viewModel.estimateMeal(bytes)
        }
    }

    LaunchedEffect(date) { viewModel.refresh(date, search) }
    LaunchedEffect(Unit) { careViewModel.refresh() }
    LaunchedEffect(profile?.email) {
        profile?.email?.let(viewModel::loadProfileExtras)
    }
    LaunchedEffect(extras) {
        targetWeight = extras.targetWeightKg?.toString().orEmpty()
        lastPeriodStart = extras.lastPeriodStart
        cycleLength = extras.cycleLength.toString()
        periodDuration = extras.periodDuration.toString()
    }
    LaunchedEffect(profile) {
        profile?.let {
            birthDate = it.birthDate.orEmpty(); gender = it.gender ?: gender
            height = it.heightCm?.toString().orEmpty(); weight = it.weightKg?.toString().orEmpty()
            goal = it.goal ?: goal; activityLevel = it.activityLevel ?: activityLevel
            preferences = it.dietaryPreferences.orEmpty(); allergies = it.allergies.orEmpty()

            val incomplete = it.gender.isNullOrBlank() || it.birthDate.isNullOrBlank() ||
                it.heightCm == null || it.weightKg == null || it.goal.isNullOrBlank() ||
                it.activityLevel.isNullOrBlank()
            if (incomplete) {
                profileSetupPending = true
                currentPage = "Profil"
            } else if (profileSetupPending) {
                profileSetupPending = false
                currentPage = "Accueil"
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFFF9F8F3)) {
                listOf("Accueil" to "⌂", "Journal" to "◷", "Suivis" to "♡", "Recettes" to "♧", "Profil" to "◉").forEach { (page, symbol) ->
                    NavigationBarItem(
                        selected = currentPage == page,
                        onClick = {
                            currentPage = page
                        },
                        icon = { Text(symbol) },
                        label = { Text(page) },
                        alwaysShowLabel = true,
                    )
                }
            }
        },
    ) { scaffoldPadding ->
    Box(Modifier.fillMaxSize().padding(scaffoldPadding)) {
    Image(painterResource(R.drawable.sahti_nutrition), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = .12f)
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (currentPage == "Suivis") {
            ClientCareScreen(careViewModel)
            return@Column
        }
        if (currentPage == "Accueil") {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF315B41))) {
                Row(Modifier.fillMaxWidth().height(230.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(start = 18.dp, top = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("VOTRE BIEN-ÊTRE, AU QUOTIDIEN", color = Color(0xFFE8DDBF), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("Les bons choix.\nÀ votre rythme.", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Nutrition et mouvement dans un seul espace.", color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.bodySmall)
                        Text("✳ Zitouna · votre guide SA7TI", color = Color(0xFFFFE17A), style = MaterialTheme.typography.labelMedium)
                    }
                    Image(painterResource(R.drawable.sahti_girl), contentDescription = "Zitouna, guide nutrition SA7TI de la page d’accueil du site", modifier = Modifier.width(158.dp).height(230.dp), contentScale = ContentScale.Crop)
                }
            }
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF214B39))) {
                Column(Modifier.padding(20.dp)) {
                    Text("Bonjour, ${profile?.firstName ?: "bienvenue"} 👋", color = Color(0xFFF3EAD4), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Votre espace SA7TI · ${java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("EEEE d MMMM", java.util.Locale.FRENCH))}", color = Color.White.copy(alpha = .85f))
                }
            }
            if (profileAge != null && profileAge < 18) {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Mon repère de croissance", color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                        if (childDashboardBmi != null) Text("IMC indicatif · ${"%.1f".format(Locale.FRANCE, childDashboardBmi)} kg/m² · ${profileAge} ans", style = MaterialTheme.typography.titleLarge)
                        else Text("Le repère IMC enfant est calculé à partir de 2 ans, selon l’âge, la taille et le poids.", color = Color(0xFF68756D))
                        Text("Chez les enfants, l’IMC s’interprète selon l’âge et le sexe sur une courbe de croissance avec un professionnel.", color = Color(0xFF68756D))
                    }
                }
            } else if (dashboardBmi != null) {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Mon indice de masse corporelle", color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                        Text("${"%.1f".format(Locale.FRANCE, dashboardBmi)} kg/m²", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(bmiLabel.orEmpty(), color = if (bmiLabel == "Corpulence normale") Color(0xFF315B41) else Color(0xFF8B6540), fontWeight = FontWeight.SemiBold)
                        Text("Calcul basé sur ${profile?.heightCm} cm et ${profile?.weightKg} kg. Repère général, pas un diagnostic.", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (profile?.gender == "FEMME" && (profileAge ?: 18) >= 18) {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Mon cycle", style = MaterialTheme.typography.titleMedium, color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                            TextButton(onClick = { currentPage = "Profil" }) { Text("Modifier") }
                        }
                        if (cycleEstimate != null) {
                            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFEAF1E7)) {
                                Text("Jour ${cycleEstimate.cycleDay} · ${ChronoUnit.DAYS.between(LocalDate.now(), cycleEstimate.nextPeriod).coerceAtLeast(0)} jours avant les prochaines règles estimées", modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), color = Color(0xFF315B41), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            }
                            CycleTimeline(cycleEstimate, extras.periodDuration)
                            Text("Cycle estimé sur ${extras.cycleLength} jours · règles environ ${extras.periodDuration} jours.", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                        } else {
                            Text("Ajoutez le premier jour de vos dernières règles pour afficher une estimation.", color = Color(0xFF68756D))
                            OutlinedButton(onClick = { currentPage = "Profil" }) { Text("Compléter mon cycle") }
                        }
                        Text("Estimation indicative uniquement : les cycles varient.", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            progress?.let { p ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp)) {
                    Text("Aujourd’hui, en un coup d’œil", color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                    Text("${p.caloriesEstimated.toInt()} kcal", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("${p.mealEntries} repas · ${p.activeMinutes} min d’activité · ${p.activities} séances", color = Color(0xFF68756D))
                } }
            }
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Votre accompagnement", color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                Text("Envoyez une demande à un coach ou à un nutritionniste, puis suivez vos échanges et rendez-vous.", color = Color(0xFF68756D))
                Button(onClick = { currentPage = "Suivis" }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF214B39))) { Text("Mes suivis professionnels") }
            } }
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp)) {
                Text("Mon profil et mes objectifs", color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                Text("${if (profile?.goal == "PERDRE") "Perdre du poids" else if (profile?.goal == "PRENDRE") "Prendre du poids" else "Maintenir mon poids"} · ${profile?.weightKg?.let { "${it} kg" } ?: "Complétez vos informations"}", color = Color(0xFF68756D))
                extras.targetWeightKg?.let { Text("Poids objectif · ${it} kg", color = Color(0xFF68756D)) }
                TextButton(onClick = { currentPage = "Profil" }) { Text("Modifier mon profil", color = Color(0xFF214B39)) }
            } }
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF214B39))) { Text("Se déconnecter") }
            return@Column
        }
        if (currentPage == "Profil") {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mon profil et mes objectifs", style = MaterialTheme.typography.titleLarge, color = Color(0xFF214B39))
                    Text(if (profileSetupPending) "Terminez ces informations pour personnaliser votre espace et votre suivi SA7TI." else "Ces informations personnalisent votre espace SA7TI.", color = Color(0xFF68756D))
                    SahtiDateField(birthDate, { selected ->
                        birthDate = selected
                        val selectedAge = ageAt(selected)
                        if (selectedAge != null && selectedAge < 18) {
                            if (gender !in setOf("FILLE", "GARCON")) gender = "FILLE"
                            goal = "MAINTENIR"
                        } else if (gender in setOf("FILLE", "GARCON")) gender = "FEMME"
                    }, "Date de naissance", minDate = today.minusYears(110), maxDate = today.minusDays(1))
                    ChoiceField("${if (isChildProfile) "Sexe utilisé pour la courbe de croissance" else "Sexe utilisé pour les repères de santé"}", gender,
                        if (isChildProfile) listOf("FILLE" to "Fille", "GARCON" to "Garçon")
                        else listOf("FEMME" to "Femme", "HOMME" to "Homme", "AUTRE" to "Je préfère ne pas préciser")) { gender = it }
                    OutlinedTextField(height, { height = decimalInput(it, 3, 1) }, label = { Text("Taille · ${if (isChildProfile) "70–220" else "100–230"} cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(weight, { weight = decimalInput(it, 3, 1) }, label = { Text("Poids actuel · ${if (isChildProfile) "5–200" else "25–350"} kg") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    if (!isChildProfile) ChoiceField("Mon objectif", goal, listOf("PERDRE" to "Perdre du poids", "MAINTENIR" to "Maintenir mon poids", "PRENDRE" to "Prendre du poids")) { goal = it }
                    if (!isChildProfile && goal != "MAINTENIR") {
                        OutlinedTextField(targetWeight, { targetWeight = decimalInput(it, 3, 1) }, label = { Text("Mon poids objectif · kg (facultatif, 25–350)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    }
                    ChoiceField("Mon niveau d’activité", activityLevel, listOf("SEDENTAIRE" to "Sédentaire", "LEGER" to "Léger", "MODERE" to "Modéré", "INTENSE" to "Intense", "TRES_INTENSE" to "Très intense")) { activityLevel = it }
                    OutlinedTextField(preferences, { preferences = it.take(500) }, label = { Text("Préférences alimentaires · facultatif") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(allergies, { allergies = it.take(500) }, label = { Text("Allergies ou intolérances · facultatif") }, modifier = Modifier.fillMaxWidth())
                    if (!isChildProfile && gender == "FEMME") {
                        Card(shape = RoundedCornerShape(18.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFFF8F3F0))) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Mon cycle · facultatif", color = Color(0xFF214B39), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Ces informations peuvent être ajoutées plus tard pour afficher une estimation dans votre tableau de bord.", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                                SahtiDateField(lastPeriodStart, { lastPeriodStart = it }, "Premier jour des dernières règles", maxDate = today)
                                OutlinedTextField(cycleLength, { cycleLength = it.filter(Char::isDigit).take(2) }, label = { Text("Durée habituelle du cycle · 15–60 jours") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(periodDuration, { periodDuration = it.filter(Char::isDigit).take(2) }, label = { Text("Durée des règles · 1–10 jours") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    Button(enabled = !loading, onClick = {
                        saveClientProfile()
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF214B39))) { Text("Enregistrer le profil") }
                    Text("Pour modifier votre mot de passe, utilisez « Mot de passe oublié » à l’écran de connexion.", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onLogout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF214B39))) { Text("Se déconnecter") }
                }
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            return@Column
        }
        if (currentPage == "Recettes") {
            RecipeBrowser(viewModel)
            Button(onClick = { currentPage = "Accueil" }, modifier = Modifier.fillMaxWidth()) { Text("Retour à l’accueil") }
            return@Column
        }
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF214B39))) {
            Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("SA7TI", color = Color(0xFFF3EAD4), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text("Votre espace santé", color = Color.White.copy(alpha = .8f))
                }
                Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = .14f))) { Text("Quitter") }
            }
        }
        SahtiDateField(date, { date = it }, "Ma journée")
        if (loading) CircularProgressIndicator()
        progress?.let {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Aujourd’hui, en un coup d’œil", style = MaterialTheme.typography.titleMedium, color = Color(0xFF214B39))
                    Text("${it.caloriesEstimated.toInt()} kcal", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("${it.mealEntries} repas · ${it.activeMinutes} min d’activité · ${it.activities} séances", color = Color(0xFF68756D))
                }
            }
        }
        OutlinedButton(onClick = { currentPage = "Profil" }, modifier = Modifier.fillMaxWidth()) {
            Text("Modifier mon profil et mes objectifs")
        }

        Text("Mon journal", style = MaterialTheme.typography.titleLarge, color = Color(0xFF153528))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (premiumActive) "Scanner mon repas · Premium" else "Scan de repas · avantage Premium", style = MaterialTheme.typography.titleLarge, color = Color(0xFF214B39))
                Text(if (premiumActive) "L’IA analyse le plat en photo et estime ses calories. Ajustez la portion avant de l’ajouter au journal." else "Le scan de repas et son estimation nutritionnelle sont disponibles avec un abonnement Premium actif.", color = Color(0xFF68756D))
                if (premiumActive) Text("La photo est envoyée au serveur SA7TI puis au service d’analyse Gemini. Le résultat reste une estimation visuelle.", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                if (premiumActive) {
                    mealPhoto?.let { Image(bitmap = it.asImageBitmap(), contentDescription = "Photo du repas", modifier = Modifier.fillMaxWidth().aspectRatio(1.5f), contentScale = ContentScale.Crop) }
                    Button(onClick = { camera.launch(null) }, enabled = !scanning, modifier = Modifier.fillMaxWidth()) {
                        if (scanning) CircularProgressIndicator(color = Color.White) else Text(if (mealPhoto == null) "Prendre une photo" else "Reprendre la photo")
                    }
                    Text(scanMessage, color = if (ui.error.isNotBlank() && mealEstimation == null) MaterialTheme.colorScheme.error else Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                    if (mealPhoto != null && mealEstimation != null && estimatedMealCalories != null) {
                        Text("Estimation IA · ${mealEstimation.name} · ${quantity} g · ≈ $estimatedMealCalories kcal", color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                        Text("Confiance visuelle ${ (mealEstimation.confidence * 100).toInt() } %. ${mealEstimation.note}", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    Button(onClick = { currentPage = "Suivis" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF214B39))) { Text("Découvrir Premium") }
                }
            }
        }
        Text("Aliments et recettes", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(search, { search = it }, label = { Text("Rechercher un aliment tunisien") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
        Button(onClick = { viewModel.searchFoods(search) }, modifier = Modifier.fillMaxWidth()) { Text("Rechercher") }
        foods.forEach { food ->
                Card(
                modifier = Modifier.fillMaxWidth().clickable { selectedFood = food; viewModel.clearMealEstimation() },
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(food.name, style = MaterialTheme.typography.titleMedium)
                    Text("${food.category} · ≈ ${food.caloriesPer100g.toInt()} kcal / 100 g")
                    if (selectedFood?.id == food.id) Text("Sélectionné")
                }
            }
        }
        OutlinedTextField(quantity, { quantity = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, label = { Text("Quantité en grammes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        estimatedMealCalories?.let { Text("Estimation automatique de la portion : ≈ $it kcal") }
        ChoiceField("Type de repas", mealType, listOf("PETIT_DEJEUNER" to "Petit-déjeuner", "DEJEUNER" to "Déjeuner", "DINER" to "Dîner", "COLLATION" to "Collation")) { mealType = it }
        Button(onClick = {
            val food = selectedFood
            val aiFood = mealEstimation
            val amount = quantity.replace(',', '.').toDoubleOrNull()
            if ((food == null && aiFood == null) || amount == null || amount <= 0) {
                formError = "Analysez un repas ou choisissez un aliment et saisissez une quantité valide."
            } else {
                val request = if (food != null) MealRequest(foodId = food.id, type = mealType, date = date, quantityGrams = amount)
                else MealRequest(type = mealType, date = date, quantityGrams = amount, customFoodName = aiFood!!.name, customCaloriesPer100g = aiFood.caloriesPer100g)
                viewModel.addMeal(request, date)
            }
        }, enabled = selectedFood != null || (mealEstimation != null && estimatedMealCalories != null), modifier = Modifier.fillMaxWidth()) { Text("Ajouter au journal") }

        Text("Repas du jour", style = MaterialTheme.typography.titleLarge)
        meals.forEach { meal ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${meal.foodName} · ${meal.quantityGrams.toInt()} g · ${meal.caloriesEstimated.toInt()} kcal")
                Button(onClick = { viewModel.deleteMeal(meal.id, date) }) { Text("Retirer") }
            }
        }

        Text("Activité physique", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(activityType, { activityType = it }, label = { Text("Type d’exercice") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(duration, { duration = it.filter(Char::isDigit) }, label = { Text("Durée (minutes)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        ChoiceField("Intensité", intensity, listOf("FAIBLE" to "Faible", "MODEREE" to "Modérée", "ELEVEE" to "Élevée")) { intensity = it }
        Button(onClick = {
            val minutes = duration.toIntOrNull()
            if (activityType.isBlank() || minutes == null || minutes !in 1..1440) {
                formError = "Saisissez un exercice et une durée comprise entre 1 et 1 440 minutes."
            } else {
                viewModel.addActivity(ActivityRequest(activityType.trim(), date, minutes, intensity, ""), date)
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Ajouter l’activité") }
        activities.forEach { activity ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${activity.type} · ${activity.durationMinutes} min · ${activity.intensity}")
                Button(onClick = { viewModel.deleteActivity(activity.id, date) }) { Text("Retirer") }
            }
        }
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        Text("Calories indicatives, sans valeur de diagnostic médical.")
    }
    }
    }
}

@Composable
private fun RecipeCoverImage(imageUrl: String?, modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1.55f)) {
    val client = remember { OkHttpClient() }
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = imageUrl) {
        val address = imageUrl?.takeIf { it.isNotBlank() }?.let { raw ->
            when {
                raw.startsWith("http://localhost:8081") -> BuildConfig.API_BASE_URL.trimEnd('/') + raw.removePrefix("http://localhost:8081")
                raw.startsWith("/") -> BuildConfig.API_BASE_URL.trimEnd('/') + raw
                raw.startsWith("http://") || raw.startsWith("https://") -> raw
                else -> BuildConfig.API_BASE_URL.trimEnd('/') + "/" + raw.trimStart('/')
            }
        }
        value = address?.let { url ->
            withContext(Dispatchers.IO) {
                runCatching {
                    client.newCall(okhttp3.Request.Builder().url(url).build()).execute().use { response ->
                        if (response.isSuccessful) response.body?.byteStream()?.use { BitmapFactory.decodeStream(it) } else null
                    }
                }.getOrNull()
            }
        }
    }
    if (bitmap != null) {
        Image(bitmap!!.asImageBitmap(), contentDescription = "Photo de recette", modifier = modifier.clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
    } else {
        Box(modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFEAF0E6)), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("🍲", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun RecipeBrowser(viewModel: JournalViewModel) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    var category by remember { mutableStateOf("Tout") }
    var search by remember { mutableStateOf("") }
    var selectedRecipe by remember { mutableStateOf<RecipeCardModel?>(null) }
    LaunchedEffect(Unit) { viewModel.loadRecipes() }
    val categories = remember(ui.recipes) {
        (listOf("Tout", "Petit-déjeuner", "Entrée", "Plat", "Enfants") + ui.recipes.map { it.category }).distinct()
            .map { value -> value to if (value == "Tout") "Toutes les recettes" else value }
    }
    val searchTerms = remember(search) { search.normalizedForSearch().split(Regex("\\s+")).filter(String::isNotBlank) }
    val visible = remember(ui.recipes, category, searchTerms) {
        ui.recipes.filter { recipe ->
            (category == "Tout" || recipe.category.normalizedForSearch() == category.normalizedForSearch()) &&
                (searchTerms.isEmpty() || searchTerms.all { term ->
                    "${recipe.name} ${recipe.category} ${recipe.ingredients} ${recipe.description} ${recipe.instructions.orEmpty()}".normalizedForSearch().contains(term)
                })
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Recettes healthy", style = MaterialTheme.typography.titleLarge, color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
            TextButton(onClick = viewModel::loadRecipes, enabled = !ui.loading) { Text("Actualiser") }
        }
        Text("Des recettes publiées et des idées SA7TI accessibles à tous les clients.", color = Color(0xFF68756D))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Rechercher une recette") },
            placeholder = { Text("Ex. ojja, œufs, légumes…") },
            singleLine = true,
            supportingText = { Text(if (search.isBlank()) "Recherche par nom, catégorie, ingrédient ou préparation." else "${visible.size} résultat(s)") },
            trailingIcon = { if (search.isNotBlank()) TextButton(onClick = { search = "" }) { Text("Effacer") } },
            modifier = Modifier.fillMaxWidth(),
        )
        ChoiceField("Catégorie", category, categories) { category = it }
        if (ui.loading) CircularProgressIndicator()
        if (ui.error.isNotBlank()) Text(ui.error, color = MaterialTheme.colorScheme.error)
        if (!ui.loading && visible.isEmpty()) Text(if (ui.recipes.isEmpty()) "Aucune recette n’est disponible pour le moment." else "Aucune recette ne correspond. Effacez la recherche ou choisissez une autre catégorie.", color = Color(0xFF68756D))
        visible.forEach { recipe ->
            Card(Modifier.fillMaxWidth().clickable { selectedRecipe = recipe }, shape = RoundedCornerShape(18.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFFFFFEFA))) {
                Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    RecipeCoverImage(recipe.imageUrl, Modifier.size(92.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${recipe.category} · ${recipe.prepMinutes} min", color = Color(0xFF315B41), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(recipe.name, style = MaterialTheme.typography.titleMedium, color = Color(0xFF214B39), fontWeight = FontWeight.Bold, maxLines = 2)
                        Text(recipe.description, maxLines = 2, color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                        Text(recipe.caloriesPerPortion?.let { "≈ $it kcal / portion" } ?: "Calories à préciser", color = Color(0xFF68756D), style = MaterialTheme.typography.labelSmall)
                        Text("Voir le détail  →", color = Color(0xFF214B39), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
    selectedRecipe?.let { recipe ->
        AlertDialog(
            onDismissRequest = { selectedRecipe = null },
            title = { Text(recipe.name, color = Color(0xFF214B39), fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RecipeCoverImage(recipe.imageUrl)
                    Text("${recipe.category} · ${recipe.prepMinutes} min", color = Color(0xFF68756D))
                    recipe.caloriesPerPortion?.let { Text("≈ $it kcal par portion", color = Color(0xFF315B41), fontWeight = FontWeight.SemiBold) }
                    Text(recipe.description)
                    Text("Ingrédients", style = MaterialTheme.typography.titleMedium, color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                    Text(recipe.ingredients)
                    Text("Préparation", style = MaterialTheme.typography.titleMedium, color = Color(0xFF214B39), fontWeight = FontWeight.Bold)
                    Text(recipe.instructions?.takeIf { it.isNotBlank() } ?: "Instructions non renseignées.")
                }
            },
            confirmButton = { TextButton(onClick = { selectedRecipe = null }) { Text("Fermer") } },
            containerColor = Color(0xFFFFFEFA),
        )
    }
}

private data class CycleEstimate(
    val currentStart: LocalDate,
    val nextPeriod: LocalDate,
    val fertileStart: LocalDate,
    val ovulation: LocalDate,
    val cycleDay: Int,
)

@Composable
private fun CycleTimeline(estimate: CycleEstimate, periodDuration: Int) {
    val formatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH) }
    val items = listOf(
        "Règles" to (estimate.currentStart to "Début du cycle · environ $periodDuration jours"),
        "Fenêtre fertile" to (estimate.fertileStart to "Période estimée"),
        "Ovulation" to (estimate.ovulation to "Date estimée"),
        "Prochaines règles" to (estimate.nextPeriod to "Prochain cycle"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        items.forEachIndexed { index, (title, data) ->
            val (date, caption) = data
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.width(18.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    Box(Modifier.padding(top = 5.dp).size(if (index == 2) 12.dp else 10.dp).background(if (index == 2) Color(0xFFB77C69) else Color(0xFF66866D), CircleShape))
                    if (index < items.lastIndex) Box(Modifier.width(2.dp).weight(1f).background(Color(0xFFDCE6D9)))
                }
                Column(Modifier.padding(bottom = 15.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, color = Color(0xFF214B39), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("${date.format(formatter)} · $caption", color = Color(0xFF68756D), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private fun String.normalizedForSearch(): String = Normalizer.normalize(lowercase(Locale.ROOT), Normalizer.Form.NFD)
    .replace(Regex("\\p{Mn}+"), "")
    .replace("œ", "oe")
    .replace("æ", "ae")

private fun ageAt(date: String): Int? = runCatching {
    val birth = LocalDate.parse(date)
    val today = LocalDate.now()
    if (!birth.isBefore(today)) null else Period.between(birth, today).years
}.getOrNull()

private fun decimalInput(value: String, maxIntegerDigits: Int, maxFractionDigits: Int): String {
    val normalized = value.replace(',', '.')
    val separator = normalized.indexOf('.')
    val integer = (if (separator >= 0) normalized.substring(0, separator) else normalized)
        .filter(Char::isDigit).take(maxIntegerDigits)
    if (separator < 0) return integer
    val fraction = normalized.substring(separator + 1).filter(Char::isDigit).take(maxFractionDigits)
    return "$integer.$fraction"
}

private fun estimateCycle(lastPeriodStart: String, cycleLength: Int, periodDuration: Int): CycleEstimate? {
    if (cycleLength !in 15..60 || periodDuration !in 1..10) return null
    return runCatching {
    val today = LocalDate.now()
    var start = LocalDate.parse(lastPeriodStart)
    while (!start.plusDays(cycleLength.toLong()).isAfter(today)) {
        start = start.plusDays(cycleLength.toLong())
    }
    val next = start.plusDays(cycleLength.toLong())
    val ovulation = next.minusDays(14)
    CycleEstimate(
        currentStart = start,
        nextPeriod = next,
        fertileStart = ovulation.minusDays(5),
        ovulation = ovulation,
        cycleDay = (ChronoUnit.DAYS.between(start, today).toInt() + 1).coerceAtLeast(1),
    )
    }.getOrNull()
}

