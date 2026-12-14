package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.adapters.DemandeAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityListeBinding
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.viewmodels.DemandeViewModel

// BF16 : suivi des demandes d'accompagnement
class MesDemandesActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityListeBinding

    private val demandeViewModel: DemandeViewModel by viewModels { viewModelFactory }

    private val adapter = DemandeAdapter(
        onAnnuler = { demande ->
            AlertDialog.Builder(this)
                .setTitle("Annuler la demande ?")
                .setMessage("Votre demande à ${demande.professionnelNom} sera annulée.")
                .setPositiveButton("Annuler la demande") { _, _ ->
                    demandeViewModel.annulerDemande(demande.id)
                }
                .setNegativeButton("Retour", null)
                .show()
        },
        onOuvrirConversation = { demande ->
            demande.conversationId?.let { conversationId ->
                val intent = Intent(this, ChatActivity::class.java)
                intent.putExtra(AccompagnementConstants.EXTRA_CONVERSATION_ID, conversationId)
                intent.putExtra(AccompagnementConstants.EXTRA_CONVERSATION_NOM, demande.professionnelNom)
                startActivity(intent)
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Mes demandes"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.tvVide.text = "Vous n'avez pas encore envoyé de demande d'accompagnement."

        binding.btnAction.visibility = View.VISIBLE
        binding.btnAction.text = "Trouver un professionnel"
        binding.btnAction.setOnClickListener {
            startActivity(Intent(this, ProfessionnelsActivity::class.java))
        }

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        demandeViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        demandeViewModel.demandesResult.observe(this) { result ->
            result.onSuccess { liste ->
                adapter.submitList(liste)
                binding.tvVide.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
            }
            result.onFailure { gererErreur(it) }
        }

        demandeViewModel.annulationResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "Demande annulée", Toast.LENGTH_SHORT).show()
            }
            result.onFailure { gererErreur(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        demandeViewModel.chargerDemandes()
    }
}
