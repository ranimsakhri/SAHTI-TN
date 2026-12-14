package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityScanPlatBinding
import tn.rnu.isetr.sahtitn_mobile.models.AiAnalysisResponse
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.ImageUtils
import tn.rnu.isetr.sahtitn_mobile.viewmodels.ScanViewModel
import java.io.File
import java.util.Locale

// BF11 : analyse d'une photo de plat par l'IA (Premium). Le résultat est une estimation :
// il est renvoyé à l'écran du repas où l'utilisateur le corrige puis le valide (BF12).
class ScanPlatActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityScanPlatBinding
    private val scanViewModel: ScanViewModel by viewModels { viewModelFactory }

    private var photoUri: Uri? = null
    private var cameraUri: Uri? = null
    private var resultat: AiAnalysisResponse? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) choisirPhoto(cameraUri)
    }

    private val galerieLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) choisirPhoto(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityScanPlatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Scanner mon plat"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        savedInstanceState?.getString(CLE_PHOTO)?.let { choisirPhoto(Uri.parse(it)) }

        binding.btnCamera.setOnClickListener { ouvrirCamera() }
        binding.btnGalerie.setOnClickListener { galerieLauncher.launch("image/*") }
        binding.btnAnalyser.setOnClickListener { lancerAnalyse() }

        binding.btnUtiliser.setOnClickListener {
            resultat?.let {
                setResult(RESULT_OK, Intent().putExtra(AccompagnementConstants.EXTRA_RESULTAT_IA, Gson().toJson(it)))
                finish()
            }
        }

        scanViewModel.isLoading.observe(this) { chargement ->
            binding.layoutChargement.visibility = if (chargement) View.VISIBLE else View.GONE
            binding.btnAnalyser.isEnabled = !chargement && photoUri != null
            binding.btnCamera.isEnabled = !chargement
            binding.btnGalerie.isEnabled = !chargement
        }

        scanViewModel.analyseResult.observe(this) { result ->
            result.onSuccess { afficherResultat(it) }
            result.onFailure { gererErreur(it) }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        photoUri?.let { outState.putString(CLE_PHOTO, it.toString()) }
    }

    private fun ouvrirCamera() {
        try {
            val dossier = File(cacheDir, "photos").apply { mkdirs() }
            val fichier = File(dossier, "plat_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", fichier)
            cameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Aucune application appareil photo disponible", Toast.LENGTH_LONG).show()
        }
    }

    private fun choisirPhoto(uri: Uri?) {
        if (uri == null) return
        photoUri = uri
        resultat = null
        binding.cardResultat.visibility = View.GONE
        binding.imgPlat.setImageURI(uri)
        binding.tvAucunePhoto.visibility = View.GONE
        binding.btnAnalyser.isEnabled = true
    }

    private fun lancerAnalyse() {
        val uri = photoUri ?: return
        binding.btnAnalyser.isEnabled = false

        lifecycleScope.launch {
            try {
                // Réduction/rotation hors du thread principal
                val fichier = withContext(Dispatchers.IO) { ImageUtils.preparerPourAnalyse(this@ScanPlatActivity, uri) }
                scanViewModel.analyser(fichier)
            } catch (e: Exception) {
                binding.btnAnalyser.isEnabled = true
                Toast.makeText(this@ScanPlatActivity, "Image illisible, choisissez-en une autre", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun afficherResultat(analyse: AiAnalysisResponse) {
        resultat = analyse

        if (analyse.items.isEmpty()) {
            binding.cardResultat.visibility = View.GONE
            Toast.makeText(
                this,
                "Aucun plat reconnu sur cette photo. Essayez une autre photo ou saisissez les ingrédients.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        binding.cardResultat.visibility = View.VISIBLE
        binding.tvPlatDetecte.text = analyse.dishName ?: "Plat détecté"

        val pourcent = (analyse.confidence * 100).toInt()
        val (fond, texte, libelle) = when {
            pourcent >= 75 -> Triple("#DCEFD9", "#1E4D3A", "Confiance élevée")
            pourcent >= 50 -> Triple("#FBEBB5", "#7A5B00", "Confiance moyenne")
            else -> Triple("#F6D4D1", "#8C1D18", "Confiance faible")
        }
        binding.tvConfiance.text = "$libelle : $pourcent %"
        binding.tvConfiance.backgroundTintList = android.content.res.ColorStateList.valueOf(fond.toColorInt())
        binding.tvConfiance.setTextColor(texte.toColorInt())

        binding.layoutResultatItems.removeAllViews()
        analyse.items.forEach { item ->
            val ligne = TextView(this).apply {
                text = "• ${item.foodName} — ${format(item.quantityGrams)} g (${format(item.calories)} kcal)"
                setTextColor("#263B2B".toColorInt())
                textSize = 14f
                setPadding(0, 4, 0, 4)
            }
            binding.layoutResultatItems.addView(ligne)
        }

        binding.tvTotalIa.text = "Estimation : ${format(analyse.totalCalories)} kcal"
        binding.tvAvertissementIa.text = analyse.disclaimer
            ?: "Estimation indicative : vérifiez les ingrédients et les quantités."
    }

    private fun format(v: Double) = String.format(Locale.FRANCE, "%.0f", v)

    companion object {
        private const val CLE_PHOTO = "photo_uri"
    }
}
