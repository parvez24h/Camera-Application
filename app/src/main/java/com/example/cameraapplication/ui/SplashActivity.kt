package com.example.cameraapplication.ui

import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import android.view.animation.TranslateAnimation
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.cameraapplication.R

class SplashActivity : AppCompatActivity() {
    
    companion object {
        private const val SPLASH_DURATION = 3000L // 3 seconds
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        // Start gradient animation
        val container = findViewById<ConstraintLayout>(R.id.splashContainer)
        val animationDrawable = container.background as AnimationDrawable
        animationDrawable.setEnterFadeDuration(1000)
        animationDrawable.setExitFadeDuration(1000)
        animationDrawable.start()
        
        // Animate app name text with scale and fade
        val appNameView = findViewById<View>(R.id.appNameText)
        val nameScaleAnimation = ScaleAnimation(
            0.7f, 1.0f, 0.7f, 1.0f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        )
        nameScaleAnimation.duration = 1000
        
        val nameAlphaAnimation = AlphaAnimation(0.0f, 1.0f)
        nameAlphaAnimation.duration = 1000
        
        val nameAnimationSet = AnimationSet(true)
        nameAnimationSet.addAnimation(nameScaleAnimation)
        nameAnimationSet.addAnimation(nameAlphaAnimation)
        nameAnimationSet.fillAfter = true
        
        appNameView.startAnimation(nameAnimationSet)
        
        // Animate powered by container
        val poweredByContainer = findViewById<View>(R.id.poweredByContainer)
        val containerTranslateAnimation = TranslateAnimation(
            Animation.RELATIVE_TO_SELF, 0f,
            Animation.RELATIVE_TO_SELF, 0f,
            Animation.RELATIVE_TO_SELF, 1f,
            Animation.RELATIVE_TO_SELF, 0f
        )
        containerTranslateAnimation.duration = 800
        containerTranslateAnimation.startOffset = 600
        
        val containerAlphaAnimation = AlphaAnimation(0.0f, 1.0f)
        containerAlphaAnimation.duration = 800
        containerAlphaAnimation.startOffset = 600
        
        val containerAnimationSet = AnimationSet(true)
        containerAnimationSet.addAnimation(containerTranslateAnimation)
        containerAnimationSet.addAnimation(containerAlphaAnimation)
        containerAnimationSet.fillAfter = true
        
        poweredByContainer.startAnimation(containerAnimationSet)
        
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, CameraActivity::class.java)
            startActivity(intent)
            finish()
        }, SPLASH_DURATION)
    }
}