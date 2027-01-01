package com.example.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAssistantRepository
import com.example.data.AiFloorPlanRecommendation
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

sealed interface AiPlanState {
    data object Idle : AiPlanState
    data object Loading : AiPlanState
    data class Success(val data: AiFloorPlanRecommendation) : AiPlanState
    data class Error(val message: String) : AiPlanState
}

class AiViewModel(
    private val aiRepository: AiAssistantRepository = AiAssistantRepository()
) : ViewModel() {

    private val history = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "Halo Teknisi! Saya AI Assistant RAB CCTV Smart. Tanyakan estimasi kamera, panjang kabel, pilihan DVR/NVR, HDD, atau perbandingan merek Dahua, Hikvision, Ezviz & UNV."
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _planState = MutableStateFlow<AiPlanState>(AiPlanState.Idle)
    val planState: StateFlow<AiPlanState> = _planState.asStateFlow()

    fun sendMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _isGenerating.value) return

        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = clean
        )
        _messages.value = _messages.value + userMsg
        _isGenerating.value = true
        _streamingText.value = ""

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamChatReply(
                    history = history.toList(),
                    userMessage = clean,
                    onChunk = { accumulated ->
                        _streamingText.value = accumulated
                    }
                )
                if (reply.isNotBlank()) {
                    history.add(content("user") { text(clean) })
                    history.add(content("model") { text(reply) })
                    _messages.value = _messages.value + ChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply
                    )
                } else {
                    _messages.value = _messages.value + ChatMessage(
                        id = "err_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "AI tidak mengembalikan jawaban. Silakan coba lagi.",
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("AiViewModel", "Chat timed out", e)
                _messages.value = _messages.value + ChatMessage(
                    id = "err_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "Permintaan AI kehabisan waktu. Silakan coba lagi.",
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiViewModel", "AI chat error", e)
                _messages.value = _messages.value + ChatMessage(
                    id = "err_${System.currentTimeMillis()}",
                    isUser = false,
                    text = e.localizedMessage ?: "Gagal terhubung ke layanan AI.",
                    isError = true
                )
            } finally {
                _streamingText.value = ""
                _isGenerating.value = false
            }
        }
    }

    fun requestFloorPlanRecommendation(buildingType: String, cameraCount: Int, notes: String = "") {
        if (_planState.value is AiPlanState.Loading) return
        _planState.value = AiPlanState.Loading

        viewModelScope.launch {
            try {
                val rec = aiRepository.generateFloorPlanRecommendation(buildingType, cameraCount, notes)
                _planState.value = AiPlanState.Success(rec)
            } catch (e: TimeoutCancellationException) {
                Log.e("AiViewModel", "Plan recommendation timed out", e)
                _planState.value = AiPlanState.Error("Analisis AI melebihi batas waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiViewModel", "Plan recommendation failed", e)
                _planState.value = AiPlanState.Error(e.localizedMessage ?: "Gagal menganalisis denah dengan AI.")
            }
        }
    }

    fun clearPlanState() {
        _planState.value = AiPlanState.Idle
    }
}
