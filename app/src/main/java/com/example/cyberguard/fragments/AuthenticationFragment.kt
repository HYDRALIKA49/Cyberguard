package com.example.cyberguard.fragments

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.animation.doOnEnd
import androidx.fragment.app.Fragment
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentAuthenticationBinding

class AuthenticationFragment : Fragment() {

    private var _binding: FragmentAuthenticationBinding? = null
    private val binding get() = _binding!!

    // File system simulation
    private data class FileItem(
        val name: String,
        val owner: String,
        val content: String,
        val allowedRoles: List<String>,
        val sensitivity: String
    )

    private val fileSystem = mutableListOf(
        FileItem("Student_Records.xlsx", "Admin", "Student names, roll numbers, attendance", listOf("Admin", "Teacher"), "Confidential"),
        FileItem("Exam_Grades.xlsx", "Teacher", "Mid-term and final exam grades", listOf("Admin", "Teacher"), "Restricted"),
        FileItem("Salary_Data.xlsx", "HR", "Employee salary information", listOf("Admin", "HR"), "Top Secret"),
        FileItem("Public_Notice.pdf", "Admin", "College holiday schedule", listOf("Student", "Teacher", "Admin"), "Public"),
        FileItem("Server_Config.conf", "System", "Network configuration settings", listOf("Admin"), "Highly Confidential"),
        FileItem("Research_Paper.docx", "Teacher", "Research publication draft", listOf("Teacher", "Admin"), "Internal")
    )

    private var currentRole = "Student"
    private var currentUser = "Guest"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAuthenticationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupPasswordStrength()
        setupMFA()
        setupRBAC()
        setupFileSystemExplorer()
        setupAccessLogs()
    }

    private fun setupPasswordStrength() {
        binding.etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                checkPasswordStrength(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun checkPasswordStrength(password: String) {
        if (password.isEmpty()) {
            binding.tvStrengthLabel.text = "Strength: "
            binding.passwordProgress.progress = 0
            binding.tvFeedback.text = ""
            return
        }

        var score = 0
        val feedback = mutableListOf<String>()

        if (password.length >= 12) score += 2
        else if (password.length >= 8) { score += 1; feedback.add("⚠️ Use at least 12 characters") }
        else feedback.add("❌ Password too short")

        if (password.any { it.isUpperCase() }) score += 1 else feedback.add("❌ Add uppercase letters")
        if (password.any { it.isLowerCase() }) score += 1 else feedback.add("❌ Add lowercase letters")
        if (password.any { it.isDigit() }) score += 1 else feedback.add("❌ Add numbers")
        if (password.any { it in "!@#$%^&*()" }) score += 1 else feedback.add("❌ Add special characters")

        val strength = when (score) {
            in 0..2 -> "VERY WEAK" to R.color.danger
            in 3..4 -> "WEAK" to R.color.danger
            in 5..6 -> "MEDIUM" to R.color.warning
            else -> "STRONG" to R.color.accent
        }

        binding.tvStrengthLabel.text = "Strength: ${strength.first}"
        binding.tvStrengthLabel.setTextColor(ContextCompat.getColor(requireContext(), strength.second))
        binding.passwordProgress.progress = (score * 10 / 8).coerceIn(0, 10)
        binding.tvFeedback.text = feedback.take(3).joinToString("\n")

        binding.tvCrackTime.text = when {
            password.length > 10 && score > 5 -> "Estimated crack time: > 1 year (Very Secure!)"
            password.length > 8 -> "Estimated crack time: months"
            else -> "Estimated crack time: seconds"
        }
    }

    private fun setupMFA() {
        binding.btnVerifyOtp.setOnClickListener {
            if (binding.etOtp.text.toString() == "123456") {
                animateSuccess(binding.tvMfaResult, "✅ Authentication Successful! Access Granted.")
                Toast.makeText(requireContext(), "2FA Verified!", Toast.LENGTH_SHORT).show()
            } else {
                animateError(binding.tvMfaResult, "❌ Invalid OTP! Access Denied.")
            }
        }
    }

    private fun setupRBAC() {
        binding.rgRole.setOnCheckedChangeListener { _, checkedId ->
            currentRole = when (checkedId) {
                R.id.rbStudent -> "Student"
                R.id.rbTeacher -> "Teacher"
                else -> "Admin"
            }
            currentUser = currentRole

            updatePermissionsDisplay()
            refreshFileExplorer()
            addAccessLog("Role changed to: $currentRole")

            // Animate role change
            animateRoleChange()
        }
        binding.rbStudent.isChecked = true
    }

    private fun animateRoleChange() {
        val scaleX = ObjectAnimator.ofFloat(binding.tvPermissions, "scaleX", 1f, 1.05f, 1f)
        val scaleY = ObjectAnimator.ofFloat(binding.tvPermissions, "scaleY", 1f, 1.05f, 1f)
        val animSet = AnimatorSet()
        animSet.playTogether(scaleX, scaleY)
        animSet.duration = 300
        animSet.start()
    }

    private fun updatePermissionsDisplay() {
        val permissions = when (currentRole) {
            "Student" -> """
                👨‍🎓 STUDENT ROLE PERMISSIONS:
                
                ✅ File Access:
                • Read Public files
                • View own records
                • Submit assignments
                
                ❌ Restricted:
                • Cannot view grades (Teacher only)
                • Cannot access salary data
                • Cannot modify system files
                
                🔒 Security Level: LOW
            """.trimIndent()
            "Teacher" -> """
                👩‍🏫 TEACHER ROLE PERMISSIONS:
                
                ✅ File Access:
                • Read/Write Student Records
                • Enter/Modify Grades
                • View Research Papers
                • Access Internal files
                
                ❌ Restricted:
                • Cannot access Salary data
                • Cannot modify system config
                
                🔒 Security Level: MEDIUM
            """.trimIndent()
            else -> """
                👑 ADMIN ROLE PERMISSIONS:
                
                ✅ FULL SYSTEM ACCESS:
                • Read/Write/Delete ALL files
                • Manage users and roles
                • View system logs
                • Configure security settings
                • Access sensitive data
                
                🔒 Security Level: HIGH
                
                ⚠️ Full administrative privileges
            """.trimIndent()
        }
        binding.tvPermissions.text = permissions
    }

    private fun setupFileSystemExplorer() {
        refreshFileExplorer()
    }

    private fun refreshFileExplorer() {
        // Clear existing views
        binding.fileListContainer.removeAllViews()

        for ((index, file) in fileSystem.withIndex()) {
            val fileView = createFileItemView(file, index)
            binding.fileListContainer.addView(fileView)
        }

        updateAccessStats()
    }

    private fun createFileItemView(file: FileItem, index: Int): View {
        val view = layoutInflater.inflate(R.layout.item_file, binding.fileListContainer, false)

        val tvFileName = view.findViewById<TextView>(R.id.tvFileName)
        val tvFileType = view.findViewById<TextView>(R.id.tvFileType)
        val tvSensitivity = view.findViewById<TextView>(R.id.tvSensitivity)
        val btnAccess = view.findViewById<Button>(R.id.btnAccess)

        tvFileName.text = file.name
        tvFileType.text = "Owner: ${file.owner}"
        tvSensitivity.text = file.sensitivity

        // Set sensitivity color
        when (file.sensitivity) {
            "Public" -> tvSensitivity.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.accent))
            "Internal" -> tvSensitivity.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.secondary))
            "Confidential" -> tvSensitivity.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.warning))
            "Restricted" -> tvSensitivity.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.danger))
            else -> tvSensitivity.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.danger))
        }

        val canAccess = file.allowedRoles.contains(currentRole)

        btnAccess.text = if (canAccess) "🔓 ACCESS" else "🔒 LOCKED"
        btnAccess.isEnabled = canAccess
        btnAccess.setOnClickListener {
            if (canAccess) {
                showFileContent(file)
                addAccessLog("${currentRole} accessed ${file.name}")
            } else {
                showAccessDenied(file)
                addAccessLog("${currentRole} DENIED access to ${file.name}")
            }
        }

        return view
    }

    private fun handleFileAccess(file: FileItem) {
        if (file.allowedRoles.contains(currentRole)) {
            showFileContent(file)
            addAccessLog("✅ ${currentRole} accessed ${file.name}")
        } else {
            showAccessDenied(file)
            addAccessLog("❌ ${currentRole} DENIED access to ${file.name}")
        }
    }

    private fun showFileContent(file: FileItem) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_file_content, null)
        dialogView.findViewById<TextView>(R.id.tvFileName).text = file.name
        dialogView.findViewById<TextView>(R.id.tvFileOwner).text = "Owner: ${file.owner}"
        dialogView.findViewById<TextView>(R.id.tvSensitivity).text = "Sensitivity: ${file.sensitivity}"
        dialogView.findViewById<TextView>(R.id.tvFileContent).text = file.content

        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("📄 File Content")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()

        // Animate access
        animateFileAccess()
    }

    private fun animateFileAccess() {
        val pulse = ObjectAnimator.ofFloat(binding.fileListContainer, "alpha", 1f, 0.8f, 1f)
        pulse.duration = 300
        pulse.start()
    }

    private fun showAccessDenied(file: FileItem) {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("⛔ Access Denied")
            .setMessage("You do not have permission to access '${file.name}'.\n\nRequired Role: ${file.allowedRoles.joinToString(", ")}\nYour Role: $currentRole")
            .setPositiveButton("OK", null)
            .show()

        // Shake animation for denied access
        val shake = ObjectAnimator.ofFloat(binding.fileListContainer, "translationX", 0f, 20f, -20f, 10f, -10f, 0f)
        shake.duration = 500
        shake.start()
    }

    private fun setupAccessLogs() {
        binding.btnClearLogs.setOnClickListener {
            binding.tvAccessLogs.text = "📋 Access Logs\n"
            Toast.makeText(requireContext(), "Logs cleared", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addAccessLog(message: String) {
        val currentLogs = binding.tvAccessLogs.text.toString()
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val newLog = "$timestamp - $message"
        binding.tvAccessLogs.text = "$currentLogs\n$newLog"

        // Auto-scroll to bottom
        binding.svLogs.post { binding.svLogs.fullScroll(View.FOCUS_DOWN) }
    }

    private fun updateAccessStats() {
        val accessibleCount = fileSystem.count { it.allowedRoles.contains(currentRole) }
        binding.tvAccessStats.text = "Files accessible: $accessibleCount / ${fileSystem.size}"
    }

    private fun animateSuccess(view: TextView, message: String) {
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.text = message
        view.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent))
        view.animate().alpha(1f).setDuration(300).start()

        Handler(Looper.getMainLooper()).postDelayed({
            view.animate().alpha(0f).setDuration(2000).start()
        }, 3000)
    }

    private fun animateError(view: TextView, message: String) {
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.text = message
        view.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
        view.animate().alpha(1f).setDuration(300).start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}