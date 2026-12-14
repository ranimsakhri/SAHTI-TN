package tn.rnu.isetr.sahtitn_mobile.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.google.gson.Gson
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityAjouterRepasBinding
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemIngredientBinding
import tn.rnu.isetr.sahtitn_mobile.models.AiAnalysisResponse
import tn.rnu.isetr.sahtitn_mobile.models.CreateMealLogRequest
import tn.rnu.isetr.sahtitn_mobile.models.FoodDto
import tn.rnu.isetr.sahtitn_mobile.models.MealItemRequest
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.JournalRules
import tn.rnu.isetr.sahtitn_mobile.utils.PremiumGate
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager
import tn.rnu.isetr.sahtitn_mobile.viewmodels.FoodViewModel
import tn.rnu.isetr.sahtitn_mobile.viewmodels.MealViewModel
import java.util.Locale
import tn.rnu.isetr.sahtitn_mobile.models.MealLogResponse

// BF08 / BF10 : un repas = un plat composé d'ingrédients ; calories = somme des ingrédients.
// BF11 / BF12 : le scan (Premium) pré-remplit les ingrédients, que l'utilisateur corrige puis valide.
class AjouterRepasActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityAjouterRepasBinding
    private lateinit var sessionManager: SessionManager

    private val foodViewModel: FoodViewModel by viewModels { viewModelFactory }
    private val mealViewModel: MealViewModel by viewModels { viewModelFactory }

    // Ligne d'ingrédient du repas en cours de composition
    private data class Ligne(val food: FoodDto, var grammes: Double) {
        val calories: Double get() = food.caloriesPer100g * grammes / 100.0
    }

    private val lignes = mutableListOf<Ligne>()
    private var tousLesAliments: List<FoodDto> = emptyList()
    private var alimentsAffiches: List<FoodDto> = emptyList()

    private var source = AccompagnementConstants.SOURCE_MANUEL
    private var analysisId: Long? = null
    // Mode modification
    private var modeModification = false
    private var repasId: Long = -1L
    private var repasAModifier: tn.rnu.isetr.sahtitn_mobile.models.MealLogResponse? = null

    private val typesRepas = listOf("Petit-déjeuner", "Déjeuner", "Dîner", "Collation")
    private val typesBackend = listOf("PETIT_DEJEUNER", "DEJEUNER", "DINER", "COLLATION")

    private val scanLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val json = result.data?.getStringExtra(AccompagnementConstants.EXTRA_RESULTAT_IA)
            if (json != null) appliquerResultatIa(Gson().fromJson(json, AiAnalysisResponse::class.java))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAjouterRepasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(applicationContext)
        // Vérifier si l'activité est ouverte en mode modification
        modeModification = intent.getStringExtra("mode") == "modifier"

        if (modeModification) {
            repasId = intent.getLongExtra("repas_id", -1L)

            val repasJson = intent.getStringExtra("repas_json")

            if (repasId == -1L || repasJson.isNullOrBlank()) {
                Toast.makeText(
                    this,
                    "Impossible de récupérer le repas à modifier",
                    Toast.LENGTH_LONG
                ).show()
                finish()
                return
            }

            repasAModifier = Gson().fromJson(
                repasJson,
                MealLogResponse::class.java
            )
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.spinnerTypeRepas.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, typesRepas
        )

        configurerSelectionIngredient()
        observerViewModels()
        actualiserBadgeScan()

        // Zone de scan : Premium uniquement, sinon redirection vers le paiement
        binding.cardScanner.setOnClickListener {
            if (sessionManager.isPremium()) {
                scanLauncher.launch(Intent(this, ScanPlatActivity::class.java))
            } else {
                PremiumGate.ouvrirPagePaiement(
                    this, "Le scan de plat est réservé aux abonnés Premium"
                )
            }
        }

        binding.btnAjouterIngredient.setOnClickListener { ajouterIngredient() }
        binding.btnEnregistrerRepas.setOnClickListener { enregistrerRepas() }

        actualiserListe()
        foodViewModel.chargerAliments()
    }

    override fun onResume() {
        super.onResume()
        // L'utilisateur a peut-être souscrit entre-temps
        actualiserBadgeScan()
    }

    private fun actualiserBadgeScan() {
        val premium = sessionManager.isPremium()
        binding.tvBadgeScan.text = if (premium) "Premium ✓" else "Premium"
        binding.tvSousTitreScan.text = if (premium) {
            "Prenez une photo : les ingrédients et calories sont estimés"
        } else {
            "Réservé aux abonnés Premium — appuyez pour vous abonner"
        }
    }

    // ---------- Sélection catégorie / ingrédient ----------

    private fun configurerSelectionIngredient() {
        binding.spinnerCategorie.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                filtrerAliments(position)
            }

            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        binding.spinnerAliment.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                actualiserCaloriesIngredient()
            }

            override fun onNothingSelected(p: AdapterView<*>?) {
                actualiserCaloriesIngredient()
            }
        }

        binding.etQuantite.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {
                actualiserCaloriesIngredient()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filtrerAliments(positionCategorie: Int) {
        val categories = categoriesAffichees()
        val categorie = categories.getOrNull(positionCategorie)
        alimentsAffiches = if (positionCategorie <= 0 || categorie == null) {
            tousLesAliments
        } else {
            tousLesAliments.filter { it.category == categorie }
        }
        binding.spinnerAliment.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            alimentsAffiches.map { it.name }
        )
        actualiserCaloriesIngredient()
    }

    private fun categoriesAffichees(): List<String> =
        listOf("Toutes les catégories") + tousLesAliments.map { it.category }.distinct().sorted()

    private fun alimentSelectionne(): FoodDto? =
        alimentsAffiches.getOrNull(binding.spinnerAliment.selectedItemPosition)

    private fun lireQuantite(texte: CharSequence?): Double? =
        texte?.toString()?.trim()?.replace(",", ".")?.toDoubleOrNull()

    private fun actualiserCaloriesIngredient() {
        val aliment = alimentSelectionne()
        val quantite = lireQuantite(binding.etQuantite.text)
        binding.tvCaloriesIngredient.text =
            if (aliment != null && quantite != null && quantite > 0) {
                "Cet ingrédient : ${formater(aliment.caloriesPer100g * quantite / 100.0)} kcal"
            } else {
                "Cet ingrédient : 0 kcal"
            }
    }

    // ---------- Composition du repas ----------

    private fun ajouterIngredient() {
        val aliment = alimentSelectionne()
        if (aliment == null) {
            Toast.makeText(this, "Choisissez un ingrédient", Toast.LENGTH_SHORT).show()
            return
        }
        val quantite = lireQuantite(binding.etQuantite.text)
        if (quantite == null || quantite < 1 || quantite > 5000) {
            binding.etQuantite.error = "Saisissez une quantité entre 1 et 5000 g"
            binding.etQuantite.requestFocus()
            return
        }

        // Même ingrédient deux fois : on additionne les quantités
        val existante = lignes.firstOrNull { it.food.id == aliment.id }
        if (existante != null) {
            existante.grammes = minOf(existante.grammes + quantite, 5000.0)
        } else {
            lignes.add(Ligne(aliment, quantite))
        }

        binding.etQuantite.text?.clear()
        actualiserListe()
    }

    private fun modifierQuantite(ligne: Ligne) {
        val champ = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(formater(ligne.grammes))
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Quantité de ${ligne.food.name} (g)")
            .setView(champ)
            .setPositiveButton("OK") { _, _ ->
                val q = lireQuantite(champ.text)
                if (q != null && q in 1.0..5000.0) {
                    ligne.grammes = q
                    actualiserListe()
                } else {
                    Toast.makeText(this, "Quantité entre 1 et 5000 g", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun actualiserListe() {
        binding.layoutIngredients.removeAllViews()

        if (lignes.isEmpty()) {
            binding.layoutIngredients.addView(binding.tvIngredientsVide)
            binding.tvIngredientsVide.visibility = View.VISIBLE
        } else {
            lignes.forEach { ligne ->
                val item = ItemIngredientBinding.inflate(layoutInflater, binding.layoutIngredients, false)
                item.tvNomIngredient.text = ligne.food.name
                item.tvDetailIngredient.text =
                    "${formater(ligne.grammes)} g • ${formater(ligne.calories)} kcal"
                item.btnModifierIngredient.setOnClickListener { modifierQuantite(ligne) }
                item.btnSupprimerIngredient.setOnClickListener {
                    lignes.remove(ligne)
                    actualiserListe()
                }
                binding.layoutIngredients.addView(item.root)
            }
        }

        val total = lignes.sumOf { it.calories }
        binding.tvTotalCalories.text = "Total du repas : ${formater(total)} kcal"
        binding.tvDetailTotal.text = if (lignes.isEmpty()) {
            "Ajoutez les ingrédients pour calculer les calories."
        } else {
            "Somme des calories de ${lignes.size} ingrédient" + (if (lignes.size > 1) "s." else ".")
        }
    }

    // ---------- Résultat du scan (BF12 : correction avant validation) ----------

    private fun appliquerResultatIa(analyse: AiAnalysisResponse) {
        val parId = tousLesAliments.associateBy { it.id }
        val nouvelles = analyse.items.mapNotNull { item ->
            parId[item.foodId]?.let { Ligne(it, item.quantityGrams) }
        }
        if (nouvelles.isEmpty()) {
            Toast.makeText(this, "Aucun ingrédient reconnu : ajoutez-les manuellement", Toast.LENGTH_LONG).show()
            return
        }

        lignes.clear()
        lignes.addAll(nouvelles)
        source = AccompagnementConstants.SOURCE_IA
        analysisId = analyse.analysisId

        if (binding.etNomPlat.text.isNullOrBlank() && !analyse.dishName.isNullOrBlank()) {
            binding.etNomPlat.setText(analyse.dishName)
        }

        var info = "Estimation par IA — vérifiez les ingrédients et les quantités (✎ pour corriger, ✕ pour retirer) avant d'enregistrer."
        if (analyse.unrecognized.isNotEmpty()) {
            info += "\nNon reconnus, à ajouter à la main : " + analyse.unrecognized.joinToString(", ") + "."
        }
        binding.tvInfoIa.text = info
        binding.tvInfoIa.visibility = View.VISIBLE
        actualiserListe()
    }

    // ---------- Enregistrement ----------

    private fun enregistrerRepas() {
        val nom = binding.etNomPlat.text.toString().trim()
        if (nom.isEmpty()) {
            binding.etNomPlat.error = "Donnez un nom à votre plat"
            binding.etNomPlat.requestFocus()
            return
        }
        if (lignes.isEmpty()) {
            Toast.makeText(this, "Ajoutez au moins un ingrédient", Toast.LENGTH_SHORT).show()
            return
        }

        val type = typesBackend[binding.spinnerTypeRepas.selectedItemPosition]
        val request = CreateMealLogRequest(
            name = nom,
            type = type,
            date = JournalRules.aujourdhui().toString(),
            source = source,
            analysisId = if (source == AccompagnementConstants.SOURCE_IA) analysisId else null,
            items = lignes.map {
                MealItemRequest(it.food.id, it.grammes)
            }
        )

// Choisir entre ajout et modification
        if (modeModification) {
            mealViewModel.modifierRepas(repasId, request)
        } else {
            mealViewModel.ajouterRepas(request)
        }
    }

    private fun observerViewModels() {
        foodViewModel.foodsResult.observe(this) { result ->
            result.onSuccess { aliments ->
                tousLesAliments = aliments
                if (aliments.isEmpty()) {
                    Toast.makeText(this, "Aucun aliment disponible", Toast.LENGTH_LONG).show()
                }
                binding.spinnerCategorie.adapter = ArrayAdapter(
                    this, android.R.layout.simple_spinner_dropdown_item, categoriesAffichees()
                )
                filtrerAliments(0)
                if (modeModification) {
                    remplirFormulaireModification()
                }
            }
            result.onFailure { gererErreur(it) }
        }

        mealViewModel.operationResult.observe(this) { result ->
            result.onSuccess { message ->
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
            result.onFailure { gererErreur(it) }
        }

        mealViewModel.isLoading.observe(this) { chargement ->
            binding.btnEnregistrerRepas.isEnabled = !chargement
        }
    }
    private fun remplirFormulaireModification() {
        val repas = repasAModifier ?: return

        // Préremplir le nom du plat
        binding.etNomPlat.setText(repas.name)

        // Préremplir le type du repas
        val positionType = typesBackend.indexOf(repas.type)
        if (positionType >= 0) {
            binding.spinnerTypeRepas.setSelection(positionType)
        }

        // Conserver la source du repas (manuel ou IA)
        source = repas.source

        // Récupérer les ingrédients et leurs quantités
        lignes.clear()

        repas.items.forEach { ingredient ->
            val aliment = tousLesAliments.find {
                it.id == ingredient.foodId
            }

            if (aliment != null) {
                lignes.add(
                    Ligne(
                        food = aliment,
                        grammes = ingredient.quantityGrams
                    )
                )
            }
        }

        actualiserListe()
    }

    private fun formater(valeur: Double): String =
        if (valeur == Math.floor(valeur)) String.format(Locale.FRANCE, "%.0f", valeur)
        else String.format(Locale.FRANCE, "%.1f", valeur)
}
