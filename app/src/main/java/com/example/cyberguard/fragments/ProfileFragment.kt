package com.example.cyberguard.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.cyberguard.R
import com.example.cyberguard.auth.SessionManager
import com.example.cyberguard.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        
        setupProfile()
        
        binding.btnEditProfile.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, EditProfileFragment())
                .addToBackStack(null)
                .commit()
        }
        
        return binding.root
    }

    private fun setupProfile() {
        binding.profileName.text = sessionManager.getUsername() ?: "Agent_CyberGuard"
        binding.tvProfileEmail.text = sessionManager.getEmail() ?: "admin@cyberguard.network"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}