package com.projectpilot.ai.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.projectpilot.ai.databinding.FragmentDashboardBinding
import com.projectpilot.ai.ui.project.ProjectStorageViewModel
import com.projectpilot.ai.data.network.ProjectBlueprint
import com.projectpilot.ai.data.network.TechStack
import com.projectpilot.ai.R

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val storageViewModel: ProjectStorageViewModel by activityViewModels()
    private lateinit var projectAdapter: ProjectAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeProjects()

        binding.btnStartProject.setOnClickListener {
            findNavController().navigate(com.projectpilot.ai.R.id.action_dashboard_to_ideaInput)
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

        binding.projectRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.projectRecyclerView.adapter = projectAdapter
    }

    private fun observeProjects() {
        storageViewModel.allProjects.observe(viewLifecycleOwner) { projects ->
            projectAdapter.submitList(projects)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
