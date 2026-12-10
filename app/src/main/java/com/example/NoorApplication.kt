package com.example

import android.app.Application
import com.example.audio.ArabicTtsManager
import com.example.audio.QuranAudioManager
import com.example.data.local.NoorDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.QuranRepository
import com.example.notifications.PrayerNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NoorApplication : Application() {

    lateinit var database: NoorDatabase
        private set
    lateinit var prefsRepo: UserPreferencesRepository
        private set
    lateinit var quranRepo: QuranRepository
        private set
    lateinit var quranAudioManager: QuranAudioManager
        private set
    lateinit var arabicTtsManager: ArabicTtsManager
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = NoorDatabase.getInstance(this)
        prefsRepo = UserPreferencesRepository(this)
        quranRepo = QuranRepository(this, database.bookmarkDao())
        quranAudioManager = QuranAudioManager(this)
        arabicTtsManager = ArabicTtsManager(this)
        PrayerNotificationHelper.ensureChannels(this)

        appScope.launch {
            NoorDatabase.ensureSeeded(database)
            // Warm up Quran cache in background so opening Quran is instant
            quranRepo.getAllSurahs()
        }
    }
}
