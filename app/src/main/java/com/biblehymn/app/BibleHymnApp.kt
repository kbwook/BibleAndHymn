package com.biblehymn.app

import android.app.Application
import com.biblehymn.app.data.db.ContentDatabaseHelper
import com.biblehymn.app.data.db.UserDatabaseHelper
import com.biblehymn.app.data.prefs.AppPreferences

class BibleHymnApp : Application() {
    lateinit var contentDb: ContentDatabaseHelper
        private set
    lateinit var userDb: UserDatabaseHelper
        private set
    lateinit var prefs: AppPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        contentDb = ContentDatabaseHelper(this)
        userDb = UserDatabaseHelper(this)
        prefs = AppPreferences(this)
    }
}
