package com.example.compas.domain.repository

import com.example.compas.domain.model.PreparationProfile
import kotlinx.coroutines.flow.Flow

interface PreparationProfileRepository {
    fun getProfiles(): Flow<List<PreparationProfile>>
    suspend fun getProfileById(id: String): PreparationProfile?
    suspend fun saveProfile(profile: PreparationProfile)
    suspend fun deleteProfile(id: String)
}
