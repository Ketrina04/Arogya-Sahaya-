package com.mindmatrix.arogyaSahaya.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.mindmatrix.arogyaSahaya.MainActivity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class PillReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val CHANNEL_ID = "pill_reminder_channel"
        const val KEY_MED_NAME = "med_name"
        const val KEY_DOSAGE = "dosage"
        const val KEY_TIMING = "timing"

        fun schedule(context: Context, medName: String, dosage: String, timing: String, delayMinutes: Long) {
            val data = Data.Builder()
                .putString(KEY_MED_NAME, medName)
                .putString(KEY_DOSAGE, dosage)
                .putString(KEY_TIMING, timing)
                .build()

            val request = OneTimeWorkRequestBuilder<PillReminderWorker>()
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .setInputData(data)
                .addTag("pill_reminder_${medName}_${timing}")
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }

        fun schedulePeriodic(context: Context, medName: String, dosage: String, timing: String) {
            val data = Data.Builder()
                .putString(KEY_MED_NAME, medName)
                .putString(KEY_DOSAGE, dosage)
                .putString(KEY_TIMING, timing)
                .build()

            val request = PeriodicWorkRequestBuilder<PillReminderWorker>(24, TimeUnit.HOURS)
                .setInputData(data)
                .addTag("periodic_pill_${medName}_${timing}")
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "pill_${medName}_${timing}",
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancelForMedication(context: Context, medName: String) {
            WorkManager.getInstance(context).cancelAllWorkByTag("periodic_pill_${medName}")
        }

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Pill Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Reminders to take your medicines on time"
                    enableVibration(true)
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
            }
        }
    }

    override suspend fun doWork(): Result {
        val medName = inputData.getString(KEY_MED_NAME) ?: return Result.failure()
        val dosage = inputData.getString(KEY_DOSAGE) ?: ""
        val timing = inputData.getString(KEY_TIMING) ?: ""

        createNotificationChannel(applicationContext)

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("💊 Time for your medicine!")
            .setContentText("$medName $dosage — $timing dose")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Please take $dosage of $medName now.\nThis is your $timing medicine reminder."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(medName.hashCode(), notification)

        return Result.success()
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule all periodic reminders after reboot
            // In a full implementation, read from DB and reschedule
            PillReminderWorker.createNotificationChannel(context)
        }
    }
}
