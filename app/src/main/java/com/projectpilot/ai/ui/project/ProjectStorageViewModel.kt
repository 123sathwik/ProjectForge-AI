package com.projectpilot.ai.ui.project

import android.app.Application
import androidx.lifecycle.*
import com.projectpilot.ai.data.database.ProjectDatabase
import com.projectpilot.ai.data.model.ProjectEntity
import com.projectpilot.ai.data.repository.ProjectRepository
import kotlinx.coroutines.launch

class ProjectStorageViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository
    val allProjects: LiveData<List<ProjectEntity>>

    private val _saveStatus = MutableLiveData<Boolean?>()
    val saveStatus: LiveData<Boolean?> = _saveStatus

    init {
        val projectDao = ProjectDatabase.getDatabase(application).projectDao()
        repository = ProjectRepository(projectDao)
        allProjects = repository.getAllProjects().asLiveData()
    }

    fun saveProject(project: ProjectEntity) {
        viewModelScope.launch {
            try {
                repository.saveProject(project)
                _saveStatus.postValue(true)
            } catch (e: Exception) {
                _saveStatus.postValue(false)
            }
        }
    }

    fun resetSaveStatus() {
        _saveStatus.value = null
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }
}
