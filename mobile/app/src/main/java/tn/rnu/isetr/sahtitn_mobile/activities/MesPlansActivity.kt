package tn.rnu.isetr.sahtitn_mobile.activities

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.R
import tn.rnu.isetr.sahtitn_mobile.adapters.PlanAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityMesPlansBinding
import tn.rnu.isetr.sahtitn_mobile.utils.PremiumGate
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.viewmodels.PlanViewModel

// BF19 / BF20 : plan alimentaire du nutritionniste et programme sportif du coach (Premium)
class MesPlansActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityMesPlansBinding
    private val planViewModel: PlanViewModel by viewModels { viewModelFactory }
    private val adapter = PlanAdapter()
    private var sportifAffiche = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!SessionManager(applicationContext).isPremium()) {
            PremiumGate.ouvrirPagePaiement(this, "Les plans personnalisés sont réservés aux abonnés Premium")
            finish()
            return
        }

        binding = ActivityMesPlansBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Mes plans"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.toggleType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                sportifAffiche = checkedId == R.id.btnProgrammeSportif
                charger()
            }
        }

        planViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        planViewModel.plansResult.observe(this) { result ->
            result.onSuccess { liste ->
                adapter.submitList(liste)
                binding.tvVide.text = if (sportifAffiche) {
                    "Votre coach ne vous a pas encore envoyé de programme sportif."
                } else {
                    "Votre nutritionniste ne vous a pas encore envoyé de plan alimentaire."
                }
                binding.tvVide.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
            }
            result.onFailure { gererErreur(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) charger()
    }

    private fun charger() {
        if (sportifAffiche) planViewModel.chargerProgrammesSportifs()
        else planViewModel.chargerPlansAlimentaires()
    }
}
