package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.projectpilot.ai.R
import com.projectpilot.ai.data.database.ProjectDatabase
import com.projectpilot.ai.data.repository.ProjectRepository
import com.projectpilot.ai.databinding.FragmentProjectsBinding
import com.projectpilot.ai.ui.dashboard.ProjectAdapter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ProjectsFragment : Fragment() {

    private var _binding: FragmentProjectsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProjectsViewModel by viewModels {
        val dao = ProjectDatabase.getDatabase(requireContext()).projectDao()
        val repo = ProjectRepository(dao)
        ProjectsViewModelFactory(repo)
    }

    private lateinit var projectAdapter: ProjectAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeData()

        binding.btnStartNew.setOnClickListener {
            findNavController().navigate(R.id.navigation_dashboard)
        }
    }

    private fun setupRecyclerView() {
        projectAdapter = ProjectAdapter(
            onOpenClick = { project ->
                val bundle = Bundle().apply {
                    putString("PROJECT_ID", project.id)
                    putBoolean("VIEW_ONLY", true)
                }
                findNavController().navigate(R.id.navigation_project_implementation, bundle)
            },
            onAnalyzeClick = { project ->
                val bundle = Bundle().apply {
                    putString("projectId", project.id)
                }
                findNavController().navigate(R.id.navigation_project_analysis, bundle)
            }
        )

        binding.rvProjects.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = projectAdapter
        }
    }

    private fun observeData() {
        viewModel.projects.observe(viewLifecycleOwner) { list ->
            if (list.isNullOrEmpty()) {
                binding.emptyState.visibility = View.VISIBLE
                binding.rvProjects.visibility = View.GONE
            } else {
                binding.emptyState.visibility = View.GONE
                binding.rvProjects.visibility = View.VISIBLE
                projectAdapter.submitList(list)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class ProjectsViewModelFactory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProjectsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
