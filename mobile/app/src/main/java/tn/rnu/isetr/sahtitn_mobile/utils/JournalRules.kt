package tn.rnu.isetr.sahtitn_mobile.utils

import java.time.LocalDate

// Règle du journal : seul le jour courant est modifiable.
// Les jours passés restent consultables mais en lecture seule (le backend applique la même règle).
object JournalRules {

    fun aujourdhui(): LocalDate = LocalDate.now()

    fun estModifiable(date: LocalDate): Boolean = date == LocalDate.now()

    fun estModifiable(iso: String?): Boolean {
        if (iso.isNullOrBlank()) return false
        return try {
            estModifiable(LocalDate.parse(iso.take(10)))
        } catch (e: Exception) {
            false
        }
    }
}
