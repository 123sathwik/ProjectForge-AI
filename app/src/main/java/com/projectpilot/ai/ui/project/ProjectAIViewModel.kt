package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projectpilot.ai.data.model.ProjectAnalysisUI
import com.projectpilot.ai.data.network.ProjectBlueprint
import com.projectpilot.ai.data.network.SelectedTechStack
import com.projectpilot.ai.data.network.TechStack
import com.projectpilot.ai.data.repository.ProjectAIRepository
import com.projectpilot.ai.data.repository.ProjectRepository
import com.projectpilot.ai.data.utils.AIArchitectureAnalyzer
import kotlinx.coroutines.*

class ProjectAIViewModel(application: android.app.Application) : androidx.lifecycle.AndroidViewModel(application) {

    private val aiRepository = ProjectAIRepository()
    private val projectRepository: ProjectRepository

    init {
        val dao = com.projectpilot.ai.data.database.ProjectDatabase.getDatabase(application).projectDao()
        projectRepository = ProjectRepository(dao)
    }

    private val _blueprintState = MutableLiveData<BlueprintState>(BlueprintState.Idle)
    val blueprintState: LiveData<BlueprintState> = _blueprintState

    private val _selectedTechStack = MutableLiveData<SelectedTechStack>(SelectedTechStack())
    val selectedTechStack: LiveData<SelectedTechStack> = _selectedTechStack

    fun updateTechStack(stack: SelectedTechStack) {
        _selectedTechStack.value = stack
    }

    fun generateBlueprint(idea: String, isRetry: Boolean = false) {
        if (!isRetry && _blueprintState.value is BlueprintState.Loading) return
        
        val trimmedIdea = idea.trim()
        if (trimmedIdea.isEmpty()) {
            _blueprintState.value = BlueprintState.Error("Project idea cannot be empty")
            return
        }

        val loadingMessage = if (isRetry) "Architect Optimizing Analysis..." else "AI Architect Designing Your Project..."
        _blueprintState.value = BlueprintState.Loading(loadingMessage)
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val plan = withTimeout(25000L) {
                    aiRepository.generateProjectPlan(trimmedIdea)
                }
                
                projectRepository.saveProjectPlan(
                    com.projectpilot.ai.data.network.ProjectRecord(
                        idea = trimmedIdea,
                        architectureResult = plan
                    )
                )

                _blueprintState.postValue(BlueprintState.Success(plan))
            } catch (e: Exception) {
                if (!isRetry && (e is TimeoutCancellationException || e is Exception)) {
                    withContext(Dispatchers.Main) {
                        generateBlueprint(trimmedIdea, true)
                    }
                } else {
                    _blueprintState.postValue(BlueprintState.Error("Architecting timed out or failed. Please check connection."))
                }
            }
        }
    }

    private val _chatResponse = MutableLiveData<String>()
    val chatResponse: LiveData<String> = _chatResponse

    fun sendMessage(blueprint: ProjectBlueprint, message: String) {
        viewModelScope.launch {
            try {
                val response = aiRepository.chatWithAssistant(blueprint, message)
                _chatResponse.postValue(response)
            } catch (e: Exception) {
                _chatResponse.postValue("Sorry, I'm having trouble connecting right now.")
            }
        }
    }

    private val _deepAnalysisState = MutableLiveData<DeepAnalysisState>(DeepAnalysisState.Idle)
    val deepAnalysisState: LiveData<DeepAnalysisState> = _deepAnalysisState

    fun performDeepAnalysis(blueprint: ProjectBlueprint) {
        _deepAnalysisState.value = DeepAnalysisState.Loading
        viewModelScope.launch {
            try {
                val result = aiRepository.performDeepProjectAnalysis(blueprint)
                _deepAnalysisState.postValue(DeepAnalysisState.Success(result))
            } catch (e: Exception) {
                _deepAnalysisState.postValue(DeepAnalysisState.Error(e.message ?: "Unknown error"))
            }
        }
    }

    private val _analysisUI = MutableLiveData<ProjectAnalysisUI>()
    val analysisUI: LiveData<ProjectAnalysisUI> = _analysisUI

    fun loadProjectAnalysis(projectId: String) {
        _deepAnalysisState.value = DeepAnalysisState.Loading
        viewModelScope.launch {
            try {
                val project = projectRepository.getProjectById(projectId)
                if (project != null) {
                    val analysis = AIArchitectureAnalyzer.analyze(project)
                    _analysisUI.postValue(analysis)
                    _deepAnalysisState.postValue(DeepAnalysisState.Idle)
                } else {
                    _deepAnalysisState.postValue(DeepAnalysisState.Error("Project not found"))
                }
            } catch (e: Exception) {
                _deepAnalysisState.postValue(DeepAnalysisState.Error(e.message ?: "Analysis failed"))
            }
        }
    }

    fun resetState() {
        _blueprintState.value = BlueprintState.Idle
        _deepAnalysisState.value = DeepAnalysisState.Idle
    }
}

sealed class DeepAnalysisState {
    object Idle : DeepAnalysisState()
    object Loading : DeepAnalysisState()
    data class Success(val result: com.projectpilot.ai.data.repository.DeepAnalysisResult) : DeepAnalysisState()
    data class Error(val message: String) : DeepAnalysisState()
}

sealed class BlueprintState {
    object Idle : BlueprintState()
    data class Loading(val message: String = "AI Architect Designing Your Project...") : BlueprintState()
    data class Success(val blueprint: ProjectBlueprint) : BlueprintState()
    data class CodeGenerated(val code: com.projectpilot.ai.data.network.ProjectCodeResponse, val zipFile: java.io.File) : BlueprintState()
    data class Error(val message: String) : BlueprintState()
}
