package tn.rnu.isetr.sahtitn_mobile.activities

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityPaiementBinding
import tn.rnu.isetr.sahtitn_mobile.models.PLANS_DISPONIBLES
import tn.rnu.isetr.sahtitn_mobile.models.SouscriptionRequest
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.viewmodels.AbonnementViewModel

// BF06 : paiement SIMULÉ (aucune donnée bancaire réelle)
class PaiementActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityPaiementBinding

    private val abonnementViewModel: AbonnementViewModel by viewModels { viewModelFactory }

    private var plan: String = AccompagnementConstants.PLAN_MENSUEL
    private var type: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPaiementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Paiement"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        plan = intent.getStringExtra(AccompagnementConstants.EXTRA_PLAN)
            ?: AccompagnementConstants.PLAN_MENSUEL
        type = intent.getStringExtra(AccompagnementConstants.EXTRA_TYPE)

        val offre = PLANS_DISPONIBLES.first { it.code == plan }

        binding.tvRecapPlan.text = offre.libelle
        binding.tvRecapType.text = if (type != null) {
            "Accompagnement : " + FormatUtils.libelleType(type)
        } else {
            "Accès à tous les accompagnements"
        }
        binding.tvRecapMontant.text = FormatUtils.montant(offre.prix) + " " + offre.periode
        binding.btnPayer.text = "Payer " + FormatUtils.montant(offre.prix)

        abonnementViewModel.isLoading.observe(this) { chargement ->
            binding.btnPayer.isEnabled = !chargement
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        abonnementViewModel.souscriptionResult.observe(this) { result ->
            result.onSuccess { reponse ->
                val paiement = reponse.paiement

                if (paiement?.statut == AccompagnementConstants.PAIEMENT_REUSSI) {
                    AlertDialog.Builder(this)
                        .setTitle("Bienvenue dans SA7TI Premium 🎉")
                        .setMessage(
                            "Paiement simulé accepté" +
                                    (paiement?.reference?.let { " (réf. $it)" } ?: "") +
                                    ".\nVotre abonnement est actif."
                        )
                        .setCancelable(false)
                        .setPositiveButton("Continuer") { _, _ ->
                            setResult(Activity.RESULT_OK)
                            finish()
                        }
                        .show()
                } else {
                    Toast.makeText(
                        this,
                        reponse.message ?: "Le paiement a été refusé. Aucun abonnement n'a été activé.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            result.onFailure { gererErreur(it) }
        }

        binding.btnPayer.setOnClickListener {
            val simulerEchec = binding.rbEchec.isChecked
            abonnementViewModel.souscrire(
                SouscriptionRequest(
                    plan = plan,
                    typeAccompagnement = type,
                    simulerEchec = simulerEchec
                )
            )
        }
    }
}
