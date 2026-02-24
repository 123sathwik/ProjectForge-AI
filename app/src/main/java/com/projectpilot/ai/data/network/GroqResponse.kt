package com.projectpilot.ai.data.network

data class GroqResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)
