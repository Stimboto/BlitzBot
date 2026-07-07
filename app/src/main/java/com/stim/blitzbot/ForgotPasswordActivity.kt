package com.stim.blitzbot

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.stim.blitzbot.ui.theme.BlitzBotTheme

class ForgotPasswordActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference // Firebase Realtime Database reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("users") // Path to users in database

        setContent {
            BlitzBotTheme {
                ForgotPasswordScreen(
                    onResetPasswordClick = { name, email -> resetPassword(name, email) },
                    onLoginClick = {
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                )
            }
        }
    }

    private fun resetPassword(name: String, email: String) {
        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please enter both name and email", Toast.LENGTH_SHORT).show()
            return
        }

        // Show loading indicator here
        // TODO: Implement loading state to replace button with indicator

        // Check if the name and email exist in the Realtime Database
        val query = database.orderByChild("email").equalTo(email)
        query.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var userFound = false
                for (userSnapshot in snapshot.children) {
                    val userName = userSnapshot.child("name").getValue(String::class.java)
                    if (userName == name) {
                        userFound = true
                        break
                    }
                }

                if (userFound) {
                    // If name and email match, send the reset password email
                    auth.sendPasswordResetEmail(email)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(
                                    this@ForgotPasswordActivity,
                                    "Password reset email sent",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    this@ForgotPasswordActivity,
                                    "Error: ${task.exception?.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                } else {
                    // If name or email doesn't match
                    Toast.makeText(
                        this@ForgotPasswordActivity,
                        "Email and name not found",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@ForgotPasswordActivity,
                    "Database error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}

@Composable
fun ForgotPasswordScreen(
    onResetPasswordClick: (String, String) -> Unit,
    onLoginClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) } // Loading state

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Icon
            Image(
                painter = painterResource(id = R.drawable.logo), // Replace with your icon resource
                contentDescription = "App Icon",
                modifier = Modifier.size(200.dp),
                contentScale = ContentScale.Fit
            )

            // Powered by Gemini text
            Text(
                text = "Powered by Gemini",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(8.dp)
            )

            // New instruction text
            Text(
                text = "Please enter registered name and email",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.padding(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Name input field
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = showError && name.isEmpty()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Email input field
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = showError && email.isEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Reset Password button or loading indicator
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(48.dp))
            } else {
                Button(
                    onClick = {
                        if (name.isEmpty() || email.isEmpty()) {
                            showError = true
                        } else {
                            showError = false
                            isLoading = true // Set loading state to true
                            onResetPasswordClick(name, email)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Reset Password",
                        color = Color.White,
                        fontSize = 16.sp,)
                }
            }

            // Show error message if fields are empty
            if (showError) {
                Text(
                    text = "Please fill in all fields",
                    color = Color.Red,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            TextButton(onClick = onLoginClick) {
                Text(
                    text = "Remembered your password? Login",
                    color = Color.White,
                    fontSize = 16.sp,)
            }
        }
    }
}
