package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityDemandeBinding
import tn.rnu.isetr.sahtitn_mobile.models.DemandeRequest
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.viewmodels.DemandeViewModel

// BF16 : demande d'accompagnement envoyée à un professionnel
class DemandeAccompagnementActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityDemandeBinding

    private val demandeViewModel: DemandeViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDemandeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Demande d'accompagnement"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val professionnelId = intent.getLongExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_ID, -1L)
        val nom = intent.getStringExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_NOM) ?: ""

        if (professionnelId == -1L) {
            finish()
            return
        }

        binding.tvDestinataire.text = "Demande à $nom"

        demandeViewModel.isLoading.observe(this) { chargement ->
            binding.btnEnvoyer.isEnabled = !chargement
        }

        demandeViewModel.envoiResult.observe(this) { result ->
            result.onSuccess {
                AlertDialog.Builder(this)
                    .setTitle("Demande envoyée ✅")
                    .setMessage(
                        "$nom recevra votre demande. Vous serez prévenu dès qu'elle sera acceptée, " +
                                "et pourrez alors échanger par messagerie et prendre rendez-vous."
                    )
                    .setCancelable(false)
                    .setPositiveButton("Voir mes demandes") { _, _ ->
                        startActivity(Intent(this, MesDemandesActivity::class.java))
                        finish()
                    }
                    .show()
            }
            result.onFailure { gererErreur(it) }
        }

        binding.btnEnvoyer.setOnClickListener {
            val objectif = binding.etObjectif.text.toString().trim()
            val message = binding.etMessage.text.toString().trim()

            if (objectif.isEmpty() || message.isEmpty()) {
                Toast.makeText(
                    this,
                    "Veuillez renseigner votre objectif et votre message",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            demandeViewModel.envoyerDemande(
                DemandeRequest(
                    professionnelId = professionnelId,
                    objectif = objectif,
                    message = message
                )
            )
        }
    }
}
