package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.BrowserRepository
import com.example.data.SettingsRepository

class AlterBrowserApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val browserRepository: BrowserRepository by lazy { BrowserRepository(database.browserDao()) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
}
