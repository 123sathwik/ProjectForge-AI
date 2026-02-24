package com.projectpilot.ai.data.repository

import com.projectpilot.ai.BuildConfig
import com.projectpilot.ai.data.network.GroqRequest
import com.projectpilot.ai.data.network.Message
import com.projectpilot.ai.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AIRepository {

    private val api = NetworkModule.api

    suspend fun askDevelopmentAssistant(prompt: String): String {
        val systemPrompt = "You are a senior full-stack software architect helping a developer build their project."
        
        val request = GroqRequest(
            model = "llama-3.1-8b-instant",
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = prompt)
            ),
            temperature = 0.5
        )

        return try {
            val response = withContext(Dispatchers.IO) {
                api.generatePlan("Bearer ${BuildConfig.GROQ_API_KEY}", request)
            }

            if (response != null && response.isSuccessful) {
                response.body()?.choices?.firstOrNull()?.message?.content 
                    ?: "AI Assistant could not process the request."
            } else {
                "AI Error: Connection unavailable or invalid response."
            }
        } catch (e: Exception) {
            "Network Error: Unable to reach AI Assistant. Check your connection."
        }
    }
}
