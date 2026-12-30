package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object ArenaNotificationHelper {
    private const val LEGACY_CHANNEL_ID = "battle_arena_alerts_v2"
    private const val CHANNEL_ID = "battle_arena_alerts_v3"
    private const val CHANNEL_NAME = "Battle Arena Classic Alerts"
    private const val ARENA_ACCENT_ARGB = 0xFFFF5A1F.toInt()

    private fun gamingSoundUri(context: Context): Uri =
        Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.arena_notif_sound}")

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(LEGACY_CHANNEL_ID) != null) {
                manager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
            }
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val audioAttrs = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Classic Esports Gaming Chime for Room ID, Rewards, Refunds & Official Battle Arena Alerts."
                    enableVibration(true)
                    enableLights(true)
                    lightColor = ARENA_ACCENT_ARGB
                    setSound(gamingSoundUri(context), audioAttrs)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    @Volatile
    private var cachedLargeIcon: android.graphics.Bitmap? = null

    private fun getCachedLargeIcon(context: Context): android.graphics.Bitmap? {
        cachedLargeIcon?.let { return it }
        return runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            BitmapFactory.decodeResource(context.resources, R.drawable.img_battle_arena_logo, opts)
        }.getOrNull()?.also { cachedLargeIcon = it }
    }

    private fun styleForType(type: String): Pair<Int, String> = when (type) {
        "ROOM_ALERT" -> 0xFF00E676.toInt() to "ROOM ID & PASS LIVE"
        "DEPOSIT_ADDED" -> 0xFF00E5FF.toInt() to "DEPOSIT CREDITED"
        "WINNING_REWARD" -> 0xFFFFC93C.toInt() to "MATCH WINNING REWARD"
        "WITHDRAW_COMPLETED" -> 0xFFA855F7.toInt() to "WITHDRAW COMPLETED"
        "REFUND" -> 0xFF38BDF8.toInt() to "MATCH REFUND CREDITED"
        "BONUS" -> 0xFFFF5A1F.toInt() to "ARENA BONUS EVENT"
        else -> ARENA_ACCENT_ARGB to "OFFICIAL ARENA ALERT"
    }

    fun showNotification(
        context: Context,
        notifId: String,
        title: String,
        message: String,
        type: String = "ANNOUNCEMENT",
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val largeBitmap = getCachedLargeIcon(context)
        val (accentColor, categorySubText) = styleForType(type)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_arena)
            .setColor(accentColor)
            .setSubText(categorySubText)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .setSummaryText(categorySubText)
                    .bigText(message)
            )
            .setSound(gamingSoundUri(context))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE or NotificationCompat.DEFAULT_LIGHTS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (largeBitmap != null) {
            builder.setLargeIcon(largeBitmap)
        }

        try {
            NotificationManagerCompat.from(context).notify(notifId.hashCode(), builder.build())
        } catch (_: SecurityException) {
            // Permission revoked mid-flight; ignore safely
        }
    }
}
