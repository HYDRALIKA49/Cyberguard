package com.example.cyberguard.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentForensicsBinding
import com.example.cyberguard.utils.CryptoUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ForensicsFragment : Fragment() {

    private var _binding: FragmentForensicsBinding? = null
    private val binding get() = _binding!!
    private lateinit var cryptoUtils: CryptoUtils

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForensicsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cryptoUtils = CryptoUtils()
        setupFileIntegrity()
        setupLogAnalyzer()
        setupTimeline()
    }

    private fun setupFileIntegrity() {
        binding.btnGenerateHash.setOnClickListener {
            val text = binding.etFileContent.text.toString()

            if (text.isEmpty()) {
                Toast.makeText(requireContext(), "Enter file content", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val md5 = cryptoUtils.md5(text)
            val sha1 = cryptoUtils.sha1(text)
            val sha256 = cryptoUtils.sha256(text)

            binding.tvMD5.text = "MD5: $md5"
            binding.tvSHA1.text = "SHA-1: $sha1"
            binding.tvSHA256.text = "SHA-256: $sha256"
            binding.hashResultCard.visibility = View.VISIBLE

            // Store original hash for verification
            binding.btnVerifyHash.tag = sha256
        }

        binding.btnVerifyHash.setOnClickListener {
            val text = binding.etFileContent.text.toString()
            val originalHash = binding.btnVerifyHash.tag as? String ?: return@setOnClickListener

            if (text.isEmpty()) {
                Toast.makeText(requireContext(), "Enter file content", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentHash = cryptoUtils.sha256(text)

            if (currentHash == originalHash) {
                binding.tvIntegrityResult.text = "✅ File Integrity Verified! (No changes detected)"
                binding.tvIntegrityResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent))
            } else {
                binding.tvIntegrityResult.text = "❌ File Integrity FAILED! (File has been modified)"
                binding.tvIntegrityResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
            }

            binding.tvIntegrityResult.visibility = View.VISIBLE
        }
    }

    private fun setupLogAnalyzer() {
        binding.btnAnalyzeLog.setOnClickListener {
            val logText = binding.etLogs.text.toString()

            if (logText.isEmpty()) {
                Toast.makeText(requireContext(), "Enter logs to analyze", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val suspiciousEvents = analyzeLogs(logText)

            if (suspiciousEvents.isNotEmpty()) {
                binding.tvLogAnalysis.text = "⚠️ Suspicious Events Found:\n${suspiciousEvents.joinToString("\n")}"
                binding.tvLogAnalysis.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning))
            } else {
                binding.tvLogAnalysis.text = "✅ No suspicious events detected"
                binding.tvLogAnalysis.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent))
            }

            binding.tvLogAnalysis.visibility = View.VISIBLE
        }

        binding.btnLoadSampleLogs.setOnClickListener {
            binding.etLogs.setText(getSampleLogs())
        }
    }

    private fun analyzeLogs(logText: String): List<String> {
        val suspicious = mutableListOf<String>()
        val lines = logText.lines()

        for (line in lines) {
            val lowerLine = line.lowercase()

            // Check for failed logins
            if (("failed" in lowerLine || "invalid" in lowerLine) &&
                ("login" in lowerLine || "password" in lowerLine || "auth" in lowerLine)) {
                suspicious.add("🔴 Failed login attempt: $line")
            }

            // Check for SQL injection attempts
            if (("' or" in lowerLine || "union select" in lowerLine || "drop table" in lowerLine)) {
                suspicious.add("🔴 Possible SQL injection: $line")
            }

            // Check for XSS attempts
            if (("<script" in lowerLine || "onerror=" in lowerLine)) {
                suspicious.add("🔴 Possible XSS attempt: $line")
            }

            // Check for multiple attempts (brute force)
            if (("attempt" in lowerLine || "try" in lowerLine) &&
                ("multiple" in lowerLine || "too many" in lowerLine)) {
                suspicious.add("🟡 Multiple login attempts (possible brute force): $line")
            }

            // Check for unusual file access
            if (("access" in lowerLine || "open" in lowerLine) &&
                ("/etc/passwd" in lowerLine || "config" in lowerLine)) {
                suspicious.add("🔴 Unusual file access: $line")
            }
        }

        return suspicious.distinct()
    }

    private fun getSampleLogs(): String {
        return """
2024-03-20 10:15:23 INFO User admin logged in from 192.168.1.100
2024-03-20 10:16:45 INFO User john accessed file report.pdf
2024-03-20 10:17:12 WARNING Failed login attempt for user admin from 45.33.22.11
2024-03-20 10:17:15 WARNING Failed login attempt for user admin from 45.33.22.11
2024-03-20 10:17:18 WARNING Failed login attempt for user admin from 45.33.22.11
2024-03-20 10:17:21 INFO Successful login for user admin from 45.33.22.11
2024-03-20 10:18:30 INFO User admin accessed /etc/passwd
2024-03-20 10:19:45 ERROR SQL Error: ' OR '1'='1
2024-03-20 10:20:15 INFO User logged out
        """.trimIndent()
    }

    private fun setupTimeline() {
        binding.btnGenerateTimeline.setOnClickListener {
            val events = listOf(
                "10:15:23 - User login (normal)",
                "10:17:12 - Failed login attempt #1",
                "10:17:15 - Failed login attempt #2",
                "10:17:18 - Failed login attempt #3",
                "10:17:21 - Successful login after failures",
                "10:18:30 - Sensitive file access",
                "10:19:45 - SQL error detected",
                "10:20:15 - Logout"
            )

            val timelineText = events.joinToString("\n")
            binding.tvTimeline.text = timelineText

            val findings = mutableListOf<String>()
            findings.add("🔴 Brute force attack detected: 3 failed logins in 9 seconds")
            findings.add("🔴 Unauthorized file access: /etc/passwd")
            findings.add("🟡 SQL injection attempt detected")
            findings.add("ℹ️ Investigation recommendation: Block IP 45.33.22.11")

            binding.tvTimelineFindings.text = findings.joinToString("\n")
            binding.timelineResultCard.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}