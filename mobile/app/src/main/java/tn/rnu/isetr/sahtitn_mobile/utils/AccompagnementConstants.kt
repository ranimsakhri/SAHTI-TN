package tn.rnu.isetr.sahtitn_mobile.utils

object AccompagnementConstants {

    // Clés des Intent
    const val EXTRA_TYPE = "type_accompagnement"
    const val EXTRA_PLAN = "plan_abonnement"
    const val EXTRA_PROFESSIONNEL_ID = "professionnel_id"
    const val EXTRA_PROFESSIONNEL_NOM = "professionnel_nom"
    const val EXTRA_CONVERSATION_ID = "conversation_id"
    const val EXTRA_CONVERSATION_NOM = "conversation_nom"

    // Types d'accompagnement (BF05)
    const val TYPE_NUTRITIONNISTE = "NUTRITIONNISTE"
    const val TYPE_COACH = "COACH"

    // Plans d'abonnement (BF06)
    const val PLAN_MENSUEL = "MENSUEL"
    const val PLAN_ANNUEL = "ANNUEL"

    // Statuts d'abonnement
    const val ABO_AUCUN = "AUCUN"
    const val ABO_ACTIF = "ACTIF"
    const val ABO_EXPIRE = "EXPIRE"
    const val ABO_ANNULE = "ANNULE"

    // Statuts de paiement
    const val PAIEMENT_REUSSI = "REUSSI"
    const val PAIEMENT_ECHOUE = "ECHOUE"

    // Statuts de demande
    const val DEMANDE_EN_ATTENTE = "EN_ATTENTE"
    const val DEMANDE_ACCEPTEE = "ACCEPTEE"
    const val DEMANDE_REFUSEE = "REFUSEE"
    const val DEMANDE_ANNULEE = "ANNULEE"

    // Statuts de rendez-vous
    const val RDV_EN_ATTENTE = "EN_ATTENTE"
    const val RDV_CONFIRME = "CONFIRME"
    const val RDV_ANNULE = "ANNULE"
    const val RDV_TERMINE = "TERMINE"

    // Code d'erreur renvoyé par le backend quand l'accès Premium est requis
    const val CODE_PREMIUM_REQUIS = "PREMIUM_REQUIRED"

    // Rôle de l'expéditeur côté client
    const val ROLE_CLIENT = "CLIENT"

    // Journal / IA (Sprint 4)
    const val EXTRA_RESULTAT_IA = "resultat_ia"
    const val SOURCE_MANUEL = "MANUAL"
    const val SOURCE_IA = "IA"
}
