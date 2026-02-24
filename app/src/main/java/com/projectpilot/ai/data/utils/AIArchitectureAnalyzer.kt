package com.projectpilot.ai.data.utils

import com.projectpilot.ai.data.model.ProjectEntity
import com.projectpilot.ai.data.model.ProjectAnalysisUI

object AIArchitectureAnalyzer {

    fun analyze(project: ProjectEntity): ProjectAnalysisUI {
        return ProjectAnalysisUI(
            optimizedCodeGuide = generateOptimization(project),
            possibleErrors = predictErrors(project),
            folderStructure = suggestFolderStructure(project),
            mainDevelopmentFlow = identifyCoreModules(project),
            codingSuggestions = bestPractices(project)
        )
    }

    private fun generateOptimization(project: ProjectEntity): String {
        return project.optimizationTips.ifBlank { "Use modular architecture and clean code principles. Optimize database queries and use caching where applicable." }
    }

    private fun predictErrors(project: ProjectEntity): String {
        return project.errorPrediction.ifBlank { "• Dependency conflicts\n• API failure handling\n• Database schema mismatch\n• Authentication issues\n• Async threading problems" }
    }

    private fun suggestFolderStructure(project: ProjectEntity): String {
        return project.folderStructure.ifBlank { "app/\n ├ ui/\n ├ data/\n ├ repository/\n ├ api/\n ├ viewmodel/\n ├ utils/" }
    }

    private fun identifyCoreModules(project: ProjectEntity): String {
        return project.modules.ifBlank { "• Authentication\n• API Layer\n• Database Models\n• Business Logic\n• UI State Management" }
    }

    private fun bestPractices(project: ProjectEntity): String {
        return project.beginnerGuide.ifBlank { "Follow SOLID principles, use dependency injection (Hilt/Koin), and implement robust error handling." }
    }
}
