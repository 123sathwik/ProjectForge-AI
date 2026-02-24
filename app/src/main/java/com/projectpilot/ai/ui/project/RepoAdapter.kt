package com.projectpilot.ai.ui.project

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.projectpilot.ai.data.model.GitHubRepo
import com.projectpilot.ai.databinding.ItemRepoBinding

class RepoAdapter(private val onItemClick: (GitHubRepo) -> Unit) : RecyclerView.Adapter<RepoAdapter.RepoViewHolder>() {

    private var repos: List<GitHubRepo> = emptyList()

    fun submitList(list: List<GitHubRepo>) {
        repos = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RepoViewHolder {
        val binding = ItemRepoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RepoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RepoViewHolder, position: Int) {
        holder.bind(repos[position])
    }

    override fun getItemCount(): Int = repos.size

    inner class RepoViewHolder(private val binding: ItemRepoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(repo: GitHubRepo) {
            binding.repoName.text = repo.name
            binding.repoDescription.text = repo.description
            binding.root.setOnClickListener { onItemClick(repo) }
        }
    }
}
