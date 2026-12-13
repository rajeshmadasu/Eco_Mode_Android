package com.rdoidflow.ecomode.di

import android.content.Context
import com.rdoidflow.ecomode.kit.EcoModeManager
import com.rdoidflow.ecomode.kit.EcoStatus
import com.rdoidflow.ecomode.kit.EcoStatusListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Kotlin Coroutine Flow extension for EcoModeManager (Part 1 - Item 1).
 * Allows collecting real-time EcoStatus emissions reactively via StateFlow / callbackFlow.
 */
fun EcoModeManager.statusFlow(): Flow<EcoStatus> = callbackFlow {
    val listener = EcoStatusListener { status ->
        trySend(status)
    }
    addListener(listener)
    trySend(getEcoStatus())
    
    awaitClose {
        removeListener(listener)
    }
}

/**
 * Clean DI / Factory Provider for EcoModeManager (Part 1 - Item 3).
 * Provides application-scoped singleton management or factory creation.
 */
object EcoManagerProvider {
    private var instance: EcoModeManager? = null

    @Synchronized
    fun getInstance(context: Context): EcoModeManager {
        return instance ?: EcoModeManager.create(context.applicationContext).also {
            instance = it
        }
    }
}
