package com.stim.blitzbot

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class PremiumActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PremiumScreen()
        }
    }

    @Composable
    fun PremiumScreen() {
        val context = LocalContext.current
        val scrollState = rememberScrollState() // Scroll state

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Gray.copy(alpha = 0.2f)) // Set the background color
                .padding(16.dp)
                .verticalScroll(scrollState) // Enable vertical scrolling
        ) {
            // 1. Launcher Icon at the top
            Icon(
                painter = painterResource(id = R.drawable.launcher), // Replace with your launcher icon
                contentDescription = "Launcher Icon",
                tint = Color.White,
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Start) // Align it to the start (top-left)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Premium Header
            Text(
                text = "Unlock Premium Features!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC3DAD7), // Eye-catching color
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Benefits Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFFFFFFF),
                        shape = RoundedCornerShape(12.dp)
                    ) // Light background with rounded corners
                    .padding(16.dp)
            ) {
                Text(
                    text = "Why Go Premium?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF004D40)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // List of benefits
                val benefits = listOf(
                    "Ad-Free Experience",
                    "Exclusive Premium Content",
                    "Priority Support",
                    "Early Access to New Features",
                    "Unlimited Downloads"
                )

                benefits.forEach { benefit ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera), // Use a check icon
                            contentDescription = "Check Icon",
                            tint = Color(0xFF00796B),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = benefit, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Discount Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFD32F2F)) // Red for urgency
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Limited Time Offer!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Get 30% off for the first 6 months",
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Hurry, offer ends in 2 days!",
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Subscribe Button
            Button(
                onClick = {
                    // Open website
                    val url = "https://sites.google.com/view/blitz-help-centre?usp=sharing"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp), // Rounded corners for a modern look
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(text = "Subscribe Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. Testimonial Section (Social Proof)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "What our users say:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC3DAD7)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Testimonial 1
                TestimonialCard(
                    profilePic = R.drawable.user1, // Replace with user profile picture
                    review = "\"I love the premium features! It’s totally worth it!\" – Emily R."
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Testimonial 2
                TestimonialCard(
                    profilePic = R.drawable.user2, // Replace with user profile picture
                    review = "\"Going premium was the best decision! I get early access to all the new features, and the support team is super responsive!\" – Mark D."
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Testimonial 3
                TestimonialCard(
                    profilePic = R.drawable.user3, // Replace with user profile picture
                    review = "\"Absolutely love the premium features! The ad-free experience makes everything smoother, and the exclusive content is top-notch\" – Sarah P."
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Testimonial 4
                TestimonialCard(
                    profilePic = R.drawable.user4, // Replace with user profile picture
                    review = "\"The premium version is a game changer! The priority support and extra features make the app feel custom-made for me\" – James L."
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Testimonial 5
                TestimonialCard(
                    profilePic = R.drawable.user5, // Replace with user profile picture
                    review = "\"Highly recommend upgrading! The premium experience is seamless, and I love getting early access to new features before anyone else.\"– Lisa K."
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7. Money-Back Guarantee
            Text(
                text = "Note: 30-Day Money-Back Guarantee. Cancel anytime, no questions asked.",
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                color = Color.White,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    @Composable
    fun TestimonialCard(profilePic: Int, review: String) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF1F8E9)) // Light background for testimonials
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = profilePic),
                contentDescription = "User Profile Picture",
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp)) // Circular image
                    .border(
                        2.dp,
                        Color(0xFF00796B),
                        RoundedCornerShape(24.dp)
                    ) // Border for profile pic
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = review,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.weight(1f) // Allows text to expand
            )
        }
    }

}