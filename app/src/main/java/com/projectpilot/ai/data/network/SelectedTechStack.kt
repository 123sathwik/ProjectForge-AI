package com.projectpilot.ai.data.network

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SelectedTechStack(
    val frontend: String = "Android",
    val backend: String = "Node.js",
    val database: String = "Firebase",
    val ai: String = "Groq"
) : Parcelable
