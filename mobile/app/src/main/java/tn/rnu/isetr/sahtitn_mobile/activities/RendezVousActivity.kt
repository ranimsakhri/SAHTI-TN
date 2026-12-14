package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.adapters.RendezVousAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityListeBinding
import tn.rnu.isetr.sahtitn_mobile.viewmodels.RendezVousViewModel

// BF18 : liste et annulation des rendez-vous
class RendezVousActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityListeBinding

    private val rendezVousViewModel: RendezVousViewModel by viewModels { viewModelFactory }

    private val adapter = RendezVousAdapter { rdv ->
        AlertDialog.Builder(this)
            .setTitle("Annuler le rendez-vous ?")
            .setMessage("Le créneau sera de nouveau proposé aux autres clients.")
            .setPositiveButton("Annuler le rendez-vous") { _, _ ->
                rendezVousViewModel.annuler(rdv.id)
            }
            .setNegativeButton("Retour", null)
            .show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Mes rendez-vous"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.tvVide.text = "Aucun rendez-vous pour le moment."

        binding.btnAction.visibility = View.VISIBLE
        binding.btnAction.text = "Prendre un rendez-vous"
        binding.btnAction.setOnClickListener {
            startActivity(Intent(this, ProfessionnelsActivity::class.java))
        }

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        rendezVousViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        rendezVousViewModel.rendezVousResult.observe(this) { result ->
            result.onSuccess { liste ->
                adapter.submitList(liste)
                binding.tvVide.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
            }
            result.onFailure { gererErreur(it) }
        }

        rendezVousViewModel.annulationResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "Rendez-vous annulé", Toast.LENGTH_SHORT).show()
            }
            result.onFailure { gererErreur(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        rendezVousViewModel.chargerRendezVous()
    }
}
