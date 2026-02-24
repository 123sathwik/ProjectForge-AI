package com.projectpilot.ai.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.projectpilot.ai.data.model.ProjectEntity
import com.projectpilot.ai.databinding.ItemProjectCardBinding
import java.text.SimpleDateFormat
import java.util.*

class ProjectAdapter(
    private val onOpenClick: (ProjectEntity) -> Unit,
    private val onAnalyzeClick: (ProjectEntity) -> Unit
) : ListAdapter<ProjectEntity, ProjectAdapter.ProjectViewHolder>(ProjectDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProjectViewHolder(private val binding: ItemProjectCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(project: ProjectEntity) {
            binding.projectName.text = project.name
            binding.projectTech.text = project.techStack
            
            val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            binding.projectDate.text = "Created: ${dateFormat.format(Date(project.createdAt))}"
            
            binding.btnOpen.setOnClickListener { onOpenClick(project) }
            binding.btnAnalyze.setOnClickListener { onAnalyzeClick(project) }
        }
    }

    class ProjectDiffCallback : DiffUtil.ItemCallback<ProjectEntity>() {
        override fun areItemsTheSame(oldItem: ProjectEntity, newItem: ProjectEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ProjectEntity, newItem: ProjectEntity): Boolean {
            return oldItem == newItem
        }
    }
}
