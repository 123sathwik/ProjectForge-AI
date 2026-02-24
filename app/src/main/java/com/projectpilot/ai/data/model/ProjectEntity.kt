package com.projectpilot.ai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val idea: String,
    val techStack: String,
    val overview: String,
    val analysis: String,
    val implementationStrategy: String,
    val architectureDiagram: String,
    val systemArchitecture: String,
    val codeArchitecture: String,
    val folderStructure: String,
    val modules: String,
    val roadmap: String,
    val setupGuide: String,
    val databaseDesign: String = "",
    val requiredApis: String = "",
    val githubRepos: String = "",
    val kaggleDatasets: String = "",
    val scalingStrategy: String = "",
    val deploymentBlueprint: String = "",
    val beginnerGuide: String,
    val recommendedCommands: String = "",
    val futureEnhancements: String = "",
    val developmentOrder: String = "",
    val errorPrediction: String = "",
    val folderIntelligence: String = "",
    val optimizationTips: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
