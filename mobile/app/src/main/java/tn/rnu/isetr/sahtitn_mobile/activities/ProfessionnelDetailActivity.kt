package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityProfessionnelDetailBinding
import tn.rnu.isetr.sahtitn_mobile.models.ProfessionnelResponse
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.viewmodels.ProfessionnelViewModel

// BF15 : fiche d'un professionnel + accès à la demande (BF16) et au rendez-vous (BF18)
class ProfessionnelDetailActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityProfessionnelDetailBinding

    private val professionnelViewModel: ProfessionnelViewModel by viewModels { viewModelFactory }

    private var professionnel: ProfessionnelResponse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProfessionnelDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Profil du professionnel"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val id = intent.getLongExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_ID, -1L)
        if (id == -1L) {
            finish()
            return
        }

        professionnelViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        professionnelViewModel.detailResult.observe(this) { result ->
            result.onSuccess { afficher(it) }
            result.onFailure { gererErreur(it) }
        }

        binding.btnDemande.setOnClickListener {
            professionnel?.let { pro ->
                val intent = Intent(this, DemandeAccompagnementActivity::class.java)
                intent.putExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_ID, pro.id)
                intent.putExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_NOM, pro.nomComplet)
                startActivity(intent)
            }
        }

        binding.btnRendezVous.setOnClickListener {
            professionnel?.let { pro ->
                val intent = Intent(this, PrendreRendezVousActivity::class.java)
                intent.putExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_ID, pro.id)
                intent.putExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_NOM, pro.nomComplet)
                startActivity(intent)
            }
        }

        professionnelViewModel.chargerDetail(id)
    }

    private fun afficher(pro: ProfessionnelResponse) {
        professionnel = pro

        binding.tvInitiales.text = FormatUtils.initiales(pro.nomComplet)
        binding.tvNom.text = pro.nomComplet
        binding.tvType.text = FormatUtils.libelleType(pro.type)

        val infos = mutableListOf<String>()
        if (!pro.ville.isNullOrBlank()) infos.add("📍 ${pro.ville}")
        pro.anneesExperience?.let { infos.add("🎓 $it ans d'expérience") }
        pro.tarifConsultation?.let { infos.add("💰 " + FormatUtils.montant(it) + " / séance") }
        pro.noteMoyenne?.let { infos.add("⭐ " + String.format(java.util.Locale.FRANCE, "%.1f / 5", it)) }
        binding.tvInfos.text = infos.joinToString("\n")

        binding.tvSpecialites.text = pro.specialites ?: "Non renseignées"
        binding.tvBio.text = pro.bio ?: "Ce professionnel n'a pas encore renseigné sa présentation."
    }
}
