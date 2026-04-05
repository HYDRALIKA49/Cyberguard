package com.example.cyberguard.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentRiskAnalyzerBinding

class RiskAnalyzerFragment : Fragment() {

    private var _binding: FragmentRiskAnalyzerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiskAnalyzerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinners()
        setupCalculateButton()
    }

    private fun setupSpinners() {
        // Asset Spinner
        val assets = arrayOf("Computer System", "Database Server", "Network Device", "Mobile Device", "Web Application")
        val assetAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, assets)
        assetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerAsset.adapter = assetAdapter

        // Impact Spinner
        val impacts = arrayOf("Low (1-3)", "Medium (4-6)", "High (7-10)")
        val impactAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, impacts)
        impactAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerImpact.adapter = impactAdapter
    }

    private fun setupCalculateButton() {
        binding.btnCalculateRisk.setOnClickListener {
            calculateRisk()
        }
    }

    private fun calculateRisk() {
        // Get selected threats
        val threats = mutableListOf<String>()
        if (binding.chkHacker.isChecked) threats.add("Hacker Attack")
        if (binding.chkMalware.isChecked) threats.add("Malware")
        if (binding.chkTheft.isChecked) threats.add("Physical Theft")
        if (binding.chkFire.isChecked) threats.add("Fire")

        // Get selected vulnerabilities
        val vulnerabilities = mutableListOf<String>()
        if (binding.chkWeakPassword.isChecked) vulnerabilities.add("Weak Password")
        if (binding.chkUnpatched.isChecked) vulnerabilities.add("Unpatched Software")
        if (binding.chkNoFirewall.isChecked) vulnerabilities.add("No Firewall")
        if (binding.chkNoAntivirus.isChecked) vulnerabilities.add("No Antivirus")

        // Get impact value
        val impactStr = binding.spinnerImpact.selectedItem.toString()
        val impact = when (impactStr) {
            "Low (1-3)" -> 2
            "Medium (4-6)" -> 5
            "High (7-10)" -> 8
            else -> 5
        }

        // Calculate risk
        val threatScore = threats.size * 3
        val vulnScore = vulnerabilities.size * 3
        val rawRisk = (threatScore * vulnScore * impact) / 100.0
        val riskScore = (rawRisk * 100).toInt().coerceIn(0, 100)

        // Determine risk level and color
        val (riskLevel, colorRes) = when {
            riskScore > 70 -> "HIGH RISK" to R.color.danger
            riskScore > 40 -> "MEDIUM RISK" to R.color.warning
            else -> "LOW RISK" to R.color.accent
        }

        // Update UI
        binding.tvRiskScore.text = "$riskScore/100"
        binding.tvRiskLevel.text = riskLevel
        binding.tvRiskLevel.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
        binding.riskProgress.progress = riskScore

        // Generate countermeasures
        val countermeasures = mutableListOf<String>()
        if ("Hacker Attack" in threats) {
            countermeasures.add("• Implement firewall and IDS")
            countermeasures.add("• Use strong authentication (MFA)")
        }
        if ("Malware" in threats) {
            countermeasures.add("• Install and update antivirus")
            countermeasures.add("• Regular system scans")
        }
        if ("Weak Password" in vulnerabilities) {
            countermeasures.add("• Enforce strong password policy")
            countermeasures.add("• Minimum 8 characters with mix of cases, numbers, symbols")
        }
        if ("Unpatched Software" in vulnerabilities) {
            countermeasures.add("• Enable automatic updates")
            countermeasures.add("• Regular vulnerability scanning")
        }
        if ("No Firewall" in vulnerabilities) {
            countermeasures.add("• Enable and configure firewall")
        }
        if ("No Antivirus" in vulnerabilities) {
            countermeasures.add("• Install reputable antivirus software")
        }

        binding.tvCountermeasures.text = if (countermeasures.isNotEmpty()) {
            countermeasures.joinToString("\n")
        } else {
            "• No specific countermeasures required. Maintain basic security hygiene."
        }

        binding.resultCard.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}