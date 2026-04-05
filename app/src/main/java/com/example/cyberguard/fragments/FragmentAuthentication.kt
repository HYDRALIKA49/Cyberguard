package com.example.cyberguard.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentAuthenticationBinding
import java.util.regex.Pattern
import kotlin.math.pow

class FragmentAuthentication : Fragment() {

    private var _binding: FragmentAuthenticationBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthenticationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupPasswordStrengthChecker()
        setupMfaSimulator()
        setupRbacDemo()
    }

    // ==================== PASSWORD STRENGTH CHECKER ====================

    private fun setupPasswordStrengthChecker() {
        binding.etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                checkPasswordStrength(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun checkPasswordStrength(password: String) {
        var score = 0
        val feedback = mutableListOf<String>()

        if (password.isEmpty()) {
            binding.tvStrengthLabel.text = "Strength: "
            binding.passwordProgress.progress = 0
            binding.tvFeedback.text = ""
            return
        }

        // 1. Length Check (0-2 points)
        when {
            password.length >= 12 -> {
                score += 2
                feedback.add("✓ Good length (12+ characters)")
            }
            password.length >= 8 -> {
                score += 1
                feedback.add("⚠️ Use at least 12 characters for better security")
            }
            else -> {
                feedback.add("❌ Password too short (minimum 8 characters)")
            }
        }

        // 2. Uppercase Letters
        if (password.any { it.isUpperCase() }) {
            score += 1
            feedback.add("✓ Contains uppercase letters")
        } else {
            feedback.add("❌ Add uppercase letters (A-Z)")
        }

        // 3. Lowercase Letters
        if (password.any { it.isLowerCase() }) {
            score += 1
            feedback.add("✓ Contains lowercase letters")
        } else {
            feedback.add("❌ Add lowercase letters (a-z)")
        }

        // 4. Numbers
        if (password.any { it.isDigit() }) {
            score += 1
            feedback.add("✓ Contains numbers")
        } else {
            feedback.add("❌ Add numbers (0-9)")
        }

        // 5. Special Characters
        val specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?/~`"
        if (password.any { it in specialChars }) {
            score += 1
            feedback.add("✓ Contains special characters")
        } else {
            feedback.add("❌ Add special characters (!@#$%^&*)")
        }

        // 6. No Common Patterns (Bonus)
        val commonPatterns = listOf(
            "password", "123456", "qwerty", "admin", "letmein",
            "welcome", "123123", "abc123", "password123"
        )
        val lowerPass = password.lowercase()
        if (commonPatterns.none { lowerPass.contains(it) }) {
            score += 1
        } else {
            feedback.add(0, "⚠️ Avoid common passwords like 'password', '123456'")
            score = (score - 1).coerceAtLeast(0)
        }

        // 7. No Repeating Characters (Bonus)
        val hasRepeating = (0 until password.length - 2).any { i ->
            password[i] == password[i + 1] && password[i] == password[i + 2]
        }
        if (!hasRepeating && password.length > 3) {
            score += 1
        } else if (hasRepeating) {
            feedback.add("⚠️ Avoid repeating characters (like 'aaa')")
            score = (score - 1).coerceAtLeast(0)
        }

        // Normalize score to 0-10 range for progress bar
        val normalizedScore = (score * 10 / 8).coerceIn(0, 10)

        // Determine strength level and color
        val result = when (score) {
            in 0..2 -> Triple("VERY WEAK", R.color.danger, R.color.danger)
            in 3..4 -> Triple("WEAK", R.color.danger, R.color.danger)
            in 5..6 -> Triple("MEDIUM", R.color.warning, R.color.warning)
            in 7..8 -> Triple("STRONG", R.color.accent, R.color.accent)
            else -> Triple("VERY STRONG", R.color.primary, R.color.primary)
        }
        val strengthText = result.first
        val strengthColor = result.second
        val progressColor = result.third

        // Update UI
        binding.tvStrengthLabel.text = "Strength: $strengthText"
        binding.tvStrengthLabel.setTextColor(ContextCompat.getColor(requireContext(), strengthColor))
        binding.passwordProgress.progress = normalizedScore
        binding.passwordProgress.progressTintList = ContextCompat.getColorStateList(requireContext(), progressColor)

        // Show feedback (show only first 3-4 most important)
        val displayFeedback = feedback.take(4).joinToString("\n")
        binding.tvFeedback.text = displayFeedback
        binding.tvFeedback.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_medium))

        // Calculate estimated crack time
        val crackTime = estimateCrackTime(password, score)
        binding.tvCrackTime.text = crackTime
    }

    private fun estimateCrackTime(password: String, score: Int): String {
        val complexity = when {
            password.any { it in "!@#$%^&*()" } -> 70  // Special chars
            password.any { it.isDigit() } -> 36       // Alphanumeric
            else -> 26                                 // Letters only
        }

        val combinations = complexity.toDouble().pow(password.length.toDouble())
        val secondsPerAttempt = 1e9 // 1 billion attempts per second

        val crackSeconds = combinations / secondsPerAttempt

        return when {
            crackSeconds < 60.0 -> "Estimated crack time: < 1 minute"
            crackSeconds < 3600.0 -> "Estimated crack time: ${(crackSeconds / 60).toInt()} minutes"
            crackSeconds < 86400.0 -> "Estimated crack time: ${(crackSeconds / 3600).toInt()} hours"
            crackSeconds < 31536000.0 -> "Estimated crack time: ${(crackSeconds / 86400).toInt()} days"
            else -> "Estimated crack time: > 1 year (Very Secure!)"
        }
    }

    // ==================== MFA SIMULATOR ====================

    private fun setupMfaSimulator() {
        binding.btnVerifyOtp.setOnClickListener {
            val enteredOtp = binding.etOtp.text.toString()
            val correctOtp = "123456" // Demo OTP

            if (enteredOtp == correctOtp) {
                binding.tvMfaResult.text = "✅ Authentication Successful! Access Granted."
                binding.tvMfaResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent))
                Toast.makeText(requireContext(), "2FA Verified! Access Granted", Toast.LENGTH_SHORT).show()
            } else {
                binding.tvMfaResult.text = "❌ Invalid OTP! Access Denied."
                binding.tvMfaResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
                Toast.makeText(requireContext(), "Invalid OTP! Access Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ==================== RBAC DEMO ====================

    private fun setupRbacDemo() {
        binding.rgRole.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbStudent -> showStudentPermissions()
                R.id.rbTeacher -> showTeacherPermissions()
                R.id.rbAdmin -> showAdminPermissions()
            }
        }

        // Set default selection
        binding.rbStudent.isChecked = true
        showStudentPermissions()
    }

    private fun showStudentPermissions() {
        val permissions = """
            📚 STUDENT ROLE PERMISSIONS:
            
            ✓ View own marks
            ✓ Submit assignments
            ✓ View timetable
            ✓ Access library portal
            ✓ View attendance
            ✓ Update profile (limited)
            
            ✗ Cannot enter/change marks
            ✗ Cannot access admin panel
            ✗ Cannot modify system settings
            ✗ Cannot view other students' data
        """.trimIndent()

        binding.tvPermissions.text = permissions
        binding.tvPermissions.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
    }

    private fun showTeacherPermissions() {
        val permissions = """
            👨‍🏫 TEACHER ROLE PERMISSIONS:
            
            ✓ View all students
            ✓ Enter and modify marks
            ✓ Upload course materials
            ✓ View attendance reports
            ✓ Create assignments
            ✓ Grade submissions
            ✓ Communicate with students
            
            ✗ Cannot modify system settings
            ✗ Cannot access financial data
            ✗ Cannot create admin accounts
        """.trimIndent()

        binding.tvPermissions.text = permissions
        binding.tvPermissions.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
    }

    private fun showAdminPermissions() {
        val permissions = """
            👑 ADMIN ROLE PERMISSIONS:
            
            ✓ Full system access
            ✓ Manage users (create, modify, delete)
            ✓ Manage all roles and permissions
            ✓ View system logs
            ✓ Configure system settings
            ✓ Manage courses and departments
            ✓ Access all data
            ✓ Generate reports
            ✓ Manage security settings
            
            ⚠️ FULL ADMINISTRATIVE PRIVILEGES
        """.trimIndent()

        binding.tvPermissions.text = permissions
        binding.tvPermissions.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}