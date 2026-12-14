package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.graphics.toColorInt
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityPlanIaBinding
import tn.rnu.isetr.sahtitn_mobile.models.AiPlanProposal
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.PremiumGate
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.viewmodels.PlanIaViewModel

// BF26 : proposition indicative de plan nutritionnel (Premium), à faire valider par un humain
class PlanIaActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityPlanIaBinding
    private val planIaViewModel: PlanIaViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!SessionManager(applicationContext).isPremium()) {
            PremiumGate.ouvrirPagePaiement(this, "Cette fonctionnalité est réservée aux abonnés Premium")
            finish()
            return
        }

        binding = ActivityPlanIaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Plan nutritionnel IA"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.btnGenerer.setOnClickListener { planIaViewModel.generer() }

        binding.btnValidation.setOnClickListener {
            startActivity(
                Intent(this, ProfessionnelsActivity::class.java)
                    .putExtra(AccompagnementConstants.EXTRA_TYPE, "NUTRITIONNISTE")
            )
        }

        planIaViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
            binding.btnGenerer.isEnabled = !chargement
        }

        planIaViewModel.propositionResult.observe(this) { result ->
            result.onSuccess { afficher(it) }
            result.onFailure { gererErreur(it) }
        }
    }

    private fun afficher(plan: AiPlanProposal) {
        binding.cardProposition.visibility = View.VISIBLE
        binding.tvCible.text = "Objectif : ${plan.caloriesCibles} kcal / jour"
        binding.tvSourcePlan.text =
            if (plan.source == "IA") "Proposition générée par l'IA SAHTI"
            else "Proposition générée selon votre profil"

        binding.layoutRepasPlan.removeAllViews()
        plan.repas.forEach { repas ->
            val vue = TextView(this).apply {
                text = "${libelle(repas.type)} • ${repas.calories} kcal\n${repas.description}"
                setTextColor("#263B2B".toColorInt())
                textSize = 14f
                setPadding(0, 8, 0, 8)
            }
            binding.layoutRepasPlan.addView(vue)
        }

        binding.tvConseilsIa.text = plan.conseils.joinToString("\n") { "💡 $it" }
        binding.tvAvertissementPlan.text = plan.avertissement
            ?: "Proposition indicative, sans valeur de prescription médicale."
        binding.btnValidation.visibility = if (plan.validationRecommandee) View.VISIBLE else View.GONE
    }

    private fun libelle(type: String) = when (type) {
        "PETIT_DEJEUNER" -> "Petit-déjeuner"
        "DEJEUNER" -> "Déjeuner"
        "DINER" -> "Dîner"
        "COLLATION" -> "Collation"
        else -> type
    }
}
