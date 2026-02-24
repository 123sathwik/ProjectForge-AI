package com.projectpilot.ai.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.projectpilot.ai.data.network.ProjectRecord
import com.projectpilot.ai.data.database.ProjectDao
import com.projectpilot.ai.data.model.ProjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ProjectRepository(private val projectDao: ProjectDao) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun saveProjectPlan(record: ProjectRecord): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("User not authenticated"))
        
        return try {
            // Save to top-level "projects" collection as requested in Step 5
            val docRef = firestore.collection("projects").document()
            docRef.set(record.architectureResult!!).await() // Save the entire blueprint object
            
            // Also save to user's collection for legacy support/access
            firestore.collection("users")
                .document(uid)
                .collection("projects")
                .document(docRef.id)
                .set(record)
                .await()

            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllProjects(): Flow<List<ProjectEntity>> {
        return projectDao.getAllProjects()
    }

    suspend fun getProjectById(id: String): ProjectEntity? {
        return projectDao.getProjectById(id)
    }

    suspend fun saveProject(project: ProjectEntity) {
        withContext(Dispatchers.IO) {
            try {
                // 1. Save locally (Room)
                projectDao.insertProject(project)
                Log.d("ProjectRepository", "Project saved locally: ${project.name}")

                // 2. Sync with Firebase
                syncWithFirebase(project)
            } catch (e: Exception) {
                Log.e("ProjectRepository", "Error saving project: ${e.message}")
                throw e
            }
        }
    }

    private fun syncWithFirebase(project: ProjectEntity) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userProjectsRef = firestore.collection("users")
                .document(currentUser.uid)
                .collection("projects")
                .document(project.id)

            userProjectsRef.set(project)
                .addOnSuccessListener {
                    Log.d("ProjectRepository", "Project synced with Firebase")
                }
                .addOnFailureListener { e ->
                    Log.w("ProjectRepository", "Firebase sync failed: ${e.message}")
                }
        }
    }

    suspend fun deleteProject(project: ProjectEntity) {
        withContext(Dispatchers.IO) {
            projectDao.deleteProject(project)
        }
    }
}
