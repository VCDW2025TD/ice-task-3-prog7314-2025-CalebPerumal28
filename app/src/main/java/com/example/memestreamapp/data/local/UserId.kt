package com.example.memestreamapp.data.local

import android.content.Context
import java.util.UUID

object UserId {
    private const val PREFS = "memestream_prefs"
    private const val KEY = "user_id"

    fun get(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = prefs.getString(KEY, null)
        if (id.isNullOrBlank()) {
            id = "anon_" + UUID.randomUUID().toString()
            prefs.edit().putString(KEY, id).apply()
        }
        return id
    }
}
