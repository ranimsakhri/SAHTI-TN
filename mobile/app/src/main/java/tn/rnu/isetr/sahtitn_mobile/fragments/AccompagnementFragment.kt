package tn.rnu.isetr.sahtitn_mobile.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import tn.rnu.isetr.sahtitn_mobile.activities.AbonnementActivity
import tn.rnu.isetr.sahtitn_mobile.activities.ConversationsActivity
import tn.rnu.isetr.sahtitn_mobile.activities.HistoriqueActivity
import tn.rnu.isetr.sahtitn_mobile.activities.MesDemandesActivity
import tn.rnu.isetr.sahtitn_mobile.activities.MesPlansActivity
import tn.rnu.isetr.sahtitn_mobile.activities.PlanIaActivity
import tn.rnu.isetr.sahtitn_mobile.activities.MonAbonnementActivity
import tn.rnu.isetr.sahtitn_mobile.activities.ProfessionnelsActivity
import tn.rnu.isetr.sahtitn_mobile.activities.RendezVousActivity
import tn.rnu.isetr.sahtitn_mobile.databinding.FragmentAccompagnementBinding
import tn.rnu.isetr.sahtitn_mobile.models.AbonnementResponse
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.utils.StatutUi
import tn.rnu.isetr.sahtitn_mobile.viewmodels.AbonnementViewModel
import tn.rnu.isetr.sahtitn_mobile.viewmodels.AccompagnementViewModelFactory

// BF05 : choix du type d'accompagnement
// BF07 : affichage de l'état de l'abonnement
class AccompagnementFragment : Fragment() {

    private var _binding: FragmentAccompagnementBinding? = null
    private val binding get() = _binding!!

    private lateinit var abonnementViewModel: AbonnementViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAccompagnementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val context = requireContext().applicationContext
        sessionManager = SessionManager(context)

        abonnementViewModel = ViewModelProvider(
            this,
            AccompagnementViewModelFactory(context)
        )[AbonnementViewModel::class.java]

        // Observer l'état de l'abonnement
        abonnementViewModel.abonnementResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { afficherAbonnement(it) }
            result.onFailure { erreur ->
                Toast.makeText(
                    requireContext(),
                    erreur.message ?: "Impossible de récupérer l'abonnement",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // BF05 : choix du type d'accompagnement
        binding.cardNutritionniste.setOnClickListener {
            choisirType(AccompagnementConstants.TYPE_NUTRITIONNISTE)
        }
        binding.cardCoach.setOnClickListener {
            choisirType(AccompagnementConstants.TYPE_COACH)
        }

        binding.btnAbonnement.setOnClickListener {
            if (sessionManager.isPremium()) {
                startActivity(Intent(requireContext(), MonAbonnementActivity::class.java))
            } else {
                startActivity(Intent(requireContext(), AbonnementActivity::class.java))
            }
        }

        // Raccourcis réservés aux abonnés Premium
        binding.btnMesDemandes.setOnClickListener {
            ouvrirSiPremium(MesDemandesActivity::class.java)
        }
        binding.btnMessagerie.setOnClickListener {
            ouvrirSiPremium(ConversationsActivity::class.java)
        }
        binding.btnRendezVous.setOnClickListener {
            ouvrirSiPremium(RendezVousActivity::class.java)
        }
        binding.btnMesPlans.setOnClickListener {
            ouvrirSiPremium(MesPlansActivity::class.java)
        }
        binding.btnHistorique.setOnClickListener {
            ouvrirSiPremium(HistoriqueActivity::class.java)
        }
        binding.btnPlanIa.setOnClickListener {
            ouvrirSiPremium(PlanIaActivity::class.java)
        }
        binding.btnMonAbonnement.setOnClickListener {
            startActivity(Intent(requireContext(), MonAbonnementActivity::class.java))
        }

        // Afficher l'état en cache en attendant la réponse du serveur
        mettreAJourVueSelonSession()
    }

    // Recharger l'état à chaque retour (souscription, annulation, expiration…)
    override fun onResume() {
        super.onResume()
        abonnementViewModel.chargerAbonnement()
    }

    private fun choisirType(type: String) {
        sessionManager.saveTypeAccompagnement(type)

        val cible = if (sessionManager.isPremium()) {
            ProfessionnelsActivity::class.java
        } else {
            AbonnementActivity::class.java
        }

        val intent = Intent(requireContext(), cible)
        intent.putExtra(AccompagnementConstants.EXTRA_TYPE, type)
        startActivity(intent)
    }

    private fun ouvrirSiPremium(cible: Class<*>) {
        if (sessionManager.isPremium()) {
            startActivity(Intent(requireContext(), cible))
        } else {
            Toast.makeText(
                requireContext(),
                "Réservé aux abonnés Premium",
                Toast.LENGTH_SHORT
            ).show()
            startActivity(Intent(requireContext(), AbonnementActivity::class.java))
        }
    }

    private fun afficherAbonnement(abo: AbonnementResponse) {
        StatutUi.appliquerAbonnement(binding.tvStatutAbonnement, abo.statut)

        when (abo.statut) {
            AccompagnementConstants.ABO_ACTIF -> {
                binding.tvAbonnementTitre.text = FormatUtils.libellePlan(abo.plan)
                binding.tvAbonnementDetail.text =
                    "Actif jusqu'au " + FormatUtils.date(abo.dateFin) + "."
                binding.btnAbonnement.text = "Gérer mon abonnement"
            }
            AccompagnementConstants.ABO_EXPIRE,
            AccompagnementConstants.ABO_ANNULE -> {
                binding.tvAbonnementTitre.text = "Abonnement terminé"
                binding.tvAbonnementDetail.text =
                    "Votre accès Premium a pris fin le " + FormatUtils.date(abo.dateFin) + "."
                binding.btnAbonnement.text = "Renouveler mon abonnement"
            }
            else -> {
                binding.tvAbonnementTitre.text = "Passez à Premium"
                binding.tvAbonnementDetail.text =
                    "Accédez aux nutritionnistes et coachs validés, à la messagerie et aux rendez-vous."
                binding.btnAbonnement.text = "Découvrir les offres Premium"
            }
        }

        mettreAJourVueSelonSession()
    }

    // Badge d'en-tête et raccourcis selon l'état Premium mis en cache
    private fun mettreAJourVueSelonSession() {
        val premium = sessionManager.isPremium()

        binding.tvBadgePremium.text = if (premium) "Premium ✓" else "Offre découverte"
        binding.layoutRaccourcis.visibility = if (premium) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
