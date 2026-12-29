package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    PERSIAN("fa", true),
    ENGLISH("en", false),
}

class StudioPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(
        if (prefs.getString(KEY_LANGUAGE, "fa") == "en") AppLanguage.ENGLISH else AppLanguage.PERSIAN
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _displayName = MutableStateFlow(
        prefs.getString(KEY_DISPLAY_NAME, "").orEmpty()
    )
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _creatorBio = MutableStateFlow(
        prefs.getString(KEY_CREATOR_BIO, "").orEmpty()
    )
    val creatorBio: StateFlow<String> = _creatorBio.asStateFlow()

    private val _backendBaseUrl = MutableStateFlow(
        prefs.getString(KEY_BACKEND_URL, "").orEmpty()
    )
    val backendBaseUrl: StateFlow<String> = _backendBaseUrl.asStateFlow()

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, lang.code).apply()
        _language.value = lang
    }

    fun updateProfile(name: String, bio: String) {
        val cleanName = name.trim()
        val cleanBio = bio.trim()
        prefs.edit()
            .putString(KEY_DISPLAY_NAME, cleanName)
            .putString(KEY_CREATOR_BIO, cleanBio)
            .apply()
        _displayName.value = cleanName
        _creatorBio.value = cleanBio
    }

    fun setBackendBaseUrl(url: String) {
        val clean = url.trim().trimEnd('/')
        prefs.edit().putString(KEY_BACKEND_URL, clean).apply()
        _backendBaseUrl.value = clean
    }

    companion object {
        private const val PREFS_NAME = "ai_studio_ar_master_prefs"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_DISPLAY_NAME = "profile_display_name"
        private const val KEY_CREATOR_BIO = "profile_creator_bio"
        private const val KEY_BACKEND_URL = "studio_backend_base_url"
    }
}
