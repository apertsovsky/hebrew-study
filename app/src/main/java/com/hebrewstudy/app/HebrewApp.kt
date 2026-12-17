package com.hebrewstudy.app

import android.app.Application
import com.hebrewstudy.app.data.LanguageStore
import com.hebrewstudy.app.data.ProgressStore

class HebrewApp : Application() {
    lateinit var progress: ProgressStore
        private set
    lateinit var languageStore: LanguageStore
        private set

    override fun onCreate() {
        super.onCreate()
        progress = ProgressStore(this)
        progress.touchStreak()
        languageStore = LanguageStore(this)
    }
}