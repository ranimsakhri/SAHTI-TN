package tn.rnu.isetr.sahtitn_mobile.fragments

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import tn.rnu.isetr.sahtitn_mobile.activities.AjouterActiviteActivity
import tn.rnu.isetr.sahtitn_mobile.activities.AjouterRepasActivity
import tn.rnu.isetr.sahtitn_mobile.databinding.FragmentJournalBinding
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemActiviteBinding
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemRepasBinding
import tn.rnu.isetr.sahtitn_mobile.models.ActiviteResponse
import tn.rnu.isetr.sahtitn_mobile.models.MealLogResponse
import tn.rnu.isetr.sahtitn_mobile.utils.JournalRules
import tn.rnu.isetr.sahtitn_mobile.viewmodels.AccompagnementViewModelFactory
import tn.rnu.isetr.sahtitn_mobile.viewmodels.ActiviteViewModel
import tn.rnu.isetr.sahtitn_mobile.viewmodels.MealViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.google.gson.Gson

// Journal alimentaire et activités d'une journée.
// Règle : le jour courant est modifiable ; les jours passés sont en lecture seule.
class JournalFragment : Fragment() {

    private var _binding: FragmentJournalBinding? = null
    private val binding get() = _binding!!

    private lateinit var mealViewModel: MealViewModel
    private lateinit var activiteViewModel: ActiviteViewModel

    private var repas: List<MealLogResponse> = emptyList()
    private var activites: List<ActiviteResponse> = emptyList()

    private var dateSelectionnee: LocalDate = JournalRules.aujourdhui()

    // Tant que l'utilisateur n'a pas choisi une autre date, on suit le jour courant (passage de minuit)
    private var suivreAujourdhui = true

    private val formatDate = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRANCE)

    private val ajoutLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) chargerJournal()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = AccompagnementViewModelFactory(requireContext())
        mealViewModel = ViewModelProvider(this, factory)[MealViewModel::class.java]
        activiteViewModel = ViewModelProvider(this, factory)[ActiviteViewModel::class.java]

        binding.btnChoisirDate.setOnClickListener { choisirDate() }
        binding.btnRetourAujourdhui.setOnClickListener {
            suivreAujourdhui = true
            dateSelectionnee = JournalRules.aujourdhui()
            chargerJournal()
        }

        binding.btnAjouterRepas.setOnClickListener {
            if (JournalRules.estModifiable(dateSelectionnee)) {
                ajoutLauncher.launch(Intent(requireContext(), AjouterRepasActivity::class.java))
            }
        }
        binding.btnAjouterActivite.setOnClickListener {
            if (JournalRules.estModifiable(dateSelectionnee)) {
                ajoutLauncher.launch(Intent(requireContext(), AjouterActiviteActivity::class.java))
            }
        }

        mealViewModel.mealsResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { repas = it; afficherRepas(); afficherResume() }
            result.onFailure { toast(it.message ?: "Erreur de chargement des repas") }
        }
        mealViewModel.operationResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { toast(it) }
            result.onFailure { toast(it.message ?: "Opération impossible") }
        }
        activiteViewModel.activites.observe(viewLifecycleOwner) {
            activites = it
            afficherActivites()
            afficherResume()
        }
        activiteViewModel.message.observe(viewLifecycleOwner) { toast(it) }

        afficherEnTete()
    }

    override fun onResume() {
        super.onResume()
        if (suivreAujourdhui) dateSelectionnee = JournalRules.aujourdhui()
        chargerJournal()
    }

    private fun chargerJournal() {
        afficherEnTete()
        val iso = dateSelectionnee.toString()
        mealViewModel.chargerRepas(iso)
        activiteViewModel.recupererActivites(iso)
    }

    private fun choisirDate() {
        val d = dateSelectionnee
        val dialogue = DatePickerDialog(requireContext(), { _, annee, mois, jour ->
            dateSelectionnee = LocalDate.of(annee, mois + 1, jour)
            suivreAujourdhui = dateSelectionnee == JournalRules.aujourdhui()
            chargerJournal()
        }, d.year, d.monthValue - 1, d.dayOfMonth)
        dialogue.datePicker.maxDate = System.currentTimeMillis()   // pas de date future
        dialogue.show()
    }

    // ---------- Affichage ----------

    private fun afficherEnTete() {
        val modifiable = JournalRules.estModifiable(dateSelectionnee)
        val texte = dateSelectionnee.format(formatDate).replaceFirstChar { it.uppercase() }
        binding.tvDate.text = if (modifiable) "Aujourd'hui • $texte" else texte

        binding.cardLectureSeule.visibility = if (modifiable) View.GONE else View.VISIBLE
        binding.btnRetourAujourdhui.visibility = if (modifiable) View.GONE else View.VISIBLE
        binding.btnAjouterRepas.visibility = if (modifiable) View.VISIBLE else View.GONE
        binding.btnAjouterActivite.visibility = if (modifiable) View.VISIBLE else View.GONE

        binding.tvTitreRepas.text = if (modifiable) "Repas du jour" else "Repas de ce jour"
        binding.tvTitreActivites.text = if (modifiable) "Activités du jour" else "Activités de ce jour"
    }

    private fun afficherResume() {
        val consommees = repas.sumOf { it.totalCalories }
        val depensees = activites.sumOf { it.caloriesDepensees }
        binding.tvCalories.text = "${consommees.toInt()} kcal"
        binding.tvRepas.text = "${repas.size} repas"
        binding.tvCaloriesDepensees.text = "$depensees kcal"
        binding.tvBilan.text = "Bilan : ${(consommees - depensees).toInt()} kcal"
    }


    private fun afficherRepas() {
        binding.layoutListeRepas.removeAllViews()

        binding.tvListeRepasVide.visibility =
            if (repas.isEmpty()) View.VISIBLE else View.GONE

        repas.forEach { repasJour ->

            val item = ItemRepasBinding.inflate(
                layoutInflater,
                binding.layoutListeRepas,
                false
            )

            item.tvTypeRepas.text = libelleType(repasJour.type)
            item.tvNomRepas.text = repasJour.name

            item.tvBadgeIa.visibility =
                if (repasJour.source == "IA") View.VISIBLE else View.GONE

            item.tvIngredientsRepas.text =
                repasJour.items.joinToString("\n") {
                    "• ${it.foodName} — ${it.quantityGrams.toInt()} g (${it.calories.toInt()} kcal)"
                }

            item.tvCaloriesRepas.text =
                "Total : ${repasJour.totalCalories.toInt()} kcal"

            // Modification et suppression uniquement le jour même
            val modifiable = JournalRules.estModifiable(repasJour.date)

            item.btnModifierRepas.visibility =
                if (modifiable) View.VISIBLE else View.GONE

            item.btnSupprimerRepas.visibility =
                if (modifiable) View.VISIBLE else View.GONE

            // Bouton Modifier
            item.btnModifierRepas.setOnClickListener {
                val intent = Intent(
                    requireContext(),
                    AjouterRepasActivity::class.java
                )

                intent.putExtra("mode", "modifier")
                intent.putExtra("repas_id", repasJour.id)
                intent.putExtra("repas_json", Gson().toJson(repasJour))

                ajoutLauncher.launch(intent)
            }

            // Bouton Supprimer
            item.btnSupprimerRepas.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Supprimer ce repas ?")
                    .setMessage("« ${repasJour.name} » sera retiré de votre journal.")
                    .setPositiveButton("Supprimer") { _, _ ->
                        mealViewModel.supprimerRepas(
                            repasJour.id,
                            dateSelectionnee.toString()
                        )
                    }
                    .setNegativeButton("Annuler", null)
                    .show()
            }

            binding.layoutListeRepas.addView(item.root)
        }
    }


    private fun afficherActivites() {
        binding.layoutListeActivites.removeAllViews()
        binding.tvListeActivitesVide.visibility = if (activites.isEmpty()) View.VISIBLE else View.GONE

        activites.forEach { activite ->
            val item = ItemActiviteBinding.inflate(layoutInflater, binding.layoutListeActivites, false)
            item.tvNomActivite.text = activite.type
            item.tvDetailActivite.text = "${activite.duree} min • ${activite.caloriesDepensees} kcal"

            val modifiable = JournalRules.estModifiable(activite.dateEnregistrement)
            item.btnSupprimerActivite.visibility = if (modifiable) View.VISIBLE else View.GONE

            // Modification : uniquement pour les activités du jour (comme les repas)
            item.btnModifierActivite.visibility = if (modifiable) View.VISIBLE else View.GONE
            item.btnModifierActivite.setOnClickListener {
                val intent = Intent(requireContext(), AjouterActiviteActivity::class.java)
                intent.putExtra("mode", "modifier")
                intent.putExtra("activite_id", activite.id)
                intent.putExtra("activite_type", activite.type)
                intent.putExtra("activite_duree", activite.duree)
                ajoutLauncher.launch(intent)
            }
            item.btnSupprimerActivite.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Supprimer cette activité ?")
                    .setMessage("« ${activite.type} » sera retirée de votre journal.")
                    .setPositiveButton("Supprimer") { _, _ ->
                        activiteViewModel.supprimerActivite(activite.id, dateSelectionnee.toString())
                    }
                    .setNegativeButton("Annuler", null)
                    .show()
            }
            binding.layoutListeActivites.addView(item.root)
        }
    }

    private fun libelleType(type: String) = when (type) {
        "PETIT_DEJEUNER" -> "PETIT-DÉJEUNER"
        "DEJEUNER" -> "DÉJEUNER"
        "DINER" -> "DÎNER"
        "COLLATION" -> "COLLATION"
        else -> type
    }

    private fun toast(message: String) {
        if (isAdded) Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
