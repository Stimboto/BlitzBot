package com.stim.blitzbot

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent


class SplashScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SplashScreen {
                // Navigate to MainActivity
                startActivity(Intent(this, LoginActivity::class.java))
                finish() // Close splash screen activity
            }
        }
    }
}
