package com.example.memestreamapp.push

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.memestreamapp.MainActivity
import com.example.memestreamapp.R

object NotificationUtil {
    const val CHANNEL_ID = "memes"
    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "Meme alerts",
                NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "New & trending memes"
            }
            (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(ch)
        }
    }

    fun show(ctx: Context, title: String, body: String, memeId: String? = null) {
        ensureChannel(ctx)
        // Open app (optionally to a specific screen)
        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            memeId?.let { putExtra("memeId", it) } // you can read this in MainActivity to deep-link
        }
        val pi = PendingIntent.getActivity(
            ctx, (0..999999).random(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notif)
    }
}
