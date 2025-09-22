package com.example.memestreamapp.data.prefs

import android.content.Context

object UserPrefs {
    private const val PREFS = "memestream_prefs"
    private const val KEY_BIO_ENABLED = "bio_enabled"

    fun setBiometricEnabled(ctx: Context, enabled: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_BIO_ENABLED, enabled).apply()
    }

    fun isBiometricEnabled(ctx: Context): Boolean {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_BIO_ENABLED, false)
    }
}
