package com.example.cyberguard

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.example.cyberguard.databinding.ActivitySplashBinding
import com.example.cyberguard.auth.LoginActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val typingTexts = listOf(
        "Secure Your Digital World",
        "Learn Cybersecurity",
        "Protect Your Data",
        "Stay Safe Online"
    )
    private var textIndex = 0
    private var charIndex = 0
    private var isDeleting = false
    private lateinit var handler: Handler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handler = Handler(Looper.getMainLooper())

        startIconAnimation()
        startCircleBlinkAnimation()
        startTypingAnimation()

        // Navigate to Login after delay
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, LoginActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finish()
        }, 5500)
    }

    private fun startIconAnimation() {
        // Icon fade in with scale
        val fadeIn = ObjectAnimator.ofFloat(binding.ivLogo, "alpha", 0f, 1f)
        fadeIn.duration = 1000

        val scaleX = ObjectAnimator.ofFloat(binding.ivLogo, "scaleX", 0.5f, 1f)
        scaleX.duration = 1000
        scaleX.interpolator = AccelerateDecelerateInterpolator()

        val scaleY = ObjectAnimator.ofFloat(binding.ivLogo, "scaleY", 0.5f, 1f)
        scaleY.duration = 1000
        scaleY.interpolator = AccelerateDecelerateInterpolator()

        val iconAnimatorSet = AnimatorSet()
        iconAnimatorSet.playTogether(fadeIn, scaleX, scaleY)
        iconAnimatorSet.start()

        // Title animation
        val titleFade = ObjectAnimator.ofFloat(binding.tvTitle, "alpha", 0f, 1f)
        titleFade.duration = 800
        titleFade.startDelay = 500
        titleFade.start()

        // Subtitle animation
        val subFade = ObjectAnimator.ofFloat(binding.tvSubtitle, "alpha", 0f, 1f)
        subFade.duration = 800
        subFade.startDelay = 800
        subFade.start()

        // Cursor blink animation
        val blinkAnim = ObjectAnimator.ofFloat(binding.cursor, "alpha", 1f, 0f, 1f)
        blinkAnim.duration = 600
        blinkAnim.repeatCount = ObjectAnimator.INFINITE
        blinkAnim.repeatMode = ObjectAnimator.REVERSE
        blinkAnim.start()
    }

    private fun startCircleBlinkAnimation() {
        // Glow overlay pulse (behind shield)
        val glowAlpha = ObjectAnimator.ofFloat(binding.glowOverlay, "alpha", 0.2f, 0.6f, 0.2f)
        glowAlpha.duration = 1500L
        glowAlpha.repeatCount = ObjectAnimator.INFINITE
        glowAlpha.repeatMode = ObjectAnimator.REVERSE

        val glowScaleX = ObjectAnimator.ofFloat(binding.glowOverlay, "scaleX", 1f, 1.1f, 1f)
        glowScaleX.duration = 1500L
        glowScaleX.repeatCount = ObjectAnimator.INFINITE
        glowScaleX.repeatMode = ObjectAnimator.REVERSE

        val glowScaleY = ObjectAnimator.ofFloat(binding.glowOverlay, "scaleY", 1f, 1.1f, 1f)
        glowScaleY.duration = 1500L
        glowScaleY.repeatCount = ObjectAnimator.INFINITE
        glowScaleY.repeatMode = ObjectAnimator.REVERSE

        val glowAnimatorSet = AnimatorSet()
        glowAnimatorSet.playTogether(glowAlpha, glowScaleX, glowScaleY)
        glowAnimatorSet.start()

        // Pulse ring animation (expanding ring effect)
        val pulseScaleX = ObjectAnimator.ofFloat(binding.pulseRing, "scaleX", 0.8f, 1.5f, 0.8f)
        pulseScaleX.duration = 2000L
        pulseScaleX.repeatCount = ObjectAnimator.INFINITE
        pulseScaleX.repeatMode = ObjectAnimator.REVERSE

        val pulseScaleY = ObjectAnimator.ofFloat(binding.pulseRing, "scaleY", 0.8f, 1.5f, 0.8f)
        pulseScaleY.duration = 2000L
        pulseScaleY.repeatCount = ObjectAnimator.INFINITE
        pulseScaleY.repeatMode = ObjectAnimator.REVERSE

        val pulseAlpha = ObjectAnimator.ofFloat(binding.pulseRing, "alpha", 0f, 0.5f, 0f)
        pulseAlpha.duration = 2000L
        pulseAlpha.repeatCount = ObjectAnimator.INFINITE
        pulseAlpha.repeatMode = ObjectAnimator.REVERSE

        val pulseAnimatorSet = AnimatorSet()
        pulseAnimatorSet.playTogether(pulseScaleX, pulseScaleY, pulseAlpha)
        pulseAnimatorSet.start()
    }

    private fun startTypingAnimation() {
        binding.tvTypingText.visibility = View.VISIBLE
        binding.cursor.visibility = View.VISIBLE
        typeNextCharacter()
    }

    private fun typeNextCharacter() {
        val currentText = typingTexts[textIndex]

        if (!isDeleting) {
            // Typing forward
            if (charIndex <= currentText.length) {
                val displayText = currentText.substring(0, charIndex)
                binding.tvTypingText.text = displayText
                charIndex++

                val delay = if (charIndex == currentText.length + 1) 1500L else 80L
                handler.postDelayed({ typeNextCharacter() }, delay)
            } else {
                isDeleting = true
                handler.postDelayed({ typeNextCharacter() }, 1000L)
            }
        } else {
            // Deleting backward
            if (charIndex > 0) {
                val displayText = currentText.substring(0, charIndex - 1)
                binding.tvTypingText.text = displayText
                charIndex--
                handler.postDelayed({ typeNextCharacter() }, 40L)
            } else {
                isDeleting = false
                textIndex = (textIndex + 1) % typingTexts.size
                handler.postDelayed({ typeNextCharacter() }, 500L)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}