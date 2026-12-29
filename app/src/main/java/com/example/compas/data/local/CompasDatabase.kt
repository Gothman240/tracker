package com.example.compas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ProfileEntity::class, EventEntity::class, ActiveSessionEntity::class, ActiveSessionEventEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CompasDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun activeSessionDao(): ActiveSessionDao
}
