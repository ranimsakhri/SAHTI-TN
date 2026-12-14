package tn.rnu.isetr.sahtitn_mobile.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import tn.rnu.isetr.sahtitn_mobile.repositories.AbonnementRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.ActiviteRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.AiRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.FoodRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.HistoriqueRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.MealRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.NotificationRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.PlanRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.DemandeRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.MessagerieRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.ProfessionnelRepository
import tn.rnu.isetr.sahtitn_mobile.repositories.RendezVousRepository
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager

// Factory commune aux ViewModels (journal, accompagnement Premium, IA, plans, notifications)
class AccompagnementViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext
    private val sessionManager = SessionManager(appContext)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return when {
            modelClass.isAssignableFrom(AbonnementViewModel::class.java) ->
                AbonnementViewModel(AbonnementRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(ProfessionnelViewModel::class.java) ->
                ProfessionnelViewModel(ProfessionnelRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(DemandeViewModel::class.java) ->
                DemandeViewModel(DemandeRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(MessagerieViewModel::class.java) ->
                MessagerieViewModel(MessagerieRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(RendezVousViewModel::class.java) ->
                RendezVousViewModel(RendezVousRepository(appContext, sessionManager)) as T

            // Journal alimentaire / activités (Sprint 2)
            modelClass.isAssignableFrom(FoodViewModel::class.java) ->
                FoodViewModel(FoodRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(MealViewModel::class.java) ->
                MealViewModel(MealRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(ActiviteViewModel::class.java) ->
                ActiviteViewModel(ActiviteRepository(appContext, sessionManager)) as T

            // IA, plans et notifications (Sprint 4)
            modelClass.isAssignableFrom(ScanViewModel::class.java) ->
                ScanViewModel(AiRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(PlanIaViewModel::class.java) ->
                PlanIaViewModel(AiRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(PlanViewModel::class.java) ->
                PlanViewModel(PlanRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(NotificationViewModel::class.java) ->
                NotificationViewModel(NotificationRepository(appContext, sessionManager)) as T

            modelClass.isAssignableFrom(HistoriqueViewModel::class.java) ->
                HistoriqueViewModel(HistoriqueRepository(appContext, sessionManager)) as T

            else -> throw IllegalArgumentException("ViewModel inconnu")
        }
    }
}
