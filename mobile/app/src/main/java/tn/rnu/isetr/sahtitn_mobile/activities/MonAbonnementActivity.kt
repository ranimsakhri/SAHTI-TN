package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.adapters.PaiementAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityMonAbonnementBinding
import tn.rnu.isetr.sahtitn_mobile.models.AbonnementResponse
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.utils.StatutUi
import tn.rnu.isetr.sahtitn_mobile.viewmodels.AbonnementViewModel

// BF07 : gestion et affichage de l'état de l'abonnement + historique des paiements
class MonAbonnementActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityMonAbonnementBinding

    private val abonnementViewModel: AbonnementViewModel by viewModels { viewModelFactory }

    private val paiementAdapter = PaiementAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMonAbonnementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Mon abonnement"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.recyclerPaiements.layoutManager = LinearLayoutManager(this)
        binding.recyclerPaiements.adapter = paiementAdapter

        abonnementViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        abonnementViewModel.abonnementResult.observe(this) { result ->
            result.onSuccess { afficherAbonnement(it) }
            result.onFailure { gererErreur(it) }
        }

        abonnementViewModel.paiementsResult.observe(this) { result ->
            result.onSuccess { paiements ->
                paiementAdapter.submitList(paiements)
                binding.tvAucunPaiement.visibility =
                    if (paiements.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        abonnementViewModel.annulationResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "Abonnement annulé", Toast.LENGTH_SHORT).show()
                afficherAbonnement(it)
            }
            result.onFailure { gererErreur(it) }
        }

        binding.btnSouscrire.setOnClickListener {
            startActivity(Intent(this, AbonnementActivity::class.java))
        }

        binding.btnAnnulerAbonnement.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Annuler l'abonnement ?")
                .setMessage("Votre accès Premium restera valable jusqu'à la fin de la période déjà payée.")
                .setPositiveButton("Annuler l'abonnement") { _, _ ->
                    abonnementViewModel.annulerAbonnement()
                }
                .setNegativeButton("Garder Premium", null)
                .show()
        }
    }

    // Recharger à chaque retour sur l'écran (ex : après une souscription)
    override fun onResume() {
        super.onResume()
        abonnementViewModel.chargerAbonnement()
        abonnementViewModel.chargerPaiements()
    }

    private fun afficherAbonnement(abo: AbonnementResponse) {
        StatutUi.appliquerAbonnement(binding.tvStatut, abo.statut)

        val actif = abo.statut == AccompagnementConstants.ABO_ACTIF

        if (abo.statut == AccompagnementConstants.ABO_AUCUN) {
            binding.tvPlan.text = "Aucun abonnement"
            binding.tvMontant.text = "Passez à Premium pour être accompagné."
            binding.tvDates.text = ""
        } else {
            binding.tvPlan.text = FormatUtils.libellePlan(abo.plan)
            binding.tvMontant.text = FormatUtils.montant(abo.montant, abo.devise)
            binding.tvDates.text =
                "Début : " + FormatUtils.date(abo.dateDebut) +
                        "\nFin : " + FormatUtils.date(abo.dateFin)
        }

        binding.btnAnnulerAbonnement.visibility =
            if (actif && abo.renouvellementAuto) View.VISIBLE else View.GONE

        binding.btnSouscrire.visibility = if (actif) View.GONE else View.VISIBLE
        binding.btnSouscrire.text =
            if (abo.statut == AccompagnementConstants.ABO_AUCUN) "Souscrire à Premium"
            else "Renouveler mon abonnement"

        if (actif && !abo.renouvellementAuto) {
            binding.tvInfoAnnulation.visibility = View.VISIBLE
            binding.tvInfoAnnulation.text =
                "Abonnement résilié : l'accès reste valable jusqu'au " + FormatUtils.date(abo.dateFin) + "."
        } else {
            binding.tvInfoAnnulation.visibility = View.GONE
        }
    }
}
