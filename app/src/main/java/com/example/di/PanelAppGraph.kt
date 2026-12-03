package com.example.di

import android.content.Context
import com.example.data.PanelPreferencesRepository
import com.example.shizuku.ShizukuManager

object PanelAppGraph {
    @Volatile
    private var repository: PanelPreferencesRepository? = null

    @Volatile
    private var shizukuManager: ShizukuManager? = null

    fun getRepository(context: Context): PanelPreferencesRepository {
        return repository ?: synchronized(this) {
            repository ?: PanelPreferencesRepository(context.applicationContext).also {
                repository = it
            }
        }
    }

    fun getShizukuManager(context: Context): ShizukuManager {
        return shizukuManager ?: synchronized(this) {
            shizukuManager ?: ShizukuManager(context.applicationContext).also { manager ->
                shizukuManager = manager
                val repo = getRepository(context)
                manager.startAutoRefresh { repo.state.value.batteryFriendlyMode }
            }
        }
    }
}
