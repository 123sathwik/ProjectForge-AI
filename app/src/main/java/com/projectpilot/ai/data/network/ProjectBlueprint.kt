package com.projectpilot.ai.data.network

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProjectBlueprint(
    val projectOverview: String = "",
    val marketAnalysis: String = "",
    val similarProjects: List<String> = emptyList(),
    val recommendedTechStack: TechStack = TechStack(),
    val systemArchitecture: String = "",
    val architectureDiagramExplanation: String = "",
    val implementationStrategy: String = "",
    val codeArchitecture: String = "",
    val folderStructure: String = "",
    val coreModulesDescription: String = "",
    val databaseDesign: String = "",
    val requiredApis: String = "",
    val githubRepositories: List<String> = emptyList(),
    val kaggleDatasets: List<String> = emptyList(),
    val setupGuide: List<String> = emptyList(),
    val developmentRoadmap: List<String> = emptyList(),
    val deploymentBlueprint: String = "",
    val beginnerGuidance: List<String> = emptyList(),
    val recommendedCommands: List<String> = emptyList(),
    val scalingStrategy: String = "",
    val futureEnhancements: String = "",
    val developmentOrder: List<String> = emptyList(),
    val errorPrediction: String = "",
    val folderIntelligence: String = "",
    val optimizationTips: String = ""
) : Parcelable

@Parcelize
data class TechStack(
    val frontend: String = "",
    val backend: String = "",
    val database: String = "",
    val apis: String = ""
) : Parcelable
