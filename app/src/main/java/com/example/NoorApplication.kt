package com.example

import android.app.Application
import com.example.audio.QuranAudioManager
import com.example.data.assets.BundledContentRepository
import com.example.data.local.NoorDatabase
import com.example.data.local.NoorPreferencesRepository
import com.example.data.local.NoorRepository
import com.example.notifications.NotificationChannels
import com.example.notifications.PrayerAlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NoorApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: NoorDatabase
        private set
    lateinit var preferencesRepository: NoorPreferencesRepository
        private set
    lateinit var bundledContentRepository: BundledContentRepository
        private set
    lateinit var noorRepository: NoorRepository
        private set
    lateinit var audioManager: QuranAudioManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = NoorDatabase.getInstance(this)
        preferencesRepository = NoorPreferencesRepository(this)
        bundledContentRepository = BundledContentRepository(this)
        noorRepository = NoorRepository(database, preferencesRepository)
        audioManager = QuranAudioManager(this)
        NotificationChannels.ensureCreated(this)

        appScope.launch {
            noorRepository.ensureDefaultTasbihPresets()
            PrayerAlarmScheduler.rescheduleAll(this@NoorApplication, preferencesRepository)
        }
    }
}
