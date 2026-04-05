package com.example.cyberguard.utils

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import com.example.cyberguard.R

object MenuAnimationHelper {

    fun animateMenuItem(view: View, delay: Long) {
        view.alpha = 0f
        view.translationX = -50f

        view.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(300)
            .setStartDelay(delay)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()
    }

    fun animateIconRotate(imageView: ImageView) {
        val rotate = ObjectAnimator.ofFloat(imageView, "rotation", 0f, 360f)
        rotate.duration = 500
        rotate.start()
    }

    fun animateIconPulse(view: View) {
        val pulse = AnimationUtils.loadAnimation(view.context, R.anim.menu_item_pulse)
        view.startAnimation(pulse)
    }

    fun animateTextReveal(textView: TextView) {
        textView.alpha = 0f
        textView.translationY = 20f

        textView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(200)
            .start()
    }

    fun animateCardClick(view: View, onEnd: () -> Unit) {
        view.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .withEndAction { onEnd() }
                    .start()
            }
            .start()
    }

    fun animateShake(view: View) {
        val shake = ObjectAnimator.ofFloat(view, "translationX", 0f, 20f, -20f, 10f, -10f, 0f)
        shake.duration = 500
        shake.start()
    }

    fun animateGlow(view: View) {
        val animatorSet = AnimatorSet()
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.05f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.05f, 1f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.8f, 1f)

        animatorSet.playTogether(scaleX, scaleY, alpha)
        animatorSet.duration = 300
        animatorSet.start()
    }
}