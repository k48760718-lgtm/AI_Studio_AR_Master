package com.example.data.repository

import com.example.data.local.CreationDao
import com.example.data.local.CreationEntity
import com.example.data.local.MediaStorageHelper
import kotlinx.coroutines.flow.Flow

class CreationRepository(
    private val creationDao: CreationDao,
    private val mediaStorageHelper: MediaStorageHelper,
) {
    val allCreations: Flow<List<CreationEntity>> = creationDao.observeAllCreations()

    fun observeByType(type: String): Flow<List<CreationEntity>> =
        creationDao.observeCreationsByType(type)

    suspend fun saveCreation(
        type: String,
        title: String,
        prompt: String,
        styleOrGenre: String,
        filePath: String,
        mimeType: String,
    ): CreationEntity {
        val entity = CreationEntity(
            type = type,
            title = title.trim().ifEmpty { prompt.take(36) },
            prompt = prompt,
            styleOrGenre = styleOrGenre,
            filePath = filePath,
            mimeType = mimeType,
            createdAt = System.currentTimeMillis(),
        )
        val id = creationDao.insertCreation(entity)
        return entity.copy(id = id)
    }

    suspend fun deleteCreation(creation: CreationEntity) {
        creationDao.deleteCreationById(creation.id)
        mediaStorageHelper.deleteFile(creation.filePath)
    }

    suspend fun clearAllCreations() {
        val paths = creationDao.getAllFilePaths()
        creationDao.clearAllCreations()
        paths.forEach { mediaStorageHelper.deleteFile(it) }
        mediaStorageHelper.clearAllMedia()
    }
}
