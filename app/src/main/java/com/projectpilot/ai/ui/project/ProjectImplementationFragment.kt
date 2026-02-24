package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.projectpilot.ai.R
import com.projectpilot.ai.data.network.ProjectBlueprint
import com.projectpilot.ai.databinding.FragmentProjectImplementationBinding
import com.projectpilot.ai.databinding.ItemBlueprintSectionBinding
import com.projectpilot.ai.data.model.ProjectEntity
import com.google.android.material.snackbar.Snackbar
import android.widget.LinearLayout
import android.view.ViewGroup.MarginLayoutParams
import androidx.lifecycle.lifecycleScope
import com.projectpilot.ai.data.database.ProjectDatabase
import com.projectpilot.ai.data.repository.ProjectRepository
import com.projectpilot.ai.data.network.TechStack

class ProjectImplementationFragment : Fragment() {

    private var _binding: FragmentProjectImplementationBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }
    private val viewModel: ProjectAIViewModel by activityViewModels()
    private val storageViewModel: ProjectStorageViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectImplementationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationIcon(R.drawable.ic_back)
        binding.toolbar.setNavigationOnClickListener { findNavController().popBackStack() }

        val projectId = arguments?.getString("PROJECT_ID")
        val isDeepAnalyze = arguments?.getBoolean("DEEP_ANALYZE", false) ?: false

        if (projectId != null) {
            loadSavedProject(projectId, isDeepAnalyze)
        } else {
            observeViewModel()
        }

        binding.btnFinish.setOnClickListener {
            saveCurrentProject()
        }
    }

    private fun saveCurrentProject() {
        val state = viewModel.blueprintState.value
        if (state is BlueprintState.Success) {
            val blueprint = state.blueprint
            
            try {
                // Determine tech stack string
                val tech = blueprint.recommendedTechStack
                val techString = "${tech.frontend}, ${tech.backend}, ${tech.database}"
                
                val projectEntity = ProjectEntity(
                    name = "Architect Project ${System.currentTimeMillis() % 10000}", 
                    idea = "AI Project Architect Report",
                    techStack = techString,
                    overview = blueprint.projectOverview,
                    analysis = blueprint.marketAnalysis,
                    implementationStrategy = blueprint.implementationStrategy,
                    architectureDiagram = blueprint.architectureDiagramExplanation,
                    systemArchitecture = blueprint.systemArchitecture,
                    codeArchitecture = blueprint.codeArchitecture,
                    folderStructure = blueprint.folderStructure,
                    modules = blueprint.coreModulesDescription,
                    roadmap = blueprint.developmentRoadmap.joinToString("\n"),
                    setupGuide = blueprint.setupGuide.joinToString("\n"),
                    databaseDesign = blueprint.databaseDesign,
                    requiredApis = blueprint.requiredApis,
                    githubRepos = blueprint.githubRepositories.joinToString("\n"),
                    kaggleDatasets = blueprint.kaggleDatasets.joinToString("\n"),
                    scalingStrategy = blueprint.scalingStrategy,
                    deploymentBlueprint = blueprint.deploymentBlueprint,
                    beginnerGuide = blueprint.beginnerGuidance.joinToString("\n"),
                    recommendedCommands = blueprint.recommendedCommands.joinToString("\n"),
                    futureEnhancements = blueprint.futureEnhancements,
                    developmentOrder = blueprint.developmentOrder.joinToString("\n"),
                    errorPrediction = blueprint.errorPrediction,
                    folderIntelligence = blueprint.folderIntelligence,
                    optimizationTips = blueprint.optimizationTips
                )

                storageViewModel.saveProject(projectEntity)
                viewModel.resetState()
                
                Snackbar.make(binding.root, "Project saved successfully ✅", Snackbar.LENGTH_SHORT).show()
                findNavController().navigate(R.id.navigation_dashboard)
                
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Failed to save project ❌", Snackbar.LENGTH_SHORT).show()
            }
        } else {
            findNavController().navigate(R.id.navigation_dashboard)
        }
    }

    private fun observeViewModel() {
        viewModel.blueprintState.observe(viewLifecycleOwner) { state ->
            if (state is BlueprintState.Success) {
                if (arguments?.getBoolean("DEEP_ANALYZE", false) == false) {
                    displayReport(state.blueprint)
                }
            }
        }

        viewModel.deepAnalysisState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DeepAnalysisState.Loading -> showLoading(true)
                is DeepAnalysisState.Success -> {
                    showLoading(false)
                    displayWorkspace(state.result)
                }
                is DeepAnalysisState.Error -> {
                    showLoading(false)
                    Snackbar.make(binding.root, "Analysis Error: ${state.message}", Snackbar.LENGTH_LONG).show()
                }
                else -> showLoading(false)
            }
        }

        viewModel.chatResponse.observe(viewLifecycleOwner) { response ->
            Snackbar.make(binding.root, "AI: $response", Snackbar.LENGTH_INDEFINITE)
                .setAction("Close") {}
                .show()
        }
    }

    private fun showLoading(show: Boolean) {
        binding.analysisLoading.visibility = if (show) View.VISIBLE else View.GONE
        binding.loadingText.visibility = if (show) View.VISIBLE else View.GONE
        binding.implementationList.visibility = if (show) View.GONE else View.VISIBLE
    }

    private fun displayReport(blueprint: ProjectBlueprint) {
        binding.implementationList.removeAllViews()
        binding.chatPanel.visibility = View.GONE
        binding.toolbar.title = "AI Architect Report"

        val fallback = "Generating intelligent analysis..."
        val sections = listOf(
            Triple("ℹ️", "Project Overview", blueprint.projectOverview),
            Triple("📊", "Market Trend Analysis", blueprint.marketAnalysis),
            Triple("🏗️", "Implementation Strategy", blueprint.implementationStrategy),
            Triple("⚙️", "System Architecture", blueprint.systemArchitecture),
            Triple("📂", "Code Architecture", blueprint.codeArchitecture),
            Triple("📁", "Folder Structure", blueprint.folderStructure),
            Triple("🐙", "Database Design", blueprint.databaseDesign),
            Triple("🔌", "Required APIs", blueprint.requiredApis),
            Triple("🚀", "Setup Guide", blueprint.setupGuide.joinToString("\n• ", "• ")),
            Triple("🗺️", "Development Roadmap", blueprint.developmentRoadmap.joinToString("\n• ", "• ")),
            Triple("⚠️", "Expected Development Errors", blueprint.errorPrediction),
            Triple("✨", "Code Optimization Tips", blueprint.optimizationTips)
        )

        sections.forEach { (icon, title, content) ->
            val sectionBinding = ItemBlueprintSectionBinding.inflate(layoutInflater, binding.implementationList, false)
            sectionBinding.sectionIcon.text = icon
            sectionBinding.sectionTitle.text = title
            sectionBinding.sectionContent.text = if (content.isNullOrBlank()) fallback else content

            sectionBinding.cardHeader.setOnClickListener {
                val expanded = sectionBinding.contentContainer.visibility == View.VISIBLE
                sectionBinding.contentContainer.visibility = if (expanded) View.GONE else View.VISIBLE
                sectionBinding.expandIcon.rotation = if (expanded) 0f else 180f
            }
            binding.implementationList.addView(sectionBinding.root)
        }
    }

    private fun displayWorkspace(result: com.projectpilot.ai.data.repository.DeepAnalysisResult) {
        binding.implementationList.removeAllViews()
        binding.chatPanel.visibility = View.VISIBLE
        binding.toolbar.title = "AI Dev Workspace"

        val sections = listOf(
            Triple("ℹ️", "1. Implementation Overview", result.overview),
            Triple("🏗️", "2. Coding Strategy", result.strategy),
            Triple("🚀", "3. Optimized Development Guide", result.guide),
            Triple("📁", "4. Folder Structure Breakdown", result.folderBreakdown),
            Triple("🧩", "5. Main Development Modules", result.modules),
            Triple("⚠️", "6. Error Prediction Engine", result.errorPrediction.joinToString("\n• ", "• ")),
            Triple("✨", "7. Best Coding Practices", result.bestPractices),
            Triple("⚖️", "8. Performance & Scalability", result.scalability)
        )

        sections.forEach { (icon, title, content) ->
            val sectionBinding = ItemBlueprintSectionBinding.inflate(layoutInflater, binding.implementationList, false)
            sectionBinding.sectionIcon.text = icon
            sectionBinding.sectionTitle.text = title
            sectionBinding.sectionContent.text = content

            sectionBinding.cardHeader.setOnClickListener {
                val expanded = sectionBinding.contentContainer.visibility == View.VISIBLE
                sectionBinding.contentContainer.visibility = if (expanded) View.GONE else View.VISIBLE
                sectionBinding.expandIcon.rotation = if (expanded) 0f else 180f
            }
            binding.implementationList.addView(sectionBinding.root)
        }

        binding.btnSendChat.setOnClickListener {
            val msg = binding.chatInput.text.toString()
            if (msg.isNotBlank()) {
                val blueprintState = viewModel.blueprintState.value
                if (blueprintState is BlueprintState.Success) {
                    viewModel.sendMessage(blueprintState.blueprint, msg)
                    binding.chatInput.text.clear()
                }
            }
        }
    }

    private fun loadSavedProject(id: String, isDeepAnalyze: Boolean) {
        val dao = ProjectDatabase.getDatabase(requireContext()).projectDao()
        val repo = ProjectRepository(dao)
        
        lifecycleScope.launchWhenStarted {
            val project = repo.getProjectById(id)
            if (project != null) {
                val blueprint = mapEntityToBlueprint(project)
                
                // Force state update
                (viewModel.blueprintState as? androidx.lifecycle.MutableLiveData)?.postValue(BlueprintState.Success(blueprint))

                if (isDeepAnalyze) {
                    viewModel.performDeepAnalysis(blueprint)
                } else {
                    displayReport(blueprint)
                }
            } else {
                Snackbar.make(binding.root, "Project not found", Snackbar.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun mapEntityToBlueprint(project: ProjectEntity): ProjectBlueprint {
        return ProjectBlueprint(
            projectOverview = project.overview,
            marketAnalysis = project.analysis,
            implementationStrategy = project.implementationStrategy,
            architectureDiagramExplanation = project.architectureDiagram,
            systemArchitecture = project.systemArchitecture,
            codeArchitecture = project.codeArchitecture,
            folderStructure = project.folderStructure,
            coreModulesDescription = project.modules,
            developmentRoadmap = project.roadmap.split("\n"),
            setupGuide = project.setupGuide.split("\n"),
            recommendedTechStack = TechStack(
                project.techStack.split(", ").getOrNull(0) ?: "",
                project.techStack.split(", ").getOrNull(1) ?: "",
                project.techStack.split(", ").getOrNull(2) ?: ""
            ),
            databaseDesign = project.databaseDesign,
            requiredApis = project.requiredApis,
            githubRepositories = project.githubRepos.split("\n"),
            kaggleDatasets = project.kaggleDatasets.split("\n"),
            scalingStrategy = project.scalingStrategy,
            deploymentBlueprint = project.deploymentBlueprint,
            beginnerGuidance = project.beginnerGuide.split("\n"),
            recommendedCommands = project.recommendedCommands.split("\n"),
            futureEnhancements = project.futureEnhancements,
            developmentOrder = project.developmentOrder.split("\n"),
            errorPrediction = project.errorPrediction,
            folderIntelligence = project.folderIntelligence,
            optimizationTips = project.optimizationTips
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
