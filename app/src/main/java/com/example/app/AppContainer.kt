package com.example.app

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.ImageStorageHelper
import com.example.data.local.MediaStorageHelper
import com.example.data.local.SavedPromptDao
import com.example.data.local.StudioPreferences
import com.example.data.remote.CreativeAssistantService
import com.example.data.remote.GeminiAiService
import com.example.data.remote.StudioBackendClient
import com.example.data.repository.ChatRepository
import com.example.data.repository.CreationRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }
    val savedPromptDao: SavedPromptDao by lazy { database.savedPromptDao() }
    val studioPreferences: StudioPreferences by lazy { StudioPreferences(appContext) }
    val imageStorageHelper: ImageStorageHelper by lazy { ImageStorageHelper(appContext) }
    val mediaStorageHelper: MediaStorageHelper by lazy { MediaStorageHelper(appContext) }
    val geminiAiService: GeminiAiService by lazy { GeminiAiService() }
    val creativeAssistantService: CreativeAssistantService by lazy { CreativeAssistantService() }
    val studioBackendClient: StudioBackendClient by lazy { StudioBackendClient() }

    val chatRepository: ChatRepository by lazy {
        ChatRepository(
            chatDao = database.chatDao(),
            imageStorageHelper = imageStorageHelper,
        )
    }

    val creationRepository: CreationRepository by lazy {
        CreationRepository(
            creationDao = database.creationDao(),
            mediaStorageHelper = mediaStorageHelper,
        )
    }
}
