package com.example.cyberguard.utils

import android.animation.Animator
import android.animation.AnimatorInflater
import android.view.View
import android.view.animation.AnimationUtils
import androidx.core.animation.doOnEnd
import com.example.cyberguard.R

object AnimationHelper {

    fun fadeIn(view: View, duration: Long = 500) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.fade_in)
        anim.duration = duration
        view.startAnimation(anim)
        view.visibility = View.VISIBLE
    }

    fun fadeOut(view: View, duration: Long = 500, onEnd: (() -> Unit)? = null) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.fade_out)
        anim.duration = duration
        anim.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation) {}
            override fun onAnimationEnd(animation: android.view.animation.Animation) {
                view.visibility = View.GONE
                onEnd?.invoke()
            }
            override fun onAnimationRepeat(animation: android.view.animation.Animation) {}
        })
        view.startAnimation(anim)
    }

    fun slideInBottom(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.slide_in_bottom)
        view.startAnimation(anim)
        view.visibility = View.VISIBLE
    }

    fun slideOutBottom(view: View, onEnd: (() -> Unit)? = null) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.slide_out_bottom)
        anim.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation) {}
            override fun onAnimationEnd(animation: android.view.animation.Animation) {
                view.visibility = View.GONE
                onEnd?.invoke()
            }
            override fun onAnimationRepeat(animation: android.view.animation.Animation) {}
        })
        view.startAnimation(anim)
    }

    fun scaleIn(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.scale_in)
        view.startAnimation(anim)
        view.visibility = View.VISIBLE
    }

    fun scaleOut(view: View, onEnd: (() -> Unit)? = null) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.scale_out)
        anim.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation) {}
            override fun onAnimationEnd(animation: android.view.animation.Animation) {
                view.visibility = View.GONE
                onEnd?.invoke()
            }
            override fun onAnimationRepeat(animation: android.view.animation.Animation) {}
        })
        view.startAnimation(anim)
    }

    fun blink(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.blink)
        view.startAnimation(anim)
    }

    fun shake(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.shake)
        view.startAnimation(anim)
    }

    fun pulse(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.pulse)
        view.startAnimation(anim)
    }

    fun rotate(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.rotate)
        view.startAnimation(anim)
    }

    fun wave(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.wave)
        view.startAnimation(anim)
    }

    fun animateCardClick(view: View) {
        view.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }

    fun animateResultSuccess(view: View) {
        view.animate()
            .alpha(1f)
            .scaleX(1.05f)
            .scaleY(1.05f)
            .setDuration(200)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200)
                    .start()
            }
            .start()
    }
}