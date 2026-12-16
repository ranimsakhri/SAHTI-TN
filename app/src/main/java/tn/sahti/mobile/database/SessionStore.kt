package tn.sahti.mobile.database

import android.content.Context

/** Small local persistence boundary for the authenticated client session. */
class SessionStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun token(): String? = preferences.getString(TOKEN_KEY, null)

    fun saveToken(token: String) {
        preferences.edit().putString(TOKEN_KEY, token).apply()
    }

    fun clear() {
        preferences.edit().remove(TOKEN_KEY).apply()
    }

    private companion object {
        const val PREFERENCES = "sahti-session"
        const val TOKEN_KEY = "token"
    }
}
