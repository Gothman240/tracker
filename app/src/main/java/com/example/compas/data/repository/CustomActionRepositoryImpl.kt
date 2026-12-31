package com.example.compas.data.repository

import com.example.compas.data.local.dao.CustomActionDao
import com.example.compas.data.local.entity.CustomActionEntity
import com.example.compas.domain.repository.CustomAction
import com.example.compas.domain.repository.CustomActionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CustomActionRepositoryImpl(
    private val customActionDao: CustomActionDao
) : CustomActionRepository {

    override fun getCustomActions(): Flow<List<CustomAction>> {
        return customActionDao.getCustomActions().map { entities ->
            entities.map { entity ->
                CustomAction(
                    id = entity.id,
                    title = entity.title,
                    iconType = entity.iconType
                )
            }
        }
    }

    override suspend fun saveCustomAction(title: String, iconType: String) {
        val entity = CustomActionEntity(
            title = title,
            iconType = iconType
        )
        customActionDao.insertCustomAction(entity)
    }

    override suspend fun deleteCustomAction(id: String) {
        customActionDao.deleteCustomAction(id)
    }
}
