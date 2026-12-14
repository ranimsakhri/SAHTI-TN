package tn.rnu.isetr.sahtitn_mobile.utils

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatUtils {

    private val FR: Locale = Locale.FRENCH

    // "2026-11-22" -> "22 nov. 2026"
    fun date(iso: String?): String {
        if (iso.isNullOrBlank()) return "—"
        return try {
            LocalDate.parse(iso.take(10))
                .format(DateTimeFormatter.ofPattern("d MMM yyyy", FR))
        } catch (e: Exception) {
            iso
        }
    }

    // "2026-11-23" -> "lundi 23 novembre"
    fun jourComplet(iso: String?): String {
        if (iso.isNullOrBlank()) return "—"
        return try {
            LocalDate.parse(iso.take(10))
                .format(DateTimeFormatter.ofPattern("EEEE d MMMM", FR))
                .replaceFirstChar { it.uppercase() }
        } catch (e: Exception) {
            iso
        }
    }

    // "09:00:00" -> "09:00"
    fun heure(heure: String?): String = heure?.take(5) ?: ""

    // "2026-11-22T10:30:00" -> "22 nov. 2026 • 10:30"
    fun dateHeure(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        return try {
            LocalDateTime.parse(iso.take(16))
                .format(DateTimeFormatter.ofPattern("d MMM yyyy • HH:mm", FR))
        } catch (e: Exception) {
            iso
        }
    }

    // Heure seule d'un message : "10:30"
    fun heureMessage(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        return try {
            LocalDateTime.parse(iso.take(16))
                .format(DateTimeFormatter.ofPattern("HH:mm", FR))
        } catch (e: Exception) {
            ""
        }
    }

    // 29.0 -> "29,00 TND"
    fun montant(montant: Double?, devise: String? = "TND"): String {
        if (montant == null) return "—"
        return String.format(Locale.FRANCE, "%.2f %s", montant, devise ?: "TND")
    }

    fun libelleType(type: String?): String = when (type) {
        AccompagnementConstants.TYPE_NUTRITIONNISTE -> "Nutritionniste"
        AccompagnementConstants.TYPE_COACH -> "Coach sportif"
        else -> type ?: ""
    }

    fun libellePlan(plan: String?): String = when (plan) {
        AccompagnementConstants.PLAN_MENSUEL -> "Premium Mensuel"
        AccompagnementConstants.PLAN_ANNUEL -> "Premium Annuel"
        else -> "—"
    }

    fun initiales(nomComplet: String): String {
        val mots = nomComplet.trim().split(" ").filter { it.isNotBlank() }
        return when {
            mots.isEmpty() -> "?"
            mots.size == 1 -> mots[0].take(1).uppercase()
            else -> (mots[0].take(1) + mots[1].take(1)).uppercase()
        }
    }
}
