package com.pointchange.samplevideo.datastore

import android.content.Context

object DataStoreProvider {
    lateinit var INSTANCE: DatastorePreferManager
        private set

    fun init(context: Context) {
        INSTANCE = DatastorePreferManager(context.applicationContext.dataStore)
    }
}