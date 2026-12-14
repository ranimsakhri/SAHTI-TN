package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.adapters.CreneauAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityPrendreRdvBinding
import tn.rnu.isetr.sahtitn_mobile.models.CreneauResponse
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousRequest
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.viewmodels.ProfessionnelViewModel
import tn.rnu.isetr.sahtitn_mobile.viewmodels.RendezVousViewModel

// BF18 : choix d'un créneau parmi les disponibilités du professionnel
class PrendreRendezVousActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityPrendreRdvBinding

    private val professionnelViewModel: ProfessionnelViewModel by viewModels { viewModelFactory }
    private val rendezVousViewModel: RendezVousViewModel by viewModels { viewModelFactory }

    private var creneauChoisi: CreneauResponse? = null

    private val adapter = CreneauAdapter { creneau ->
        creneauChoisi = creneau
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPrendreRdvBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Prendre rendez-vous"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val professionnelId = intent.getLongExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_ID, -1L)
        val nom = intent.getStringExtra(AccompagnementConstants.EXTRA_PROFESSIONNEL_NOM) ?: ""

        if (professionnelId == -1L) {
            finish()
            return
        }

        binding.tvProfessionnel.text = "Disponibilités de $nom"

        binding.recyclerCreneaux.layoutManager = LinearLayoutManager(this)
        binding.recyclerCreneaux.adapter = adapter

        professionnelViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        professionnelViewModel.creneauxResult.observe(this) { result ->
            result.onSuccess { creneaux ->
                adapter.submitList(creneaux)
                binding.tvVide.visibility = if (creneaux.isEmpty()) View.VISIBLE else View.GONE
            }
            result.onFailure { gererErreur(it) }
        }

        rendezVousViewModel.isLoading.observe(this) { chargement ->
            binding.btnConfirmer.isEnabled = !chargement
        }

        rendezVousViewModel.reservationResult.observe(this) { result ->
            result.onSuccess { rdv ->
                AlertDialog.Builder(this)
                    .setTitle("Rendez-vous réservé 📅")
                    .setMessage(
                        FormatUtils.jourComplet(rdv.date) + "\n" +
                                FormatUtils.heure(rdv.heureDebut) + " – " + FormatUtils.heure(rdv.heureFin) +
                                "\navec " + rdv.professionnelNom
                    )
                    .setCancelable(false)
                    .setPositiveButton("Voir mes rendez-vous") { _, _ ->
                        startActivity(Intent(this, RendezVousActivity::class.java))
                        finish()
                    }
                    .show()
            }
            result.onFailure {
                gererErreur(it)
                // Le créneau a pu être pris entre-temps : on rafraîchit la liste
                creneauChoisi = null
                professionnelViewModel.chargerCreneaux(professionnelId)
            }
        }

        binding.btnConfirmer.setOnClickListener {
            val creneau = creneauChoisi
            if (creneau == null) {
                Toast.makeText(this, "Choisissez un créneau", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val motif = binding.etMotif.text.toString().trim()
            rendezVousViewModel.reserver(
                RendezVousRequest(
                    creneauId = creneau.id,
                    motif = motif.ifEmpty { null }
                )
            )
        }

        professionnelViewModel.chargerCreneaux(professionnelId)
    }
}
