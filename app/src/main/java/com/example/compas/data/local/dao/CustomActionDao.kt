package com.example.compas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.compas.data.local.entity.CustomActionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomActionDao {
    @Query("SELECT * FROM custom_actions ORDER BY createdAtEpochMillis ASC")
    fun getCustomActions(): Flow<List<CustomActionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomAction(action: CustomActionEntity)

    @Query("DELETE FROM custom_actions WHERE id = :id")
    suspend fun deleteCustomAction(id: String)

    @Query("DELETE FROM custom_actions WHERE title = :title")
    suspend fun deleteCustomActionByTitle(title: String)
}
