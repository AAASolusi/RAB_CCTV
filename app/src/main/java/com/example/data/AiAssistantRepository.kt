package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiAssistantRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiFloorPlanRecommendation(
    val summary: String,
    val recommendedCameras: Int,
    val recommendedBrand: String,
    val estimatedCableMeters: Int,
    val recommendedDvrChannel: Int,
    val recommendedHddTb: Int,
    val placementTips: List<String>
)

class AiAssistantRepository {

    private val systemPromptText = """
        Anda adalah Asisten Teknik CCTV Profesional untuk aplikasi RAB CCTV Smart di Indonesia.
        Jawab selalu dalam Bahasa Indonesia yang ringkas, teknis, praktis, dan ramah teknisi.
        Fokus pada estimasi jumlah kamera, penempatan sudut pandang (indoor/outdoor/blind spot),
        pemilihan panjang kabel RG59+Power atau LAN Cat6 PoE, rekomendasi DVR/NVR, HDD surveillance,
        power supply, dan estimasi harga pasar Indonesia dalam Rupiah (Rp).
    """.trimIndent()

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPromptText) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val floorPlanSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Ringkasan rekomendasi denah kamera CCTV dalam Bahasa Indonesia"),
            "recommendedCameras" to Schema.integer(description = "Jumlah kamera ideal antara 2 sampai 16"),
            "recommendedBrand" to Schema.string(description = "Merek rekomendasi seperti Dahua, Hikvision, HiLook, Ezviz, Imou, atau UNV"),
            "estimatedCableMeters" to Schema.integer(description = "Estimasi total panjang kabel dalam meter"),
            "recommendedDvrChannel" to Schema.integer(description = "Channel DVR/NVR: 4, 8, 16, atau 32"),
            "recommendedHddTb" to Schema.integer(description = "Kapasitas HDD dalam TB"),
            "placementTips" to Schema.array(
                items = Schema.string(),
                description = "Daftar 3-5 titik pemasangan kamera strategis"
            )
        )
    )

    private fun createPlanModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPromptText) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = floorPlanSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryPlanModel by lazy {
        createPlanModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackPlanModel by lazy {
        createPlanModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        history: List<Content>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String {
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateFloorPlanRecommendation(
        buildingType: String,
        currentCameras: Int,
        areaNotes: String
    ): AiFloorPlanRecommendation {
        val prompt = """
            Berikan rekomendasi teknis penempatan CCTV optimal untuk bangunan tipe: $buildingType.
            Jumlah kamera saat ini di denah: $currentCameras kamera.
            Catatan tambahan: ${areaNotes.ifBlank { "Standar hunian/komersial dengan proteksi akses masuk dan area parkir." }}
        """.trimIndent()

        val jsonString = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI mengembalikan respons kosong.")
        }
        val json = JSONObject(jsonString)
        val tipsArray = json.optJSONArray("placementTips")
        val tips = mutableListOf<String>()
        if (tipsArray != null) {
            for (i in 0 until tipsArray.length()) {
                val tip = tipsArray.optString(i)
                if (tip.isNotBlank()) tips.add(tip)
            }
        }
        return AiFloorPlanRecommendation(
            summary = json.optString("summary", "Rekomendasi siap digunakan."),
            recommendedCameras = json.optInt("recommendedCameras", currentCameras).coerceIn(2, 16),
            recommendedBrand = json.optString("recommendedBrand", "Dahua"),
            estimatedCableMeters = json.optInt("estimatedCableMeters", currentCameras * 25).coerceAtLeast(20),
            recommendedDvrChannel = json.optInt("recommendedDvrChannel", recommendedDvrChannels(currentCameras)),
            recommendedHddTb = json.optInt("recommendedHddTb", 1).coerceIn(1, 16),
            placementTips = tips
        )
    }
}
