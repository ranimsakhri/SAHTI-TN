package tn.rnu.isetr.sahtitn_mobile.activities

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityHistoriqueBinding
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemJourHistoriqueBinding
import tn.rnu.isetr.sahtitn_mobile.models.HistoriqueResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.utils.PremiumGate
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.viewmodels.HistoriqueViewModel
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// Historique avancé et progression : calories consommées / dépensées jour par jour (Premium)
class HistoriqueActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityHistoriqueBinding
    private val historiqueViewModel: HistoriqueViewModel by viewModels { viewModelFactory }

    private var jours = 7

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!SessionManager(applicationContext).isPremium()) {
            PremiumGate.ouvrirPagePaiement(this, "L'historique avancé est réservé aux abonnés Premium")
            finish()
            return
        }

        binding = ActivityHistoriqueBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Historique & progression"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.togglePeriode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                jours = when (checkedId) {
                    binding.btn30Jours.id -> 30
                    binding.btn90Jours.id -> 90
                    else -> 7
                }
                historiqueViewModel.charger(jours)
            }
        }

        historiqueViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        historiqueViewModel.historiqueResult.observe(this) { result ->
            result.onSuccess { afficher(it) }
            result.onFailure { gererErreur(it) }
        }

        historiqueViewModel.charger(jours)
    }

    override fun onResume() {
        super.onResume()
        // Le journal a pu changer pendant que l'écran était en arrière-plan
        if (::binding.isInitialized) historiqueViewModel.charger(jours)
    }

    private fun afficher(h: HistoriqueResponse) {
        binding.tvPeriode.text =
            "Du ${FormatUtils.date(h.dateDebut)} au ${FormatUtils.date(h.dateFin)} • " +
                    "${h.joursAvecDonnees} jour(s) renseigné(s) sur ${h.nbJours}"

        binding.tvResume.text = buildString {
            append("🍽 Consommées : ").append(kcal(h.moyenneCaloriesConsommees)).append(" / jour en moyenne\n")
            append("🔥 Dépensées : ").append(kcal(h.moyenneCaloriesDepensees)).append(" / jour actif\n")
            append("⚖️ Bilan moyen : ").append(signe(h.moyenneBilan)).append(" / jour\n")
            append("🥗 ").append(h.totalRepas).append(" repas • 🏃 ")
                .append(h.totalActivites).append(" activités • ⏱ ")
                .append(h.totalMinutesActives).append(" min d'activité")
        }

        val infosProfil = mutableListOf<String>()
        h.poids?.let { infosProfil.add("Poids actuel : " + String.format(Locale.FRANCE, "%.1f kg", it)) }
        if (!h.objectif.isNullOrBlank()) infosProfil.add("Objectif : ${h.objectif}")
        binding.tvProfil.text = infosProfil.joinToString("\n")
        binding.tvProfil.visibility = if (infosProfil.isEmpty()) View.GONE else View.VISIBLE

        // Jours les plus récents d'abord ; les jours sans aucune saisie ne sont pas listés
        val avecDonnees = h.jours.filter { it.aDesDonnees }.sortedByDescending { it.date }
        binding.layoutJours.removeAllViews()
        binding.tvVide.visibility = if (avecDonnees.isEmpty()) View.VISIBLE else View.GONE

        val maximum = maxOf(
            1.0,
            avecDonnees.maxOfOrNull { it.caloriesConsommees } ?: 0.0,
            avecDonnees.maxOfOrNull { it.caloriesDepensees.toDouble() } ?: 0.0
        )

        avecDonnees.forEach { jour ->
            val item = ItemJourHistoriqueBinding.inflate(layoutInflater, binding.layoutJours, false)
            item.tvDateJour.text = FormatUtils.jourComplet(jour.date)
            item.tvBilanJour.text = "Bilan " + signe(jour.bilan)
            item.tvConsommees.text = "🍽 ${kcal(jour.caloriesConsommees)} • ${jour.nbRepas} repas"
            item.tvDepensees.text =
                "🔥 ${jour.caloriesDepensees} kcal • ${jour.nbActivites} activité(s) • ${jour.minutesActives} min"
            item.barConsommees.progress = (jour.caloriesConsommees / maximum * 100).roundToInt()
            item.barDepensees.progress = (jour.caloriesDepensees / maximum * 100).roundToInt()
            binding.layoutJours.addView(item.root)
        }
    }

    private fun kcal(valeur: Double) = "${valeur.roundToInt()} kcal"

    // "+250 kcal" / "-120 kcal"
    private fun signe(valeur: Double): String {
        val arrondi = valeur.roundToInt()
        return (if (arrondi > 0) "+" else if (arrondi < 0) "-" else "") + abs(arrondi) + " kcal"
    }
}
