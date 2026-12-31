package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.example.data.model.ArenaNotification
import com.example.data.model.MatchRegistration
import com.example.data.model.RegistrationStatus
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Play-Policy-compliant background WorkManager worker that keeps pulling
 * Battle Arena notifications (Room ID/Pass, Winning payouts, Deposit approvals,
 * Admin broadcasts) even when the user closes or swipes the app from Recents.
 */
class ArenaNotificationSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        val firebaseReady = runCatching {
            FirebaseApp.getApps(ctx).isNotEmpty() || FirebaseApp.initializeApp(ctx) != null
        }.getOrDefault(false)
        if (!firebaseReady) return Result.success()

        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) return Result.success()

        val prefs = ThemePreferences(ctx)
        val dbId = ctx.getString(R.string.firestore_database_id)
        if (dbId.isBlank()) return Result.success()
        val db = FirebaseFirestore.getInstance(dbId)

        return try {
            val userSnap = db.collection("users").document(uid).get().await()
            val profile = userSnap.toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            val alertsEnabled = profile?.notificationsEnabled ?: prefs.isNotificationsEnabledLocal()
            prefs.setNotificationsEnabledLocal(alertsEnabled)
            if (!alertsEnabled || profile?.banned == true) {
                return Result.success()
            }

            val combined = coroutineScope {
                val pubTask = async {
                    db.collection("notifications")
                        .whereEqualTo("visibility", "PUBLIC")
                        .get()
                        .await()
                        .toObjects(ArenaNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                val targetedTask = async {
                    db.collection("notifications")
                        .whereEqualTo("visibility", "TARGETED")
                        .whereArrayContains("targetUserIds", uid)
                        .get()
                        .await()
                        .toObjects(ArenaNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                (pubTask.await() + targetedTask.await())
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }

            val unseen = prefs.filterAndMarkUnseenNotifications(
                userId = uid,
                items = combined,
                canNotify = true,
            )
            unseen.take(5).forEach { item ->
                ArenaNotificationHelper.showNotification(
                    context = ctx,
                    notifId = item.id,
                    title = item.title,
                    message = item.message,
                    type = item.type,
                )
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.success()
        }
    }
}

/**
 * Lightweight Doze-friendly broadcast receiver triggered right before a user's
 * upcoming joined match starts (Room ID window), enqueueing immediate sync work.
 */
class ArenaMatchWakeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ArenaNotificationScheduler.triggerImmediateSync(context)
    }
}

object ArenaNotificationScheduler {
    private const val PERIODIC_WORK_NAME = "arena_notif_periodic_sync"
    private const val IMMEDIATE_WORK_NAME = "arena_notif_immediate_sync"
    private const val PRE_MATCH_WORK_PREFIX = "arena_pre_match_"
    private const val MAX_ALARMS = 8
    private const val ALARM_REQ_BASE = 4200

    private val connectedConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun ensurePeriodicSync(context: Context) {
        val appCtx = context.applicationContext
        runCatching {
            val periodic = PeriodicWorkRequestBuilder<ArenaNotificationSyncWorker>(
                15L,
                TimeUnit.MINUTES,
            )
                .setConstraints(connectedConstraints)
                .build()
            WorkManager.getInstance(appCtx).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodic,
            )
        }
    }

    fun triggerImmediateSync(context: Context) {
        val appCtx = context.applicationContext
        runCatching {
            val immediate = OneTimeWorkRequestBuilder<ArenaNotificationSyncWorker>()
                .setConstraints(connectedConstraints)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()
            WorkManager.getInstance(appCtx).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                immediate,
            )
        }
    }

    fun schedulePreMatchChecks(context: Context, registrations: List<MatchRegistration>) {
        val appCtx = context.applicationContext
        val now = System.currentTimeMillis()
        val upcoming = registrations
            .filter { it.parsedStatus != RegistrationStatus.COMPLETED && it.startAtMillis > now }
            .sortedBy { it.startAtMillis }
            .take(4)

        val alarmManager = appCtx.getSystemService(AlarmManager::class.java)
        val triggerPoints = mutableListOf<Pair<String, Long>>()

        upcoming.forEach { reg ->
            val t10 = reg.startAtMillis - TimeUnit.MINUTES.toMillis(10L)
            val t3 = reg.startAtMillis - TimeUnit.MINUTES.toMillis(3L)
            if (t10 > now + 15_000L) triggerPoints += "${reg.matchId}_10m" to t10
            if (t3 > now + 15_000L) triggerPoints += "${reg.matchId}_3m" to t3
        }

        // Schedule delayed WorkManager checks AND Doze-friendly inexact alarms
        runCatching {
            val wm = WorkManager.getInstance(appCtx)
            triggerPoints.take(MAX_ALARMS).forEachIndexed { idx, (tag, triggerAtMs) ->
                val delayMs = (triggerAtMs - now).coerceAtLeast(15_000L)
                val work = OneTimeWorkRequestBuilder<ArenaNotificationSyncWorker>()
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .setConstraints(connectedConstraints)
                    .build()
                wm.enqueueUniqueWork(
                    "$PRE_MATCH_WORK_PREFIX$tag",
                    ExistingWorkPolicy.REPLACE,
                    work,
                )

                if (alarmManager != null) {
                    val pi = PendingIntent.getBroadcast(
                        appCtx,
                        ALARM_REQ_BASE + idx,
                        Intent(appCtx, ArenaMatchWakeReceiver::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
                }
            }
            // Cancel unused alarm slots
            if (alarmManager != null) {
                for (idx in triggerPoints.size until MAX_ALARMS) {
                    val pi = PendingIntent.getBroadcast(
                        appCtx,
                        ALARM_REQ_BASE + idx,
                        Intent(appCtx, ArenaMatchWakeReceiver::class.java),
                        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                    )
                    if (pi != null) {
                        alarmManager.cancel(pi)
                        pi.cancel()
                    }
                }
            }
        }
    }

    fun cancelAllScheduled(context: Context) {
        val appCtx = context.applicationContext
        runCatching {
            WorkManager.getInstance(appCtx).cancelUniqueWork(PERIODIC_WORK_NAME)
            WorkManager.getInstance(appCtx).cancelUniqueWork(IMMEDIATE_WORK_NAME)
            val alarmManager = appCtx.getSystemService(AlarmManager::class.java)
            if (alarmManager != null) {
                for (idx in 0 until MAX_ALARMS) {
                    val pi = PendingIntent.getBroadcast(
                        appCtx,
                        ALARM_REQ_BASE + idx,
                        Intent(appCtx, ArenaMatchWakeReceiver::class.java),
                        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                    )
                    if (pi != null) {
                        alarmManager.cancel(pi)
                        pi.cancel()
                    }
                }
            }
        }
    }
}
