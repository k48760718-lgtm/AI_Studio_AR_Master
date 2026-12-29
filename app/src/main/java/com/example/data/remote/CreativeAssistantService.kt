package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "CreativeAssistantSvc"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand",
    "resource exhausted", "resource_exhausted",
    "quota", "rate limit", "too many requests", "deadline exceeded",
)

class CreativeAssistantService {

    private fun musicSchema(): Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Short catchy title for the music concept"),
            "shortPrompt" to Schema.string("Concise 1-sentence prompt ready for an AI music generator"),
            "detailedPrompt" to Schema.string("Rich production-level music generation prompt"),
            "genreAndStyle" to Schema.string("Genre, subgenre, tempo BPM, and musical style"),
            "moodAndAtmosphere" to Schema.string("Emotional mood and sonic atmosphere"),
            "instruments" to Schema.string("Recommended instruments and sound layers"),
            "vocalDescription" to Schema.string("Male, female, duet, or instrumental vocal description"),
            "lyrics" to Schema.string("Original song lyrics with Verse/Chorus structure if requested or helpful"),
        )
    )

    private fun imageSchema(): Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Concise title for the image idea"),
            "detailedPrompt" to Schema.string("Master detailed image generation prompt"),
            "realisticPrompt" to Schema.string("Photorealistic photography prompt"),
            "cartoonPrompt" to Schema.string("Cartoon / stylized 3D animation prompt"),
            "cinematicPrompt" to Schema.string("Dramatic film-still cinematic prompt"),
            "characterDesign" to Schema.string("Character details, wardrobe, expression, and pose"),
            "backgroundEnvironment" to Schema.string("Setting, architecture, depth, and environment"),
            "lightingAndCamera" to Schema.string("Lighting style, lens focal length, framing, and mood"),
        )
    )

    private fun videoSchema(): Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Concise title for the video concept"),
            "textToVideoPrompt" to Schema.string("Complete text-to-video generation prompt"),
            "imageToVideoPrompt" to Schema.string("Motion-focused image-to-video animation prompt"),
            "characterDescription" to Schema.string("Consistent subject/character appearance and outfits"),
            "cameraMovement" to Schema.string("Specific lens angle, pan, tilt, dolly, or tracking movement"),
            "environmentAndLighting" to Schema.string("Location, weather, time of day, and lighting"),
            "actionsAndMovements" to Schema.string("Clear sequence of physical actions and motion"),
            "durationSuggestion" to Schema.string("Recommended clip duration (e.g. 5s, 8s, 10s)"),
            "continuityInstructions" to Schema.string("Visual rules to keep color, face, and clothing consistent"),
        )
    )

    private fun scenePlanSchema(): Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Suitable film or story title"),
            "summary" to Schema.string("Short compelling story summary"),
            "charactersAndClothing" to Schema.string("Detailed consistency guide for EVERY character's face, hair, age, and exact clothing across all scenes"),
            "scenes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sceneNumber" to Schema.integer("1-based sequential scene number"),
                        "title" to Schema.string("Short title for this scene"),
                        "location" to Schema.string("Location and environment description"),
                        "characters" to Schema.string("Characters appearing in this scene and their consistent outfits"),
                        "actions" to Schema.string("Physical actions and visual storytelling"),
                        "cameraAngleAndMovement" to Schema.string("Camera framing, angle, and movement"),
                        "dialogue" to Schema.string("Natural character dialogue in Persian (if Persian mode) or selected language"),
                        "fullSceneScript" to Schema.string("Complete scene prose/script text"),
                        "videoPrompt" to Schema.string("Standalone detailed AI video generation prompt explicitly repeating character/clothing consistency"),
                        "suggestedDuration" to Schema.string("Recommended duration like 6 seconds or 8 seconds"),
                    )
                ),
                description = "Exact requested number of scenes in order"
            ),
            "finalEnding" to Schema.string("Final scene resolution and emotional ending"),
        )
    )

    private fun writingSchema(): Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Creative title"),
            "subtitle" to Schema.string("Short genre/tone/context label"),
            "body" to Schema.string("Full creative script, story, continuation, or dialogue"),
            "bonusPrompt" to Schema.string("Optional ready-to-use AI video or image prompt matching this writing"),
        )
    )

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun runStructuredJson(schema: Schema, prompt: String): JSONObject {
        val primary = createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, schema)
        val fallback = createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, schema)

        suspend fun streamFrom(model: GenerativeModel): String {
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            return buffer.toString().trim()
        }

        val jsonText = try {
            withTimeout(PRIMARY_TIMEOUT_MS) { streamFrom(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary structured model timed out; failing over", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary structured model hit transient error; failing over", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallback) }
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Empty JSON response returned by Gemini.")
        }
        return JSONObject(jsonText)
    }

    suspend fun generate(
        tool: CreativeToolType,
        userInput: String,
        isPersian: Boolean,
        sceneCount: Int = 5,
    ): CreativeOutput {
        val langRule = if (isPersian) {
            "IMPORTANT LANGUAGE RULE: Write ALL fields in fluent, natural Persian (فارسی). Dialogue MUST be natural spoken Persian. For technical AI generator prompt fields, write clear Persian or studio-grade descriptions that accurately capture every detail."
        } else {
            "IMPORTANT LANGUAGE RULE: Write ALL fields in crisp, vivid English."
        }

        return when (tool) {
            CreativeToolType.MUSIC_PROMPT -> {
                val prompt = """
                    You are an expert AI Music Prompt Engineer inside AI Studio AR Master.
                    $langRule
                    Create a complete, professional music prompt pack based on the user's request.
                    Include male or female vocal guidance (or instrumental if requested), genre, mood, instruments, short & detailed prompts, and original song lyrics.
                    User idea: $userInput
                """.trimIndent()
                val json = runStructuredJson(musicSchema(), prompt)
                CreativeOutput.Music(
                    MusicPromptPack(
                        title = json.optString("title"),
                        shortPrompt = json.optString("shortPrompt"),
                        detailedPrompt = json.optString("detailedPrompt"),
                        genreAndStyle = json.optString("genreAndStyle"),
                        moodAndAtmosphere = json.optString("moodAndAtmosphere"),
                        instruments = json.optString("instruments"),
                        vocalDescription = json.optString("vocalDescription"),
                        lyrics = json.optString("lyrics"),
                    )
                )
            }

            CreativeToolType.IMAGE_PROMPT -> {
                val prompt = """
                    You are a world-class AI Image Prompt Director inside AI Studio AR Master.
                    $langRule
                    Create a comprehensive image prompt pack containing: detailed, realistic, cartoon/animation, cinematic prompts, plus character design, background environment, and lighting/camera specs.
                    User idea: $userInput
                """.trimIndent()
                val json = runStructuredJson(imageSchema(), prompt)
                CreativeOutput.Image(
                    ImagePromptPack(
                        title = json.optString("title"),
                        detailedPrompt = json.optString("detailedPrompt"),
                        realisticPrompt = json.optString("realisticPrompt"),
                        cartoonPrompt = json.optString("cartoonPrompt"),
                        cinematicPrompt = json.optString("cinematicPrompt"),
                        characterDesign = json.optString("characterDesign"),
                        backgroundEnvironment = json.optString("backgroundEnvironment"),
                        lightingAndCamera = json.optString("lightingAndCamera"),
                    )
                )
            }

            CreativeToolType.VIDEO_PROMPT -> {
                val prompt = """
                    You are a master AI Video Director & Prompt Engineer inside AI Studio AR Master.
                    $langRule
                    Generate a complete video prompt pack including text-to-video, image-to-video, character descriptions, camera movement, environment & lighting, actions, suggested duration, and scene continuity rules.
                    User idea: $userInput
                """.trimIndent()
                val json = runStructuredJson(videoSchema(), prompt)
                CreativeOutput.Video(
                    VideoPromptPack(
                        title = json.optString("title"),
                        textToVideoPrompt = json.optString("textToVideoPrompt"),
                        imageToVideoPrompt = json.optString("imageToVideoPrompt"),
                        characterDescription = json.optString("characterDescription"),
                        cameraMovement = json.optString("cameraMovement"),
                        environmentAndLighting = json.optString("environmentAndLighting"),
                        actionsAndMovements = json.optString("actionsAndMovements"),
                        durationSuggestion = json.optString("durationSuggestion"),
                        continuityInstructions = json.optString("continuityInstructions"),
                    )
                )
            }

            CreativeToolType.SCENE_BUILDER -> {
                val safeCount = sceneCount.coerceIn(1, 20)
                val prompt = """
                    You are "AI Scene Builder" (صحنه‌بندی هوشمند), a senior film director and screenwriter inside AI Studio AR Master.
                    $langRule
                    Divide the following film/story idea into EXACTLY $safeCount sequential scenes.
                    Requirements:
                    1. Create a compelling title and short summary.
                    2. Create a master character & clothing consistency guide (exact face, hair, age, colors, outfits).
                    3. EVERY scene MUST include: sceneNumber, title, location, characters (matching consistency guide), actions, cameraAngleAndMovement, natural dialogue (in Persian when Persian is selected!), fullSceneScript, standalone detailed videoPrompt (explicitly repeating key character & clothing traits for visual continuity!), and suggestedDuration.
                    4. Write a satisfying finalEnding.
                    User film idea: $userInput
                """.trimIndent()
                val json = runStructuredJson(scenePlanSchema(), prompt)
                val arr: JSONArray = json.optJSONArray("scenes") ?: JSONArray()
                val parsedScenes = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(
                            SceneItem(
                                sceneNumber = obj.optInt("sceneNumber", i + 1),
                                title = obj.optString("title"),
                                location = obj.optString("location"),
                                characters = obj.optString("characters"),
                                actions = obj.optString("actions"),
                                cameraAngleAndMovement = obj.optString("cameraAngleAndMovement"),
                                dialogue = obj.optString("dialogue"),
                                fullSceneScript = obj.optString("fullSceneScript"),
                                videoPrompt = obj.optString("videoPrompt"),
                                suggestedDuration = obj.optString("suggestedDuration"),
                            )
                        )
                    }
                }
                CreativeOutput.Scenes(
                    ScenePlan(
                        title = json.optString("title"),
                        summary = json.optString("summary"),
                        charactersAndClothing = json.optString("charactersAndClothing"),
                        scenes = parsedScenes,
                        finalEnding = json.optString("finalEnding"),
                    )
                )
            }

            CreativeToolType.SCENE_SCRIPT,
            CreativeToolType.STORY,
            CreativeToolType.CONTINUE_STORY,
            CreativeToolType.DIALOGUE -> {
                val taskDirective = when (tool) {
                    CreativeToolType.SCENE_SCRIPT -> "Write a complete, vivid screenplay scene script with action lines, atmosphere, and natural spoken dialogue."
                    CreativeToolType.STORY -> "Write an engaging, well-paced complete short story with rich imagery and emotional arc."
                    CreativeToolType.CONTINUE_STORY -> "Seamlessly continue the provided story with matching tone, character voices, and rising tension."
                    CreativeToolType.DIALOGUE -> "Write sharp, expressive, emotionally grounded dialogue between the characters with brief stage directions."
                    else -> ""
                }
                val prompt = """
                    You are a professional screenwriter and novelist inside AI Studio AR Master.
                    $langRule
                    Task: $taskDirective
                    Also provide one optional matching visual AI prompt in bonusPrompt.
                    User input: $userInput
                """.trimIndent()
                val json = runStructuredJson(writingSchema(), prompt)
                CreativeOutput.Writing(
                    tool = tool,
                    data = WritingResult(
                        title = json.optString("title"),
                        subtitle = json.optString("subtitle"),
                        body = json.optString("body"),
                        bonusPrompt = json.optString("bonusPrompt"),
                    )
                )
            }
        }
    }
}
