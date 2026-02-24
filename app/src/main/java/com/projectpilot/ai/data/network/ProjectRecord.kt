package com.projectpilot.ai.data.network

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class ProjectRecord(
    val idea: String,
    val architectureResult: ProjectBlueprint?,
    val selectedStack: Map<String, List<String>>? = null,
    val generatedStructure: ProjectCodeResponse? = null,
    @ServerTimestamp val timestamp: Timestamp? = null
)
