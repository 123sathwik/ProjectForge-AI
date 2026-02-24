package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.projectpilot.ai.R
import com.projectpilot.ai.databinding.FragmentProjectIdeaInputBinding

class ProjectIdeaInputFragment : Fragment() {

    private var _binding: FragmentProjectIdeaInputBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }

    private val viewModel: ProjectAIViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding =
            FragmentProjectIdeaInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()

        binding.btnGeneratePlan.setOnClickListener {

            val name =
                binding.projectNameInput.text.toString().trim()

            val idea =
                binding.projectIdeaInput.text.toString().trim()

            if (name.isEmpty() || idea.isEmpty()) {
                Snackbar.make(
                    binding.root,
                    "Please enter both name and idea",
                    Snackbar.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // ✅ STEP 1 & 7: Button Click Protection & Loading State Initiation
            viewModel.generateBlueprint(
                "Project Name: $name\nIdea: $idea"
            )
        }
    }

    private fun observeViewModel() {

        viewModel.blueprintState.observe(viewLifecycleOwner) { state ->

            when (state) {

                is BlueprintState.Idle -> {
                    binding.btnGeneratePlan.isEnabled = true
                    binding.loadingProgress.visibility = View.GONE
                }

                is BlueprintState.Loading -> {
                    // ✅ STEP 1 & 7: DISABLE BUTTON
                    binding.btnGeneratePlan.isEnabled = false
                    binding.loadingProgress.visibility = View.VISIBLE
                }

                is BlueprintState.Success -> {
                    // ✅ STEP 2: NAVIGATE ONLY AFTER SUCCESS
                    binding.btnGeneratePlan.isEnabled = true
                    binding.loadingProgress.visibility = View.GONE

                    // ✅ STEP 4: PASS DATA USING SAFEARGS / BUNDLE
                    val bundle = Bundle().apply {
                        putParcelable("BLUEPRINT_DATA", state.blueprint)
                    }

                    findNavController().navigate(
                        R.id.action_ideaInput_to_blueprint,
                        bundle
                    )
                }

                is BlueprintState.Error -> {
                    // ✅ STEP 8: ERROR HANDLING UI
                    binding.btnGeneratePlan.isEnabled = true
                    binding.loadingProgress.visibility = View.GONE

                    Snackbar.make(
                        binding.root,
                        state.message,
                        Snackbar.LENGTH_LONG
                    ).show()
                }

                is BlueprintState.CodeGenerated -> {
                    // Handled in other screens
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}