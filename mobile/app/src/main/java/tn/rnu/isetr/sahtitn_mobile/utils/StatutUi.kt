package tn.rnu.isetr.sahtitn_mobile.utils

import android.content.res.ColorStateList
import android.widget.TextView
import androidx.core.content.ContextCompat
import tn.rnu.isetr.sahtitn_mobile.R

// Affiche un statut sous forme de pastille colorée (cohérente avec le thème SA7TI).
object StatutUi {

    private enum class Ton { OK, ATTENTE, KO, NEUTRE }

    fun appliquerAbonnement(vue: TextView, statut: String?) {
        when (statut) {
            AccompagnementConstants.ABO_ACTIF -> appliquer(vue, "Actif", Ton.OK)
            AccompagnementConstants.ABO_EXPIRE -> appliquer(vue, "Expiré", Ton.KO)
            AccompagnementConstants.ABO_ANNULE -> appliquer(vue, "Annulé", Ton.KO)
            else -> appliquer(vue, "Aucun abonnement", Ton.NEUTRE)
        }
    }

    fun appliquerPaiement(vue: TextView, statut: String?) {
        when (statut) {
            AccompagnementConstants.PAIEMENT_REUSSI -> appliquer(vue, "Réussi", Ton.OK)
            AccompagnementConstants.PAIEMENT_ECHOUE -> appliquer(vue, "Refusé", Ton.KO)
            else -> appliquer(vue, "En attente", Ton.ATTENTE)
        }
    }

    fun appliquerDemande(vue: TextView, statut: String?) {
        when (statut) {
            AccompagnementConstants.DEMANDE_ACCEPTEE -> appliquer(vue, "Acceptée", Ton.OK)
            AccompagnementConstants.DEMANDE_REFUSEE -> appliquer(vue, "Refusée", Ton.KO)
            AccompagnementConstants.DEMANDE_ANNULEE -> appliquer(vue, "Annulée", Ton.NEUTRE)
            else -> appliquer(vue, "En attente", Ton.ATTENTE)
        }
    }

    fun appliquerRendezVous(vue: TextView, statut: String?) {
        when (statut) {
            AccompagnementConstants.RDV_CONFIRME -> appliquer(vue, "Confirmé", Ton.OK)
            AccompagnementConstants.RDV_ANNULE -> appliquer(vue, "Annulé", Ton.KO)
            AccompagnementConstants.RDV_TERMINE -> appliquer(vue, "Terminé", Ton.NEUTRE)
            else -> appliquer(vue, "En attente", Ton.ATTENTE)
        }
    }

    private fun appliquer(vue: TextView, texte: String, ton: Ton) {
        val (fond, couleurTexte) = when (ton) {
            Ton.OK -> Pair(R.color.badge_ok_bg, R.color.badge_ok_text)
            Ton.ATTENTE -> Pair(R.color.badge_wait_bg, R.color.badge_wait_text)
            Ton.KO -> Pair(R.color.badge_ko_bg, R.color.badge_ko_text)
            Ton.NEUTRE -> Pair(R.color.badge_neutral_bg, R.color.badge_neutral_text)
        }
        val contexte = vue.context
        vue.text = texte
        vue.setBackgroundResource(R.drawable.bg_badge)
        vue.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(contexte, fond))
        vue.setTextColor(ContextCompat.getColor(contexte, couleurTexte))
    }
}
