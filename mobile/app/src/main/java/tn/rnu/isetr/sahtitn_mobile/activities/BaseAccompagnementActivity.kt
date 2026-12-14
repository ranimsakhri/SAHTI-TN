package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import tn.rnu.isetr.sahtitn_mobile.utils.PremiumRequiredException
import tn.rnu.isetr.sahtitn_mobile.viewmodels.AccompagnementViewModelFactory

// Base commune des écrans du Sprint 3 : factory des ViewModels + gestion des erreurs Premium
abstract class BaseAccompagnementActivity : AppCompatActivity() {

    protected val viewModelFactory: AccompagnementViewModelFactory by lazy {
        AccompagnementViewModelFactory(applicationContext)
    }

    // Erreur renvoyée par le backend : si l'accès Premium est requis, on propose l'abonnement
    protected fun gererErreur(erreur: Throwable) {
        if (erreur is PremiumRequiredException) {
            AlertDialog.Builder(this)
                .setTitle("Fonctionnalité Premium")
                .setMessage(
                    erreur.message
                        ?: "Cette fonctionnalité est réservée aux abonnés Premium."
                )
                .setPositiveButton("Voir les offres") { _, _ ->
                    startActivity(Intent(this, AbonnementActivity::class.java))
                }
                .setNegativeButton("Plus tard", null)
                .show()
        } else {
            Toast.makeText(
                this,
                erreur.message ?: "Une erreur est survenue",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
