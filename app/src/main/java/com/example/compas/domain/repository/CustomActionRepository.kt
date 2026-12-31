package com.example.compas.domain.repository

import kotlinx.coroutines.flow.Flow

data class CustomAction(
    val id: String,
    val title: String,
    val iconType: String = "CUSTOM"
)

interface CustomActionRepository {
    fun getCustomActions(): Flow<List<CustomAction>>
    suspend fun saveCustomAction(title: String, iconType: String = "CUSTOM")
    suspend fun deleteCustomAction(id: String)
}
