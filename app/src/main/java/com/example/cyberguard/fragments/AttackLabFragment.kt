package com.example.cyberguard.fragments

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Toast
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentAttackLabBinding

class AttackLabFragment : Fragment() {

    private var _binding: FragmentAttackLabBinding? = null
    private val binding get() = _binding!!
    private var isAttackRunning = false
    private var ddosRunnable: Runnable? = null
    private var ddosHandler: Handler? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAttackLabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupAttackCards()
        setupSQLInjectionLab()
        setupXSSLab()
        setupDDoSLab()
        setupMITMLab()
        setupPhishingLab()
    }

    private fun setupAttackCards() {
        val cards = listOf(
            binding.cardSQL to "SQL Injection",
            binding.cardXSS to "Cross-Site Scripting",
            binding.cardDDoS to "DDoS Attack",
            binding.cardMITM to "MITM Attack",
            binding.cardPhishing to "Phishing Attack"
        )

        cards.forEach { (card, title) ->
            card.setOnClickListener {
                animateCardClick(card)
                scrollToAttack(title)
            }
        }
    }

    private fun animateCardClick(card: View) {
        card.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                card.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }

    private fun scrollToAttack(attackName: String) {
        val targetView = when (attackName) {
            "SQL Injection" -> binding.layoutSQL
            "Cross-Site Scripting" -> binding.layoutXSS
            "DDoS Attack" -> binding.layoutDDoS
            "MITM Attack" -> binding.layoutMITM
            "Phishing Attack" -> binding.layoutPhishing
            else -> binding.layoutSQL
        }
        targetView?.let {
            binding.scrollView.smoothScrollTo(0, it.top)
            highlightView(it)
        }
    }

    private fun highlightView(view: View) {
        view.animate()
            .scaleX(1.02f)
            .scaleY(1.02f)
            .setDuration(300)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .start()
            }
            .start()
    }

    // ==================== SQL INJECTION LAB ====================

    private fun setupSQLInjectionLab() {
        binding.btnSQLTest.setOnClickListener {
            val username = binding.etSQLUsername.text.toString()
            val password = binding.etSQLPassword.text.toString()

            val query = "SELECT * FROM users WHERE username='$username' AND password='$password'"
            binding.tvSQLQuery.text = "🔍 Executed Query:\n$query"
            binding.tvSQLQuery.visibility = View.VISIBLE

            val isInjection = username.contains("'") || username.contains("--") ||
                    username.contains(" OR ") || password.contains("'")

            if (isInjection) {
                binding.tvSQLResult.text = "⚠️ SQL INJECTION SUCCESSFUL!\nAuthentication Bypassed!"
                binding.tvSQLResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
                binding.tvSQLExplanation.text = """
                    💡 EXPLANATION:
                    The input contains SQL metacharacters that modify the query structure.
                    The '--' comments out the password check, making the query always return TRUE.
                    
                    🔧 PREVENTION:
                    • Use parameterized queries (Prepared Statements)
                    • Input validation and sanitization
                    • Use stored procedures
                    • Least privilege principle
                """.trimIndent()
                animateAttackSuccess(binding.layoutSQL)
            } else if (username == "admin" && password == "admin123") {
                binding.tvSQLResult.text = "✅ Legitimate Login Successful"
                binding.tvSQLResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent))
                binding.tvSQLExplanation.text = "Normal authentication flow - credentials verified."
            } else {
                binding.tvSQLResult.text = "❌ Login Failed"
                binding.tvSQLResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
                binding.tvSQLExplanation.text = "Invalid credentials. Try SQL injection: admin' --"
            }
            binding.tvSQLResult.visibility = View.VISIBLE
            binding.tvSQLExplanation.visibility = View.VISIBLE
        }

        binding.btnSQLExample.setOnClickListener {
            binding.etSQLUsername.setText("admin' --")
            binding.etSQLPassword.setText("anything")
            binding.btnSQLTest.performClick()
        }

        binding.btnSQLReset.setOnClickListener {
            binding.etSQLUsername.setText("")
            binding.etSQLPassword.setText("")
            binding.tvSQLQuery.visibility = View.GONE
            binding.tvSQLResult.visibility = View.GONE
            binding.tvSQLExplanation.visibility = View.GONE
        }
    }

    // ==================== XSS LAB ====================

    private fun setupXSSLab() {
        binding.btnXSSExecute.setOnClickListener {
            val script = binding.etXSSScript.text.toString()

            if (script.contains("<script") || script.contains("onerror") || script.contains("alert(")) {
                binding.tvXSSResult.text = "⚠️ XSS VULNERABILITY DETECTED!\nMalicious script would execute in victim's browser!"
                binding.tvXSSResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
                binding.tvXSSExplanation.text = """
                    💡 EXPLANATION:
                    The script contains JavaScript that would execute when another user views this content.
                    This can steal cookies, redirect users, or deface the website.
                    
                    🔧 PREVENTION:
                    • Output encoding (HTML entity encoding)
                    • Input sanitization
                    • Content Security Policy (CSP)
                    • HttpOnly cookies
                """.trimIndent()

                // Simulate XSS effect
                simulateXSSEffect()
                animateAttackSuccess(binding.layoutXSS)
            } else {
                binding.tvXSSResult.text = "✅ No XSS Vulnerability Detected"
                binding.tvXSSResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent))
                binding.tvXSSExplanation.text = "Input appears safe. Try: <script>alert('XSS')</script>"
            }
            binding.tvXSSResult.visibility = View.VISIBLE
            binding.tvXSSExplanation.visibility = View.VISIBLE
        }

        binding.btnXSSExample.setOnClickListener {
            binding.etXSSScript.setText("<script>alert('XSS')</script>")
            binding.btnXSSExecute.performClick()
        }

        binding.btnXSSReset.setOnClickListener {
            binding.etXSSScript.setText("")
            binding.tvXSSResult.visibility = View.GONE
            binding.tvXSSExplanation.visibility = View.GONE
            binding.xssWarningCard.visibility = View.GONE
        }
    }

    private fun simulateXSSEffect() {
        binding.xssWarningCard.visibility = View.VISIBLE
        val blinkAnim = ObjectAnimator.ofFloat(binding.xssWarningCard, "alpha", 1f, 0.5f, 1f)
        blinkAnim.duration = 500
        blinkAnim.repeatCount = 3
        blinkAnim.start()

        Handler(Looper.getMainLooper()).postDelayed({
            binding.xssWarningCard.visibility = View.GONE
        }, 3000)
    }

    // ==================== DDoS LAB ====================

    private fun setupDDoSLab() {
        binding.btnStartDDoS.setOnClickListener {
            if (isAttackRunning) {
                Toast.makeText(context, "Attack already running!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            startDDoSSimulation()
        }

        binding.btnStopDDoS.setOnClickListener {
            stopDDoSSimulation()
        }

        binding.btnDDoSReset.setOnClickListener {
            resetDDoSSimulation()
        }
    }

    private fun startDDoSSimulation() {
        isAttackRunning = true
        binding.ddosStatus.text = "🔥 DDoS ATTACK IN PROGRESS..."
        binding.ddosStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
        binding.ddosProgress.visibility = View.VISIBLE
        binding.ddosProgressText.visibility = View.VISIBLE
        binding.serverStatus.visibility = View.VISIBLE

        var progress = 0
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                if (!isAttackRunning) return

                progress += 5
                binding.ddosProgress.progress = progress
                binding.ddosProgressText.text = "Traffic: ${progress * 10} MB/s | Requests: ${progress * 1000}/s"

                when {
                    progress < 30 -> binding.serverStatus.text = "🟢 SERVER STATUS: NORMAL"
                    progress < 60 -> binding.serverStatus.text = "🟡 SERVER STATUS: DEGRADED"
                    progress < 85 -> binding.serverStatus.text = "🔴 SERVER STATUS: OVERLOADED"
                    else -> {
                        binding.serverStatus.text = "💀 SERVER STATUS: CRASHED"
                        binding.ddosStatus.text = "💀 DDoS ATTACK SUCCESSFUL! Server Unavailable"
                        animateAttackSuccess(binding.layoutDDoS)
                        return
                    }
                }

                if (progress < 100 && isAttackRunning) {
                    handler.postDelayed(this, 150L)
                }
            }
        }
        handler.post(runnable)
        this.ddosRunnable = runnable
        this.ddosHandler = handler
    }

    private fun stopDDoSSimulation() {
        isAttackRunning = false
        binding.ddosStatus.text = "⏹️ Attack Stopped"
        binding.ddosStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning))
        binding.ddosProgress.progress = 0
        binding.ddosProgressText.text = ""
        binding.serverStatus.text = "🟢 SERVER STATUS: RECOVERING"

        Handler(Looper.getMainLooper()).postDelayed({
            binding.serverStatus.visibility = View.GONE
            binding.ddosProgress.visibility = View.GONE
            binding.ddosProgressText.visibility = View.GONE
        }, 2000)
    }

    private fun resetDDoSSimulation() {
        stopDDoSSimulation()
        binding.ddosStatus.text = "Ready to simulate DDoS attack"
        binding.ddosStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_medium))
    }

    // ==================== MITM LAB ====================

    private fun setupMITMLab() {
        binding.btnMITMStart.setOnClickListener {
            startMITMSimulation()
        }

        binding.btnMITMReset.setOnClickListener {
            resetMITMSimulation()
        }
    }

    private fun startMITMSimulation() {
        // Animate the communication flow
        val anim1 = ObjectAnimator.ofFloat(binding.ivAlice, "translationX", 0f, 200f)
        val anim2 = ObjectAnimator.ofFloat(binding.ivAttacker, "alpha", 0.5f, 1f)
        val anim3 = ObjectAnimator.ofFloat(binding.ivBob, "translationX", 0f, -200f)

        anim1.duration = 1000
        anim2.duration = 500
        anim3.duration = 1000

        anim1.start()
        anim2.start()
        anim3.start()

        binding.tvMITMResult.text = "⚠️ MAN-IN-THE-MIDDLE ATTACK SIMULATED!\nAttacker intercepted and modified the message!"
        binding.tvMITMResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger))
        binding.tvMITMResult.visibility = View.VISIBLE
        binding.tvMITMExplanation.text = """
            💡 EXPLANATION:
            The attacker positioned themselves between Alice and Bob, intercepting their communication.
            Original message: 'Send $100' → Modified to: 'Send $1000 to Attacker'
            
            🔧 PREVENTION:
            • Use HTTPS/TLS encryption
            • Certificate validation
            • Avoid public WiFi for sensitive transactions
            • Use VPN
        """.trimIndent()
        binding.tvMITMExplanation.visibility = View.VISIBLE
        animateAttackSuccess(binding.layoutMITM)

        // Reset positions after animation
        Handler(Looper.getMainLooper()).postDelayed({
            binding.ivAlice.animate().translationX(0f).start()
            binding.ivBob.animate().translationX(0f).start()
        }, 2000)
    }

    private fun resetMITMSimulation() {
        binding.tvMITMResult.visibility = View.GONE
        binding.tvMITMExplanation.visibility = View.GONE
        binding.ivAlice.animate().translationX(0f).start()
        binding.ivBob.animate().translationX(0f).start()
    }

    // ==================== Phishing LAB ====================

    private fun setupPhishingLab() {
        binding.btnPhishingCheck.setOnClickListener {
            val url = binding.etPhishingURL.text.toString()
            if (url.isEmpty()) {
                Toast.makeText(context, "Enter a URL to check", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val analysis = analyzePhishingURL(url)

            binding.tvPhishingResult.text = analysis.result
            binding.tvPhishingResult.setTextColor(analysis.color)
            binding.tvPhishingDetails.text = analysis.details
            binding.tvPhishingResult.visibility = View.VISIBLE
            binding.tvPhishingDetails.visibility = View.VISIBLE

            if (analysis.isPhishing) {
                animateAttackSuccess(binding.layoutPhishing)
            }
        }

        binding.btnPhishingExample.setOnClickListener {
            binding.etPhishingURL.setText("http://bank-account-verify.xyz/login")
            binding.btnPhishingCheck.performClick()
        }

        binding.btnPhishingReset.setOnClickListener {
            binding.etPhishingURL.setText("")
            binding.tvPhishingResult.visibility = View.GONE
            binding.tvPhishingDetails.visibility = View.GONE
        }
    }

    private fun analyzePhishingURL(url: String): PhishingAnalysis {
        val redFlags = mutableListOf<String>()
        var score = 0

        if (!url.startsWith("https://")) {
            redFlags.add("❌ No HTTPS (insecure connection)")
            score += 2
        }

        val suspiciousKeywords = listOf("verify", "update", "account", "secure", "login", "confirm", "bank", "paypal")
        for (keyword in suspiciousKeywords) {
            if (url.lowercase().contains(keyword)) {
                redFlags.add("⚠️ Contains suspicious keyword: '$keyword'")
                score += 1
            }
        }

        val suspiciousTLDs = listOf(".xyz", ".tk", ".ml", ".ga", ".cf")
        for (tld in suspiciousTLDs) {
            if (url.lowercase().contains(tld)) {
                redFlags.add("⚠️ Suspicious domain extension: $tld")
                score += 2
            }
        }

        val ipPattern = Regex("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}")
        if (ipPattern.containsMatchIn(url)) {
            redFlags.add("⚠️ Uses IP address instead of domain name")
            score += 3
        }

        val isPhishing = score >= 3
        val result = if (isPhishing) "🔴 PHISHING SITE DETECTED!" else "🟢 Appears Legitimate"
        val color = if (isPhishing) ContextCompat.getColor(requireContext(), R.color.danger)
        else ContextCompat.getColor(requireContext(), R.color.accent)
        val details = redFlags.joinToString("\n")

        return PhishingAnalysis(result, color, details, isPhishing)
    }

    private fun animateAttackSuccess(layout: View) {
        val pulse = ObjectAnimator.ofFloat(layout, "scaleX", 1f, 1.02f, 1f)
        val pulseY = ObjectAnimator.ofFloat(layout, "scaleY", 1f, 1.02f, 1f)
        val animSet = AnimatorSet()
        animSet.playTogether(pulse, pulseY)
        animSet.duration = 300
        animSet.start()
    }

    data class PhishingAnalysis(val result: String, val color: Int, val details: String, val isPhishing: Boolean)

    override fun onDestroyView() {
        super.onDestroyView()
        ddosRunnable?.let { ddosHandler?.removeCallbacks(it) }
        _binding = null
    }
}