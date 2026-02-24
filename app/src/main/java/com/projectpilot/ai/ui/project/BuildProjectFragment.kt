package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.projectpilot.ai.R
import com.projectpilot.ai.databinding.FragmentBuildProjectBinding

class BuildProjectFragment : Fragment() {

    private var _binding: FragmentBuildProjectBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }

    private val viewModel: ProjectAIViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBuildProjectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.blueprintState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is BlueprintState.Loading -> {
                    // ✅ STEP 8: Standardized Loading text
                    binding.statusText.text = state.message
                    binding.lottieAnimation.visibility = View.VISIBLE
                    binding.lottieAnimation.playAnimation()
                    binding.errorMessage.visibility = View.GONE
                    binding.btnDownloadZip.visibility = View.GONE
                }

                is BlueprintState.Success -> {
                    // ✅ STEP 3 & 9: Navigate to Professional Architect Report
                    findNavController().navigate(R.id.action_build_to_implementation)
                }

                is BlueprintState.Error -> {
                    binding.statusText.text = "Architecting Failed"
                    binding.errorMessage.visibility = View.VISIBLE
                    binding.errorMessage.text = state.message
                    binding.lottieAnimation.cancelAnimation()
                    binding.lottieAnimation.visibility = View.GONE
                }
                
                else -> {}
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}