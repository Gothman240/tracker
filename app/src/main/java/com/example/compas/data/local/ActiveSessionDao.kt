package com.example.compas.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class ActiveSessionWithEvents(
    @Embedded val session: ActiveSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val events: List<ActiveSessionEventEntity>
)

@Dao
interface ActiveSessionDao {
    @Transaction
    @Query("SELECT * FROM active_sessions WHERE status = 'ACTIVE' LIMIT 1")
    fun getActiveSession(): Flow<ActiveSessionWithEvents?>

    @Transaction
    @Query("SELECT * FROM active_sessions WHERE status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveSessionSync(): ActiveSessionWithEvents?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ActiveSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<ActiveSessionEventEntity>)

    @Transaction
    suspend fun startActiveSession(session: ActiveSessionEntity, events: List<ActiveSessionEventEntity>) {
        // Clear any existing active sessions first
        clearActiveSessions()
        insertSession(session)
        insertEvents(events)
    }

    @Query("UPDATE active_sessions SET isPaused = :isPaused, elapsedPausedMillis = :elapsedPausedMillis WHERE id = :sessionId")
    suspend fun updatePauseState(sessionId: String, isPaused: Boolean, elapsedPausedMillis: Long)

    @Query("UPDATE active_session_events SET isCompleted = :isCompleted WHERE id = :eventId")
    suspend fun updateEventCompletion(eventId: String, isCompleted: Boolean)

    @Query("UPDATE active_sessions SET status = :status WHERE id = :sessionId")
    suspend fun updateSessionStatus(sessionId: String, status: String)

    @Query("DELETE FROM active_sessions")
    suspend fun clearActiveSessions()
}
