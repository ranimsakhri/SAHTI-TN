package tn.sahti.mobile.database

import android.content.Context
import tn.sahti.mobile.models.ClientProfileExtras

/** Local storage for target weight and cycle values, matching the web dashboard's local-only fields. */
class ClientProfileExtrasStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun read(email: String): ClientProfileExtras {
        val prefix = keyPrefix(email)
        return ClientProfileExtras(
            targetWeightKg = preferences.getString("${prefix}target_weight", null)?.toDoubleOrNull(),
            lastPeriodStart = preferences.getString("${prefix}last_period_start", "").orEmpty(),
            cycleLength = preferences.getInt("${prefix}cycle_length", 28),
            periodDuration = preferences.getInt("${prefix}period_duration", 5),
        )
    }

    fun save(email: String, extras: ClientProfileExtras) {
        val prefix = keyPrefix(email)
        preferences.edit()
            .putString("${prefix}target_weight", extras.targetWeightKg?.toString())
            .putString("${prefix}last_period_start", extras.lastPeriodStart)
            .putInt("${prefix}cycle_length", extras.cycleLength)
            .putInt("${prefix}period_duration", extras.periodDuration)
            .apply()
    }

    private fun keyPrefix(email: String) = "client_${email.trim().lowercase()}_"

    private companion object {
        const val PREFERENCES = "sahti-client-profile"
    }
}
