package com.example.compas.domain.repository

import com.example.compas.domain.model.ActiveSession
import kotlinx.coroutines.flow.Flow

interface ActiveSessionRepository {
    fun getActiveSession(): Flow<ActiveSession?>
    suspend fun getActiveSessionSync(): ActiveSession?
    suspend fun startActiveSession(session: ActiveSession)
    suspend fun updatePauseState(sessionId: String, isPaused: Boolean, elapsedPausedMillis: Long)
    suspend fun updateEventCompletion(eventId: String, isCompleted: Boolean)
    suspend fun updateEventOffset(eventId: String, newOffsetMinutes: Int)
    suspend fun updateSessionStatus(sessionId: String, status: String)
    suspend fun clearActiveSessions()
}
