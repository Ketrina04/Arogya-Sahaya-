package com.mindmatrix.arogyaSahaya

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.mindmatrix.arogyaSahaya.data.repository.SahayaRepository
import com.mindmatrix.arogyaSahaya.worker.PillReminderWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class ArogyaSahayaApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var repository: SahayaRepository

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        PillReminderWorker.createNotificationChannel(this)
        CoroutineScope(Dispatchers.IO).launch {
            repository.initializeData()
        }
    }
}
