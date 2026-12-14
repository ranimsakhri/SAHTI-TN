package tn.rnu.isetr.sahtitn_mobile.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityAbonnementBinding
import tn.rnu.isetr.sahtitn_mobile.models.PLANS_DISPONIBLES
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.utils.SessionManager

// BF06 : choix de l'abonnement mensuel / annuel
class AbonnementActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityAbonnementBinding

    private var planChoisi: String = AccompagnementConstants.PLAN_MENSUEL
    private var typeChoisi: String? = null

    private val paiementLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Paiement réussi : on propose directement de choisir un professionnel
            val intent = Intent(this, ProfessionnelsActivity::class.java)
            typeChoisi?.let { intent.putExtra(AccompagnementConstants.EXTRA_TYPE, it) }
            startActivity(intent)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAbonnementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Choisir mon abonnement"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        typeChoisi = intent.getStringExtra(AccompagnementConstants.EXTRA_TYPE)
            ?: SessionManager(applicationContext).getTypeAccompagnement()

        binding.tvTypeChoisi.text = if (typeChoisi != null) {
            "Accompagnement choisi : " + FormatUtils.libelleType(typeChoisi)
        } else {
            "Un abonnement Premium vous donne accès à tous les accompagnements."
        }

        // Afficher les prix
        val mensuel = PLANS_DISPONIBLES.first { it.code == AccompagnementConstants.PLAN_MENSUEL }
        val annuel = PLANS_DISPONIBLES.first { it.code == AccompagnementConstants.PLAN_ANNUEL }

        binding.tvPrixMensuel.text = FormatUtils.montant(mensuel.prix) + " " + mensuel.periode
        binding.tvDescMensuel.text = mensuel.description
        binding.tvPrixAnnuel.text = FormatUtils.montant(annuel.prix) + " " + annuel.periode
        binding.tvDescAnnuel.text = annuel.description

        binding.cardMensuel.setOnClickListener { selectionnerPlan(AccompagnementConstants.PLAN_MENSUEL) }
        binding.cardAnnuel.setOnClickListener { selectionnerPlan(AccompagnementConstants.PLAN_ANNUEL) }

        selectionnerPlan(planChoisi)

        binding.btnContinuer.setOnClickListener {
            val intent = Intent(this, PaiementActivity::class.java)
            intent.putExtra(AccompagnementConstants.EXTRA_PLAN, planChoisi)
            typeChoisi?.let { intent.putExtra(AccompagnementConstants.EXTRA_TYPE, it) }
            paiementLauncher.launch(intent)
        }
    }

    private fun selectionnerPlan(plan: String) {
        planChoisi = plan
        val epaisseur = (3 * resources.displayMetrics.density).toInt()

        binding.cardMensuel.strokeWidth =
            if (plan == AccompagnementConstants.PLAN_MENSUEL) epaisseur else 0
        binding.cardAnnuel.strokeWidth =
            if (plan == AccompagnementConstants.PLAN_ANNUEL) epaisseur else 0

        binding.btnContinuer.text = "Continuer avec " + FormatUtils.libellePlan(plan)
    }
}
