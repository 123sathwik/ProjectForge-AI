package com.projectpilot.ai.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.projectpilot.ai.databinding.FragmentCreateProjectBinding

class CreateProjectFragment : Fragment() {

    private var _binding: FragmentCreateProjectBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding should not be null when view is active" }
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateProjectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        binding.btnSubmitProject.setOnClickListener {
            saveProject()
        }
    }

    private fun saveProject() {
        val name = binding.projectNameInput.text.toString().trim()
        val description = binding.projectDescriptionInput.text.toString().trim()
        val domain = binding.projectDomainInput.text.toString().trim()
        val userId = auth.currentUser?.uid

        if (name.isEmpty() || description.isEmpty() || domain.isEmpty()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (userId == null) {
            Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSubmitProject.isEnabled = false
        
        val project = hashMapOf(
            "name" to name,
            "description" to description,
            "domain" to domain,
            "ownerId" to userId,
            "timestamp" to com.google.firebase.Timestamp.now()
        )

        firestore.collection("projects")
            .add(project)
            .addOnSuccessListener {
                val bundle = Bundle().apply {
                    putString("projectName", name)
                    putString("projectDescription", description)
                    putString("projectDomain", domain)
                }
                findNavController().navigate(com.projectpilot.ai.R.id.action_createProject_to_analysis, bundle)
            }
            .addOnFailureListener { e ->
                binding.btnSubmitProject.isEnabled = true
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
