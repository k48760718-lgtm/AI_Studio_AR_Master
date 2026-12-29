package com.example.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.app.AppContainer
import com.example.data.local.AppLanguage
import com.example.data.local.CreationType
import com.example.media.AudioPlayerManager
import com.example.ui.chat.ChatScreen
import com.example.ui.chat.ChatViewModel
import com.example.ui.creative.CreativeAssistantViewModel
import com.example.ui.gallery.GalleryScreen
import com.example.ui.home.HomeScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.showcase.ShowcaseScreen
import com.example.ui.splash.SplashScreen
import com.example.ui.studio.ImageStudioScreen
import com.example.ui.studio.ImageStudioViewModel
import com.example.ui.studio.MusicStudioScreen
import com.example.ui.studio.MusicStudioViewModel
import com.example.ui.studio.VideoStudioScreen
import com.example.ui.studio.VideoStudioViewModel
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioIce
import kotlinx.coroutines.launch

// EXACTLY FIVE BOTTOM NAVIGATION TABS
enum class StudioTab(
    val labelFa: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("خانه", "Home", Icons.Rounded.Home, Icons.Outlined.Home, "tab_home"),
    CHAT("چت", "Chat", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "tab_chat"),
    GALLERY("گالری", "Gallery", Icons.Rounded.Collections, Icons.Outlined.Collections, "tab_gallery"),
    SHOWCASE("ویترین", "Showcase", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_showcase"),
    PROFILE("پروفایل", "Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline, "tab_profile"),
}

private sealed interface StudioRoute {
    data class Tab(val tab: StudioTab) : StudioRoute
    data object MusicStudio : StudioRoute
    data object ImageStudio : StudioRoute
    data object VideoStudio : StudioRoute
}

@Composable
fun StudioApp(
    appContainer: AppContainer,
    audioPlayerManager: AudioPlayerManager,
    language: AppLanguage,
) {
    var showSplash by remember { mutableStateOf(true) }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(380),
        label = "studio_splash",
    ) { isSplash ->
        if (isSplash) {
            SplashScreen(language = language, onFinished = { showSplash = false })
        } else {
            StudioMainShell(
                appContainer = appContainer,
                audioPlayerManager = audioPlayerManager,
                language = language,
            )
        }
    }
}

@Composable
private fun StudioMainShell(
    appContainer: AppContainer,
    audioPlayerManager: AudioPlayerManager,
    language: AppLanguage,
) {
    val isPersian = language == AppLanguage.PERSIAN
    val scope = rememberCoroutineScope()

    val chatViewModel = remember {
        ChatViewModel(appContainer.chatRepository, appContainer.imageStorageHelper, appContainer.geminiAiService)
    }
    val creativeAssistantViewModel = remember {
        CreativeAssistantViewModel(
            creativeAssistantService = appContainer.creativeAssistantService,
            geminiAiService = appContainer.geminiAiService,
            savedPromptDao = appContainer.savedPromptDao,
            chatRepository = appContainer.chatRepository,
        )
    }
    val imageStudioViewModel = remember {
        ImageStudioViewModel(
            appContainer.geminiAiService,
            appContainer.imageStorageHelper,
            appContainer.mediaStorageHelper,
            appContainer.creationRepository,
        )
    }
    val musicStudioViewModel = remember {
        MusicStudioViewModel(
            appContainer.studioBackendClient,
            appContainer.studioPreferences,
            appContainer.mediaStorageHelper,
            appContainer.creationRepository,
            appContainer.geminiAiService,
        )
    }
    val videoStudioViewModel = remember {
        VideoStudioViewModel(
            appContainer.studioBackendClient,
            appContainer.studioPreferences,
            appContainer.imageStorageHelper,
            appContainer.mediaStorageHelper,
            appContainer.creationRepository,
            appContainer.geminiAiService,
        )
    }

    val creations by appContainer.creationRepository.allCreations
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val conversations by appContainer.chatRepository.conversations
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val backendUrl by appContainer.studioPreferences.backendBaseUrl.collectAsStateWithLifecycle()
    val isBackendConfigured = backendUrl.isNotBlank()

    var currentRoute by remember { mutableStateOf<StudioRoute>(StudioRoute.Tab(StudioTab.HOME)) }
    var openBackendDialogOnProfile by remember { mutableStateOf(false) }

    val selectedTab = (currentRoute as? StudioRoute.Tab)?.tab

    val content: @Composable () -> Unit = {
        AnimatedContent(
            targetState = currentRoute,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "route_anim",
        ) { route ->
            when (route) {
                is StudioRoute.Tab -> when (route.tab) {
                    StudioTab.HOME -> HomeScreen(
                        language = language,
                        recentCreations = creations,
                        isBackendConfigured = isBackendConfigured,
                        onToggleLanguage = {
                            appContainer.studioPreferences.setLanguage(
                                if (isPersian) AppLanguage.ENGLISH else AppLanguage.PERSIAN
                            )
                        },
                        onOpenMusicStudio = { currentRoute = StudioRoute.MusicStudio },
                        onOpenImageStudio = { currentRoute = StudioRoute.ImageStudio },
                        onOpenVideoStudio = { currentRoute = StudioRoute.VideoStudio },
                        onOpenChat = { currentRoute = StudioRoute.Tab(StudioTab.CHAT) },
                        onOpenGallery = { currentRoute = StudioRoute.Tab(StudioTab.GALLERY) },
                        onOpenCreation = { currentRoute = StudioRoute.Tab(StudioTab.GALLERY) },
                    )

                    StudioTab.CHAT -> ChatScreen(
                        viewModel = chatViewModel,
                        creativeViewModel = creativeAssistantViewModel,
                        language = language,
                        onSendToStudio = { targetStudio, prompt ->
                            when (targetStudio) {
                                "music" -> {
                                    musicStudioViewModel.setPrompt(prompt)
                                    currentRoute = StudioRoute.MusicStudio
                                }
                                "image" -> {
                                    imageStudioViewModel.setPrompt(prompt)
                                    currentRoute = StudioRoute.ImageStudio
                                }
                                "video" -> {
                                    videoStudioViewModel.setPrompt(prompt)
                                    currentRoute = StudioRoute.VideoStudio
                                }
                            }
                        },
                    )

                    StudioTab.GALLERY -> GalleryScreen(
                        creations = creations,
                        audioPlayerManager = audioPlayerManager,
                        mediaStorageHelper = appContainer.mediaStorageHelper,
                        language = language,
                        onDeleteCreation = { item ->
                            scope.launch { appContainer.creationRepository.deleteCreation(item) }
                        },
                        onOpenImageStudio = { currentRoute = StudioRoute.ImageStudio },
                        onOpenMusicStudio = { currentRoute = StudioRoute.MusicStudio },
                        onOpenVideoStudio = { currentRoute = StudioRoute.VideoStudio },
                    )

                    StudioTab.SHOWCASE -> ShowcaseScreen(
                        language = language,
                        onUsePrompt = { type, prompt, styleTag ->
                            when (type) {
                                CreationType.MUSIC -> {
                                    musicStudioViewModel.setPrompt(prompt)
                                    musicStudioViewModel.selectGenre(styleTag)
                                    currentRoute = StudioRoute.MusicStudio
                                }
                                CreationType.VIDEO -> {
                                    videoStudioViewModel.setPrompt(prompt)
                                    videoStudioViewModel.selectRatio(styleTag)
                                    currentRoute = StudioRoute.VideoStudio
                                }
                                else -> {
                                    imageStudioViewModel.setPrompt(prompt)
                                    imageStudioViewModel.selectStyle(styleTag)
                                    currentRoute = StudioRoute.ImageStudio
                                }
                            }
                        },
                    )

                    StudioTab.PROFILE -> ProfileScreen(
                        preferences = appContainer.studioPreferences,
                        backendClient = appContainer.studioBackendClient,
                        imageCount = creations.count { it.type == CreationType.IMAGE },
                        musicCount = creations.count { it.type == CreationType.MUSIC },
                        videoCount = creations.count { it.type == CreationType.VIDEO },
                        chatCount = conversations.size,
                        openBackendDialogOnStart = openBackendDialogOnProfile,
                        onBackendDialogOpened = { openBackendDialogOnProfile = false },
                        onClearAllData = {
                            scope.launch {
                                audioPlayerManager.stop()
                                appContainer.creationRepository.clearAllCreations()
                                appContainer.chatRepository.clearAllConversations()
                                appContainer.savedPromptDao.clearAll()
                                chatViewModel.startNewChat()
                                creativeAssistantViewModel.startNewSession()
                            }
                        },
                    )
                }

                StudioRoute.ImageStudio -> ImageStudioScreen(
                    viewModel = imageStudioViewModel,
                    language = language,
                    onNavigateBack = { currentRoute = StudioRoute.Tab(StudioTab.HOME) },
                )

                StudioRoute.MusicStudio -> MusicStudioScreen(
                    viewModel = musicStudioViewModel,
                    audioPlayerManager = audioPlayerManager,
                    language = language,
                    isBackendConfigured = isBackendConfigured,
                    onOpenBackendSettings = {
                        openBackendDialogOnProfile = true
                        currentRoute = StudioRoute.Tab(StudioTab.PROFILE)
                    },
                    onNavigateBack = { currentRoute = StudioRoute.Tab(StudioTab.HOME) },
                )

                StudioRoute.VideoStudio -> VideoStudioScreen(
                    viewModel = videoStudioViewModel,
                    language = language,
                    isBackendConfigured = isBackendConfigured,
                    onOpenBackendSettings = {
                        openBackendDialogOnProfile = true
                        currentRoute = StudioRoute.Tab(StudioTab.PROFILE)
                    },
                    onNavigateBack = { currentRoute = StudioRoute.Tab(StudioTab.HOME) },
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Scaffold(
                containerColor = StudioCanvas,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding(),
                ) {
                    NavigationRail(containerColor = PureWhite, modifier = Modifier.fillMaxHeight()) {
                        StudioTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentRoute = StudioRoute.Tab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = if (isPersian) tab.labelFa else tab.labelEn,
                                        modifier = Modifier.size(22.dp),
                                    )
                                },
                                label = { Text(if (isPersian) tab.labelFa else tab.labelEn, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = StudioBlue,
                                    selectedTextColor = StudioBlue,
                                    indicatorColor = StudioIce,
                                    unselectedIconColor = InkTertiary,
                                    unselectedTextColor = InkTertiary,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) { content() }
                }
            }
        } else {
            Scaffold(
                containerColor = StudioCanvas,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Surface(
                        color = PureWhite,
                        border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.7f)),
                    ) {
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 0.dp,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            StudioTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentRoute = StudioRoute.Tab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = if (isPersian) tab.labelFa else tab.labelEn,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isPersian) tab.labelFa else tab.labelEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = StudioBlue,
                                        selectedTextColor = StudioBlue,
                                        indicatorColor = StudioIce,
                                        unselectedIconColor = InkTertiary,
                                        unselectedTextColor = InkTertiary,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding(),
                ) {
                    content()
                }
            }
        }
    }
}
