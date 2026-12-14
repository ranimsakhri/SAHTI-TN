package tn.rnu.isetr.sahtitn_mobile.utils

import android.content.Context
import android.content.Intent
import android.widget.Toast
import tn.rnu.isetr.sahtitn_mobile.activities.AbonnementActivity

// Redirige un utilisateur non Premium vers le parcours d'abonnement
// (choix mensuel/annuel, puis page de paiement simulé).
object PremiumGate {

    fun ouvrirPagePaiement(context: Context, message: String? = null) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
        context.startActivity(Intent(context, AbonnementActivity::class.java))
    }
}
