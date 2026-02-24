package com.projectpilot.ai.data.network

data class GroqRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double = 0.3,
    val response_format: ResponseFormat? = null
)

data class ResponseFormat(
    val type: String = "json_object"
)
