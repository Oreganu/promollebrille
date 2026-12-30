package com.example

import android.app.Application
import com.example.data.PegelRepository
import com.example.data.local.PegelDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.notifications.BacAlertReceiver
import com.example.notifications.BacAlertScheduler

class AppContainer(application: Application) {
    private val database: PegelDatabase = PegelDatabase.getInstance(application)
    private val preferences: UserPreferencesDataStore = UserPreferencesDataStore(application)
    val repository: PegelRepository = PegelRepository(database.pegelDao(), preferences)
    val alertScheduler: BacAlertScheduler = BacAlertScheduler(application)
}

class PegelApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        BacAlertReceiver.ensureNotificationChannel(this)
        container = AppContainer(this)
    }
}
