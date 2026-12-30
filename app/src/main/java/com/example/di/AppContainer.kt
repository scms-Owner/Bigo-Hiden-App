package com.example.di

import android.content.Context
import com.example.data.local.ObserverDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.network.BigoPublicResolver
import com.example.data.network.NetworkMonitor
import com.example.data.repository.ObserverRepository

class AppContainer(context: Context) {
    private val database by lazy { ObserverDatabase.getInstance(context) }
    private val resolver by lazy { BigoPublicResolver() }
    private val networkMonitor by lazy { NetworkMonitor(context) }
    private val preferences by lazy { PreferencesRepository(context) }

    val repository: ObserverRepository by lazy {
        ObserverRepository(
            dao = database.observerDao(),
            resolver = resolver,
            networkMonitor = networkMonitor,
            preferences = preferences,
        )
    }
}
