package tn.rnu.isetr.sahtitn_mobile.api

import android.content.Context
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager

object RetrofitClient {

    // Adresse du backend
    // home
    private const val BASE_URL = "http://192.168.8.101:8081/"

    // iset_rÃ©seau Etudiant
     //private const val BASE_URL = "http://172.16.19.235:8081/"

    // ih
    // private const val BASE_URL = "http://10.30.22.8:8081/"

    private lateinit var retrofit: Retrofit

    private var _authApi: AuthApi? = null
    val authApi: AuthApi
        get() = _authApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _profilApi: ProfilApi? = null
    val profilApi: ProfilApi
        get() = _profilApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _foodApi: FoodApi? = null
    val foodApi: FoodApi
        get() = _foodApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _mealApi: MealApi? = null
    val mealApi: MealApi
        get() = _mealApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _activiteApi: ActiviteApi? = null
    val activiteApi: ActiviteApi
        get() = _activiteApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _abonnementApi: AbonnementApi? = null
    val abonnementApi: AbonnementApi
        get() = _abonnementApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _professionnelApi: ProfessionnelApi? = null
    val professionnelApi: ProfessionnelApi
        get() = _professionnelApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _demandeApi: DemandeApi? = null
    val demandeApi: DemandeApi
        get() = _demandeApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _messagerieApi: MessagerieApi? = null
    val messagerieApi: MessagerieApi
        get() = _messagerieApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _rendezVousApi: RendezVousApi? = null
    val rendezVousApi: RendezVousApi
        get() = _rendezVousApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    // Sprint 4 : IA, plans, notifications
    private var _aiApi: AiApi? = null
    val aiApi: AiApi
        get() = _aiApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _planApi: PlanApi? = null
    val planApi: PlanApi
        get() = _planApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    private var _notificationApi: NotificationApi? = null
    val notificationApi: NotificationApi
        get() = _notificationApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    // Historique avancÃ© et progression
    private var _progressApi: ProgressApi? = null
    val progressApi: ProgressApi
        get() = _progressApi
            ?: throw IllegalStateException(
                "RetrofitClient n'est pas encore initialisÃ©"
            )

    fun init(context: Context, sessionManager: SessionManager) {

        // Ajouter automatiquement le JWT aux requÃªtes
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            // L'analyse d'une photo par l'IA peut prendre plusieurs secondes
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        // Configuration Retrofit
        retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // Initialisation des API
        _authApi = retrofit.create(AuthApi::class.java)
        _profilApi = retrofit.create(ProfilApi::class.java)
        _foodApi = retrofit.create(FoodApi::class.java)
        _mealApi = retrofit.create(MealApi::class.java)
        _activiteApi = retrofit.create(ActiviteApi::class.java)

        // Sprint 3 : accompagnement Premium
        _abonnementApi = retrofit.create(AbonnementApi::class.java)
        _professionnelApi = retrofit.create(ProfessionnelApi::class.java)
        _demandeApi = retrofit.create(DemandeApi::class.java)
        _messagerieApi = retrofit.create(MessagerieApi::class.java)
        _rendezVousApi = retrofit.create(RendezVousApi::class.java)

        // Sprint 4 : IA, plans, notifications
        _aiApi = retrofit.create(AiApi::class.java)
        _planApi = retrofit.create(PlanApi::class.java)
        _notificationApi = retrofit.create(NotificationApi::class.java)
        _progressApi = retrofit.create(ProgressApi::class.java)
    }
}
