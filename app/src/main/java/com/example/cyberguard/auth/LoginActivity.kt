package com.example.cyberguard.auth

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.cyberguard.MainActivity
import com.example.cyberguard.R
import com.example.cyberguard.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setupAnimations()
        setupClickListeners()
    }

    private fun setupAnimations() {
        // Logo animation
        val scaleX = ObjectAnimator.ofFloat(binding.ivLogo, "scaleX", 0.5f, 1f)
        scaleX.duration = 800
        scaleX.interpolator = AccelerateDecelerateInterpolator()

        val scaleY = ObjectAnimator.ofFloat(binding.ivLogo, "scaleY", 0.5f, 1f)
        scaleY.duration = 800
        scaleY.interpolator = AccelerateDecelerateInterpolator()

        scaleX.start()
        scaleY.start()

        // Card slide up
        val cardAnim = ObjectAnimator.ofFloat(binding.loginCard, "translationY", 200f, 0f)
        cardAnim.duration = 600
        cardAnim.startDelay = 300
        cardAnim.start()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (username == "admin" && password == "admin123") {
                sessionManager.saveSession(username)

                binding.btnLogin.text = "✓ LOGIN SUCCESSFUL"
                binding.btnLogin.setBackgroundColor(ContextCompat.getColor(this, R.color.accent))

                Handler(Looper.getMainLooper()).postDelayed({
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                }, 1500)
            } else {
                Toast.makeText(this, "Invalid credentials!\nUse admin/admin123", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }
}