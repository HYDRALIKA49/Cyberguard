package com.example.cyberguard.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Apply slide-up animation
        val slideUp = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up)
        binding.root.startAnimation(slideUp)

        // Animate security score
        animateSecurityScore()

        // Setup click listeners for all cards
        setupCardClickListeners()
    }

    private fun animateSecurityScore() {
        val targetScore = 85
        val tvScore = binding.tvSecurityScore
        val progressBar = binding.securityProgress

        var current = 0
        android.os.Handler(android.os.Looper.getMainLooper()).post(object : Runnable {
            override fun run() {
                if (current <= targetScore) {
                    tvScore.text = "$current/100"
                    progressBar.progress = current
                    current++
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(this, 30)
                }
            }
        })
    }

    private fun setupCardClickListeners() {
        // Risk Analyzer Card
        binding.cardRiskAnalyzer.setOnClickListener {
            navigateToFragment(RiskAnalyzerFragment(), "Risk Analyzer")
        }

        // Password Checker Card
        binding.cardPasswordChecker.setOnClickListener {
            navigateToFragment(AuthenticationFragment(), "Password Checker")
        }

        // Encryption Tool Card
        binding.cardEncryptionTool.setOnClickListener {
            navigateToFragment(CryptographyFragment(), "Encryption Tool")
        }

        // Attack Simulator Card - NOW USING AttackLabFragment
        binding.cardAttackSimulator.setOnClickListener {
            navigateToFragment(AttackLabFragment(), "Attack Laboratory")
        }

        // Forensics Card
        binding.cardForensics.setOnClickListener {
            navigateToFragment(ForensicsFragment(), "Forensics")
        }

        // Cyber Law Card
        binding.cardCyberLaw.setOnClickListener {
            navigateToFragment(CyberLawFragment(), "Cyber Law")
        }
    }

    private fun navigateToFragment(fragment: Fragment, title: String) {
        // Update activity title
        (requireActivity() as? androidx.appcompat.app.AppCompatActivity)?.supportActionBar?.title = title

        // Replace fragment
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_up,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                R.anim.slide_up
            )
            .replace(R.id.contentFrame, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}