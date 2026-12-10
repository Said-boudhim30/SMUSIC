package com.example

import android.app.Application
import com.example.audio.SmusicAudioManager
import com.example.core.AppIdentity
import com.example.data.SecurePreferencesRepository
import com.example.data.SmusicDatabase

class SmusicApp : Application() {
    lateinit var preferencesRepository: SecurePreferencesRepository
        private set
    lateinit var database: SmusicDatabase
        private set
    lateinit var audioManager: SmusicAudioManager
        private set

    override fun onCreate() {
        super.onCreate()
        check(AppIdentity.verifyImmutableIdentity()) { "Identity integrity check failed." }
        preferencesRepository = SecurePreferencesRepository(this)
        database = SmusicDatabase.getInstance(this)
        audioManager = SmusicAudioManager(this)
    }
}
