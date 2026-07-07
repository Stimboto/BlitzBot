package com.stim.blitzbot

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelProvider
import com.stim.blitzbot.ui.theme.BlitzBotTheme
import com.google.firebase.ktx.Firebase
import com.google.firebase.auth.ktx.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase
        Firebase.auth
        enableEdgeToEdge()

        setContent {
            BlitzBotTheme {
                // Check if user is logged in
                val isLoggedIn = remember { Firebase.auth.currentUser != null }

                // Handle navigation based on login status
                if (!isLoggedIn) {
                    // Directly navigate to LoginActivity if not logged in
                    LaunchedEffect(Unit) {
                        navigateToLogin()
                    }
                } else {
                    // Proceed to chat
                    val chatViewModel = ViewModelProvider(this)[ChatViewModel::class.java]
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        ChatPage(modifier = Modifier.padding(innerPadding), chatViewModel)
                    }
                }
            }
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        // Clear the back stack
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
