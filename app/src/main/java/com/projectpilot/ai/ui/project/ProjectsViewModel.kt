package com.projectpilot.ai.ui.project

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.projectpilot.ai.data.model.ProjectEntity
import com.projectpilot.ai.data.repository.ProjectRepository

class ProjectsViewModel(
    private val repository: ProjectRepository
) : ViewModel() {

    val projects: LiveData<List<ProjectEntity>> =
        repository.getAllProjects().asLiveData()
}
