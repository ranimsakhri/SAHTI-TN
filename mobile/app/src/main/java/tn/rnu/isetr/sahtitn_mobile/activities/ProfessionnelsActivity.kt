package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.adapters.ProfessionnelAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityProfessionnelsBinding
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.viewmodels.ProfessionnelViewModel

// BF15 : recherche de professionnels validés (nutritionnistes / coachs)
class ProfessionnelsActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityProfessionnelsBinding

    private val professionnelViewModel: ProfessionnelViewModel by viewModels { viewModelFactory }

    private val adapter = ProfessionnelAdapter { professionnel ->
        val intent = Intent(this, ProfessionnelDetailActivity::class.java)
        intent.putExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_ID, professionnel.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProfessionnelsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Nos professionnels"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        // Type présélectionné (choix fait à l'écran Accompagnement)
        val typeInitial = intent.getStringExtra(AccompagnementConstants.EXTRA_TYPE)
            ?: SessionManager(applicationContext).getTypeAccompagnement()

        when (typeInitial) {
            AccompagnementConstants.TYPE_NUTRITIONNISTE -> binding.chipNutritionnistes.isChecked = true
            AccompagnementConstants.TYPE_COACH -> binding.chipCoachs.isChecked = true
            else -> binding.chipTous.isChecked = true
        }

        professionnelViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        professionnelViewModel.professionnelsResult.observe(this) { result ->
            result.onSuccess { liste ->
                adapter.submitList(liste)
                binding.tvVide.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
            }
            result.onFailure {
                adapter.submitList(emptyList())
                gererErreur(it)
            }
        }

        binding.btnRechercher.setOnClickListener { lancerRecherche() }
        binding.etRecherche.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                lancerRecherche()
                true
            } else {
                false
            }
        }
        binding.chipGroupType.setOnCheckedStateChangeListener { _, _ -> lancerRecherche() }

        lancerRecherche()
    }

    private fun typeSelectionne(): String? {
        return when (binding.chipGroupType.checkedChipId) {
            binding.chipNutritionnistes.id -> AccompagnementConstants.TYPE_NUTRITIONNISTE
            binding.chipCoachs.id -> AccompagnementConstants.TYPE_COACH
            else -> null
        }
    }

    private fun lancerRecherche() {
        val recherche = binding.etRecherche.text.toString().trim()
        professionnelViewModel.rechercher(typeSelectionne(), recherche)
    }
}
