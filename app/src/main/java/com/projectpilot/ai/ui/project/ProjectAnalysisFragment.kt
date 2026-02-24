package com.projectpilot.ai.ui.project

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.projectpilot.ai.databinding.FragmentProjectAnalysisBinding
import com.projectpilot.ai.data.model.ProjectAnalysisUI
import com.projectpilot.ai.R

class ProjectAnalysisFragment : Fragment() {

    private var _binding: FragmentProjectAnalysisBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }
    private val viewModel: ProjectAIViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectAnalysisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()
        
        val projectId = arguments?.getString("projectId")
        if (projectId != null) {
            viewModel.loadProjectAnalysis(projectId)
        } else {
            Toast.makeText(requireContext(), "Project ID missing", Toast.LENGTH_SHORT).show()
        }

        binding.btnDone.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnAskAI.setOnClickListener {
            val bundle = Bundle().apply {
                putString("PROJECT_ID", projectId)
            }
            findNavController().navigate(R.id.navigation_project_assistant, bundle)
        }
    }

    private fun observeViewModel() {
        viewModel.deepAnalysisState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DeepAnalysisState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.loadingText.visibility = View.VISIBLE
                    binding.analysisScrollView.visibility = View.GONE
                }
                is DeepAnalysisState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                    binding.loadingText.visibility = View.GONE
                    binding.analysisScrollView.visibility = View.VISIBLE
                }
                is DeepAnalysisState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.loadingText.text = state.message
                    binding.loadingText.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }

        viewModel.analysisUI.observe(viewLifecycleOwner) { analysis ->
            displayAnalysis(analysis)
        }
    }

    private fun displayAnalysis(it: ProjectAnalysisUI) {
        binding.optimizationText.text = it.optimizedCodeGuide
        binding.errorText.text = it.possibleErrors
        binding.folderText.text = it.folderStructure
        binding.moduleText.text = it.mainDevelopmentFlow
        binding.suggestionText.text = it.codingSuggestions
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}