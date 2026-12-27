package com.example.compas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ProfileEntity::class, EventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CompasDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
}
