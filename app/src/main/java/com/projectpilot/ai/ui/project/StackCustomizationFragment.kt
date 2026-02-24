package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.projectpilot.ai.R
import com.projectpilot.ai.data.network.SelectedTechStack
import com.projectpilot.ai.databinding.FragmentStackCustomizationBinding

class StackCustomizationFragment : Fragment() {

    private var _binding: FragmentStackCustomizationBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }
    private val viewModel: ProjectAIViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStackCustomizationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val idea = arguments?.getString("project_idea") ?: ""

        setupChipGroups()
        observeViewModel()

        binding.btnBuildProject.setOnClickListener {
            // ✅ STEP 3: Validate and Build
            val stack = getSelectedStack()
            
            if (stack.frontend.isEmpty() || stack.backend.isEmpty() || stack.database.isEmpty()) {
                Toast.makeText(context, "Please select at least one option for Frontend, Backend and Database", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Store in VM
            viewModel.updateTechStack(stack)
            
            // ✅ STEP 3: Safe Blueprint Generation flow
            // Note: In the new flow, "Build My Project" triggers the architectural report (21 sections)
            viewModel.generateBlueprint("Customized Project Idea: $idea\nSelected Stack: $stack")
            
            // Navigate to Loading/Analysis Screen
            // User requested navigating to "ProjectImplementationFragment" after success.
            // We can navigate to BuildProjectFragment (which handles the design loading animation) 
            // and from there navigate to Implementation once success is observed.
            findNavController().navigate(R.id.action_customization_to_build)
        }
    }

    private fun observeViewModel() {
        viewModel.blueprintState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is BlueprintState.Loading -> {
                    binding.btnBuildProject.isEnabled = false
                }
                else -> {
                    binding.btnBuildProject.isEnabled = true
                }
            }
        }
    }

    private fun setupChipGroups() {
        val frontendOptions = listOf("React", "Angular", "Android", "Flutter", "NextJS")
        frontendOptions.forEach { option ->
            val chip = Chip(requireContext())
            chip.text = option
            chip.isCheckable = true
            binding.frontendChipGroup.addView(chip)
        }

        val backendOptions = listOf("Node.js", "Spring Boot", "FastAPI", "Django")
        backendOptions.forEach { option ->
            val chip = Chip(requireContext())
            chip.text = option
            chip.isCheckable = true
            binding.backendChipGroup.addView(chip)
        }

        val dbOptions = listOf("Firebase", "MongoDB", "MySQL", "PostgreSQL")
        dbOptions.forEach { option ->
            val chip = Chip(requireContext())
            chip.text = option
            chip.isCheckable = true
            binding.databaseChipGroup.addView(chip)
        }

        val aiOptions = listOf("Groq", "OpenAI", "TensorFlow", "None")
        aiOptions.forEach { option ->
            val chip = Chip(requireContext())
            chip.text = option
            chip.isCheckable = true
            binding.aiChipGroup.addView(chip)
        }
    }

    private fun getSelectedStack(): SelectedTechStack {
        fun getSelection(group: com.google.android.material.chip.ChipGroup): String {
            for (i in 0 until group.childCount) {
                val chip = group.getChildAt(i) as Chip
                if (chip.isChecked) return chip.text.toString()
            }
            return ""
        }

        return SelectedTechStack(
            frontend = getSelection(binding.frontendChipGroup),
            backend = getSelection(binding.backendChipGroup),
            database = getSelection(binding.databaseChipGroup),
            ai = getSelection(binding.aiChipGroup)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
