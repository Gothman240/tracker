package com.example.compas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.compas.data.local.dao.ActiveSessionDao
import com.example.compas.data.local.dao.CustomActionDao
import com.example.compas.data.local.dao.ProfileDao
import com.example.compas.data.local.entity.ActiveSessionEntity
import com.example.compas.data.local.entity.ActiveSessionEventEntity
import com.example.compas.data.local.entity.CustomActionEntity
import com.example.compas.data.local.entity.EventEntity
import com.example.compas.data.local.entity.ProfileEntity

@Database(
    entities = [
        ProfileEntity::class,
        EventEntity::class,
        ActiveSessionEntity::class,
        ActiveSessionEventEntity::class,
        CustomActionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CompasDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun activeSessionDao(): ActiveSessionDao
    abstract fun customActionDao(): CustomActionDao
}
