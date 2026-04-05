package com.example.cyberguard.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.cyberguard.auth.SessionManager
import com.example.cyberguard.databinding.FragmentEditProfileBinding

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())

        setupUI()

        return binding.root
    }

    private fun setupUI() {
        binding.etUsername.setText(sessionManager.getUsername())
        binding.etEmail.setText(sessionManager.getEmail())

        binding.btnSave.setOnClickListener {
            val newUsername = binding.etUsername.text.toString().trim()
            val newEmail = binding.etEmail.text.toString().trim()

            if (newUsername.isNotEmpty()) {
                sessionManager.saveSession(newUsername, newEmail)
                Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            } else {
                binding.tilUsername.error = "Username cannot be empty"
            }
        }

        binding.btnCancel.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}