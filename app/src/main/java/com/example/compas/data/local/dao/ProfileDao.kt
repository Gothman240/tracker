package com.example.compas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.compas.data.local.entity.EventEntity
import com.example.compas.data.local.entity.ProfileEntity
import com.example.compas.data.local.entity.ProfileWithEvents
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Transaction
    @Query("SELECT * FROM profiles ORDER BY name ASC")
    fun getProfilesWithEvents(): Flow<List<ProfileWithEvents>>

    @Transaction
    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileWithEventsById(id: String): ProfileWithEvents?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Query("DELETE FROM events WHERE profileId = :profileId")
    suspend fun deleteEventsForProfile(profileId: String)

    @Transaction
    suspend fun upsertProfileWithEvents(profile: ProfileEntity, events: List<EventEntity>) {
        insertProfile(profile)
        deleteEventsForProfile(profile.id)
        if (events.isNotEmpty()) {
            insertEvents(events)
        }
    }

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteProfile(id: String)
}
