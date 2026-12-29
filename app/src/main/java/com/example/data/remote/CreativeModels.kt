package com.example.data.remote

enum class CreativeToolType(
    val id: String,
    val labelFa: String,
    val labelEn: String,
    val targetStudio: String, // "music", "image", "video", "none"
    val hintFa: String,
    val hintEn: String,
) {
    MUSIC_PROMPT(
        id = "music",
        labelFa = "ساخت پرامپت موسیقی",
        labelEn = "Music Prompt",
        targetStudio = "music",
        hintFa = "مثلاً: یک آهنگ پاپ آرام و احساسی برای شب‌های بارانی با صدای گرم زن...",
        hintEn = "e.g., Emotional evening pop ballad with warm piano and female vocals...",
    ),
    IMAGE_PROMPT(
        id = "image",
        labelFa = "ساخت پرامپت تصویر",
        labelEn = "Image Prompt",
        targetStudio = "image",
        hintFa = "مثلاً: یک معماری آینده‌نگر سفید و آبی کنار دریا در نور طلایی...",
        hintEn = "e.g., Futuristic white and cobalt pavilion by calm water at sunrise...",
    ),
    VIDEO_PROMPT(
        id = "video",
        labelFa = "ساخت پرامپت ویدیو",
        labelEn = "Video Prompt",
        targetStudio = "video",
        hintFa = "مثلاً: یک ویدیوی سینمایی از قدم زدن در کوچه‌های تاریخی نورپردازی‌شده...",
        hintEn = "e.g., Slow cinematic walk through glowing historic glass arches...",
    ),
    SCENE_BUILDER(
        id = "scene",
        labelFa = "صحنه‌بندی فیلم",
        labelEn = "AI Scene Builder",
        targetStudio = "video",
        hintFa = "ایده داستان یا فیلم خود را بنویسید تا هوشمندانه به صحنه‌های کامل تقسیم شود...",
        hintEn = "Enter your story or short film idea to split into complete consistent scenes...",
    ),
    SCENE_SCRIPT(
        id = "script",
        labelFa = "نوشتن متن صحنه‌ها",
        labelEn = "Write Scene Script",
        targetStudio = "none",
        hintFa = "خلاصه یا موضوع صحنه‌ای که می‌خواهید فیلم‌نامه کامل آن نوشته شود...",
        hintEn = "Describe the scene you want written into a full screenplay...",
    ),
    STORY(
        id = "story",
        labelFa = "ساخت داستان",
        labelEn = "Create Story",
        targetStudio = "none",
        hintFa = "ژانر، شخصیت‌ها و ایده اصلی داستان خود را بنویسید...",
        hintEn = "Describe the genre, characters, and core idea of your story...",
    ),
    CONTINUE_STORY(
        id = "continue",
        labelFa = "ادامه دادن داستان",
        labelEn = "Continue Story",
        targetStudio = "none",
        hintFa = "بخشی از داستان فعلی خود را اینجا بچسبانید تا ادامه آن نوشته شود...",
        hintEn = "Paste your existing story snippet here to continue the narrative...",
    ),
    DIALOGUE(
        id = "dialogue",
        labelFa = "ساخت دیالوگ شخصیت‌ها",
        labelEn = "Character Dialogue",
        targetStudio = "none",
        hintFa = "شخصیت‌ها، موقعیت مکانی و لحن گفت‌وگوی موردنظر را توضیح دهید...",
        hintEn = "Describe the characters, setting, and emotional tone of the dialogue...",
    ),
}

data class MusicPromptPack(
    val title: String,
    val shortPrompt: String,
    val detailedPrompt: String,
    val genreAndStyle: String,
    val moodAndAtmosphere: String,
    val instruments: String,
    val vocalDescription: String,
    val lyrics: String,
)

data class ImagePromptPack(
    val title: String,
    val detailedPrompt: String,
    val realisticPrompt: String,
    val cartoonPrompt: String,
    val cinematicPrompt: String,
    val characterDesign: String,
    val backgroundEnvironment: String,
    val lightingAndCamera: String,
)

data class VideoPromptPack(
    val title: String,
    val textToVideoPrompt: String,
    val imageToVideoPrompt: String,
    val characterDescription: String,
    val cameraMovement: String,
    val environmentAndLighting: String,
    val actionsAndMovements: String,
    val durationSuggestion: String,
    val continuityInstructions: String,
)

data class SceneItem(
    val sceneNumber: Int,
    val title: String,
    val location: String,
    val characters: String,
    val actions: String,
    val cameraAngleAndMovement: String,
    val dialogue: String,
    val fullSceneScript: String,
    val videoPrompt: String,
    val suggestedDuration: String,
)

data class ScenePlan(
    val title: String,
    val summary: String,
    val charactersAndClothing: String,
    val scenes: List<SceneItem>,
    val finalEnding: String,
)

data class WritingResult(
    val title: String,
    val subtitle: String,
    val body: String,
    val bonusPrompt: String,
)

sealed interface CreativeOutput {
    data class Music(val data: MusicPromptPack) : CreativeOutput
    data class Image(val data: ImagePromptPack) : CreativeOutput
    data class Video(val data: VideoPromptPack) : CreativeOutput
    data class Scenes(val data: ScenePlan) : CreativeOutput
    data class Writing(val tool: CreativeToolType, val data: WritingResult) : CreativeOutput
}
