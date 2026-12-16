package tn.sahti.mobile.models

/** Client-only dashboard fields that the web app also stores locally. */
data class ClientProfileExtras(
    val targetWeightKg: Double? = null,
    val lastPeriodStart: String = "",
    val cycleLength: Int = 28,
    val periodDuration: Int = 5,
)
