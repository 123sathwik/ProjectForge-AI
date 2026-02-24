package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.projectpilot.ai.R
import com.projectpilot.ai.data.network.ProjectBlueprint
import com.projectpilot.ai.databinding.FragmentProjectBlueprintBinding
import com.projectpilot.ai.databinding.ItemBlueprintSectionBinding

import com.google.android.material.snackbar.Snackbar

class ProjectBlueprintFragment : Fragment() {

    private var _binding: FragmentProjectBlueprintBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }

    private val viewModel: ProjectAIViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectBlueprintBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ STEP 1: BUTTON RENAMING
        binding.btnGenerateCode.text = "Custom Modification"

        val blueprint = arguments?.getParcelable<ProjectBlueprint>("BLUEPRINT_DATA")
        val isOffline = arguments?.getBoolean("IS_OFFLINE") ?: false

        if (blueprint != null) {
            displayBlueprint(blueprint)
        } else {
            observeViewModel()
        }

        if (isOffline) {
            binding.btnGenerateCode.visibility = View.GONE
        }

        binding.btnGenerateCode.setOnClickListener {
            // ✅ STEP 1: ONLY navigate. DO NOT CALL API.
            findNavController().navigate(R.id.action_blueprint_to_customization)
        }
    }

    private fun observeViewModel() {
        viewModel.blueprintState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is BlueprintState.Loading -> {
                    binding.loadingProgress.visibility = View.VISIBLE
                    binding.errorText.visibility = View.GONE
                }
                is BlueprintState.Success -> {
                    binding.loadingProgress.visibility = View.GONE
                    displayBlueprint(state.blueprint)
                }
                is BlueprintState.Error -> {
                    binding.loadingProgress.visibility = View.GONE
                    binding.errorText.visibility = View.VISIBLE
                    binding.errorText.text = state.message
                }
                else -> {}
            }
        }
    }

    private fun displayBlueprint(blueprint: ProjectBlueprint?) {
        binding.sectionsList.removeAllViews()

        val tech = blueprint?.recommendedTechStack
        // Professional fallback: "Generating intelligent analysis..."
        val fallback = "Generating intelligent analysis..."

        binding.frontendText.text = tech?.frontend?.ifEmpty { fallback } ?: fallback
        binding.backendText.text = tech?.backend?.ifEmpty { fallback } ?: fallback
        binding.databaseText.text = tech?.database?.ifEmpty { fallback } ?: fallback
        binding.apiText.text = tech?.apis?.ifEmpty { fallback } ?: fallback

        val sections = listOf(
            Triple("ℹ️", "Project Overview", blueprint?.projectOverview?.ifEmpty { fallback } ?: fallback),
            Triple("📊", "Market Analysis", blueprint?.marketAnalysis?.ifEmpty { fallback } ?: fallback),
            Triple("🧠", "Similar Projects", blueprint?.similarProjects?.takeIf { it.isNotEmpty() }?.joinToString("\n• ", prefix = "• ") ?: fallback),
            Triple("🏗️", "System Architecture", blueprint?.systemArchitecture?.ifEmpty { fallback } ?: fallback),
            Triple("🛡️", "Core Architecture", blueprint?.codeArchitecture?.ifEmpty { fallback } ?: fallback), // Mapped to code architecture for now
            Triple("📐", "Diagram Explanation", blueprint?.architectureDiagramExplanation?.ifEmpty { fallback } ?: fallback),
            Triple("📂", "Implementation Strategy", blueprint?.implementationStrategy?.ifEmpty { fallback } ?: fallback),
            Triple("📁", "Folder Structure", blueprint?.folderStructure?.ifEmpty { fallback } ?: fallback),
            Triple("🧩", "Core Modules", blueprint?.coreModulesDescription?.ifEmpty { fallback } ?: fallback),
            Triple("🐙", "Database Design", blueprint?.databaseDesign?.ifEmpty { fallback } ?: fallback),
            Triple("🚀", "Setup Guide", blueprint?.setupGuide?.takeIf { it.isNotEmpty() }?.joinToString("\n• ", prefix = "• ") ?: fallback),
            Triple("🗺️", "Development Roadmap", blueprint?.developmentRoadmap?.takeIf { it.isNotEmpty() }?.joinToString("\n• ", prefix = "• ") ?: fallback)
        )

        sections.forEach { (icon, title, content) ->
            val sectionBinding = ItemBlueprintSectionBinding.inflate(layoutInflater, binding.sectionsList, false)
            sectionBinding.sectionIcon.text = icon
            sectionBinding.sectionTitle.text = title
            sectionBinding.sectionContent.text = content

            sectionBinding.cardHeader.setOnClickListener {
                val expanded = sectionBinding.contentContainer.visibility == View.VISIBLE
                sectionBinding.contentContainer.visibility = if (expanded) View.GONE else View.VISIBLE
                sectionBinding.expandIcon.rotation = if (expanded) 0f else 180f
            }
            binding.sectionsList.addView(sectionBinding.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}