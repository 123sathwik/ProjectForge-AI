package com.projectpilot.ai.ui.project

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projectpilot.ai.data.model.ChatMessage
import com.projectpilot.ai.data.repository.AIRepository
import kotlinx.coroutines.launch

class ProjectAssistantViewModel : ViewModel() {

    private val aiRepository = AIRepository()

    private val _messages = MutableLiveData<List<ChatMessage>>(emptyList())
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val updated = _messages.value.orEmpty().toMutableList()
        updated.add(ChatMessage(text, true))
        _messages.value = updated
        
        requestAI(text)
    }

    private fun requestAI(prompt: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val reply = aiRepository.askDevelopmentAssistant(prompt)
                val updated = _messages.value.orEmpty().toMutableList()
                updated.add(ChatMessage(reply ?: "AI could not respond", false))
                _messages.postValue(updated)
            } catch (e: Exception) {
                val updated = _messages.value.orEmpty().toMutableList()
                updated.add(ChatMessage("AI Error: ${e.message}", false))
                _messages.postValue(updated)
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}
