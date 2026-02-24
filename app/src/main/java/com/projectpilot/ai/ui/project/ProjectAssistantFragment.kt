package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.projectpilot.ai.R
import com.projectpilot.ai.databinding.FragmentProjectAssistantBinding
import com.projectpilot.ai.data.model.ChatMessage

class ProjectAssistantFragment : Fragment() {

    private var _binding: FragmentProjectAssistantBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }
    
    private val viewModel: ProjectAssistantViewModel by viewModels()
    private lateinit var chatAdapter: ChatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        observeViewModel()

        binding.toolbar.setNavigationIcon(R.drawable.ic_back)
        binding.toolbar.setNavigationOnClickListener { findNavController().popBackStack() }

        binding.btnSend.setOnClickListener {
            val msg = binding.etMessage.text?.toString()?.trim()
            if (!msg.isNullOrEmpty()) {
                viewModel.sendMessage(msg)
                binding.etMessage.text?.clear()
            }
        }
    }

    private fun setupUI() {
        chatAdapter = ChatAdapter()
        binding.chatRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = chatAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.messages.observe(viewLifecycleOwner) { list ->
            if (list == null) return@observe
            
            chatAdapter.submitList(list)
            
            binding.chatRecyclerView.post {
                if (list.isNotEmpty()) {
                    binding.chatRecyclerView.scrollToPosition(list.size - 1)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
