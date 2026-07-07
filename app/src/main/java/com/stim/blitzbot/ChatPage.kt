package com.stim.blitzbot

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import com.google.firebase.auth.FirebaseAuth
import com.stim.blitzbot.ui.theme.ColorModelMessage
import com.stim.blitzbot.ui.theme.ColorUserMessage


@Composable
fun ChatPage(modifier: Modifier = Modifier, viewModel: ChatViewModel) {
    var showSuggestions by remember { mutableStateOf(true) } // State to control visibility of suggestions

    Column(
        modifier = modifier
    ) {
        AppHeader()
        // Adjusted to take up space below the header
        MessageList(
            modifier = Modifier.weight(1f).padding(top = 8.dp), // Add padding if needed
            messageList = viewModel.messageList
        )

        // Show suggestions only if showSuggestions is true
        if (showSuggestions) {
            ChatSuggestions { message ->
                viewModel.sendMessage(message) // Send the clicked suggestion as a message
                showSuggestions = false // Hide suggestions when a suggestion is clicked
            }
        }

        // Input field for the user to type a message
        MessageInput(
            onMessageSend = {
                viewModel.sendMessage(it)
                showSuggestions = false // Hide suggestions when the user sends a message directly
            },
            onMediaSend = { /* Add functionality for media send or leave empty for now */ }
        )
    }
}

@Composable
fun MessageList(modifier: Modifier = Modifier, messageList: List<MessageModel>) {
    if (messageList.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                modifier = Modifier.size(60.dp),
                painter = painterResource(id = R.drawable.launcher),
                contentDescription = "Icon",
            )
            Text(text = "Hey! Welcome to Blitz", fontSize = 22.sp)
        }
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(4.dp) // Adjust space between messages if needed
        ) {
            items(messageList) { message ->
                MessageRow(messageModel = message)
            }
        }
    }
}



@Composable
fun MessageRow(messageModel: MessageModel) {
    val isModel = messageModel.role == "model"

    // If it's a model message, display it as part of the screen's background
    if (isModel) {
        // Display model message in the background with a launcher icon only at the start of the first line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                //.background(ColorModelMessage) // Background color for model's answer
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top, // Align icon and text vertically at the top
                modifier = Modifier.padding(start = 6.dp) // Padding to ensure the icon and text aren't at the very edge
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.launcher), // Replace with actual launcher icon
                    contentDescription = "Launcher Icon",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp).padding(end = 8.dp) // Icon size and padding
                )
                // Box to make sure the icon only affects the first line of text
                SelectionContainer {
                    Text(
                        text = messageModel.message,
                        fontWeight = FontWeight.W500,
                        color = Color.White,
                        modifier = Modifier.padding(end = 16.dp) // Padding for text
                    )
                }
            }
        }
    } else {
        // For the user's message, keep it in the box on the right corner
        Row(
            verticalAlignment = Alignment.CenterVertically, // Correct vertical alignment usage
            horizontalArrangement = Arrangement.End, // Align to the right
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Bottom)
                    .padding(
                        start = 70.dp,
                        end = 8.dp,
                        top = 8.dp,
                        bottom = 8.dp
                    )
                    .clip(RoundedCornerShape(48f))
                    .background(ColorUserMessage)
                    .padding(16.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = messageModel.message,
                        fontWeight = FontWeight.W500,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun MessageInput(
    onMessageSend: (String) -> Unit,
    onMediaSend: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    var isMediaExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isMediaExpanded) {
            // Display the "+" icon
            IconButton(onClick = { isMediaExpanded = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_add), // Replace with your "+" icon
                    contentDescription = "Add Media",
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            // Display the media icons: Image, Camera, File
            IconButton(onClick = { /* Handle image upload */ }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_image), // Replace with your image icon
                    contentDescription = "Upload Image",
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = { /* Handle camera capture */ }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_camera), // Replace with your camera icon
                    contentDescription = "Capture Photo",
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = { /* Handle file upload */ }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_file), // Replace with your file icon
                    contentDescription = "Upload File",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Message input field with rounded design (like launcher box)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(16.dp))  // Rounded corners
                .background(Color.LightGray.copy(alpha = 0.3f)) // Similar style as launcher box
                .clickable {
                    // Reset the media expansion on text field click
                    if (isMediaExpanded) isMediaExpanded = false
                }
                .padding(horizontal = 16.dp, vertical = 8.dp) // Inner padding
        ) {
            // BasicTextField for input without any borders
            BasicTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                decorationBox = { innerTextField ->
                    if (message.isEmpty()) {
                        Text(
                            text = "message",
                            color = Color.Gray // Placeholder style
                        )
                    }
                    innerTextField() // This allows the user to type text
                },
                textStyle = TextStyle(
                    color = Color.White, // Text color
                    fontSize = 16.sp // Adjust text size
                )
            )
        }

        // Send button
        IconButton(onClick = {
            if (message.isNotEmpty()) {
                onMessageSend(message)
                message = ""
            }
        }) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Send",
            )
        }
    }
}



@Composable
fun AppHeader() {
    val context = LocalContext.current // Access context
    var showMenu by remember { mutableStateOf(false) } // State to control menu visibility

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. First icon (Menu)
        IconButton(onClick = {
            // Handle menu click
        }) {
            Icon(
                painter = painterResource(id = R.drawable.menu_icon), // Replace with your custom menu icon
                contentDescription = "Menu",
                modifier = Modifier.size(24.dp)
            )
        }

        // Spacer to push the launcher icon to the center
        Spacer(modifier = Modifier.weight(1f))

        // 2. Middle launcher icon ("Get Plus")
        Box(
            modifier = Modifier
                .width(140.dp)  // Width for the box to adjust both the icon and "Get Plus" text
                .clip(RoundedCornerShape(24.dp))  // Rounded rectangle boundary
                .clickable {
                    // Navigate to PremiumActivity
                    val intent = Intent(context, PremiumActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(intent)
                }
                .background(Color.Gray.copy(alpha = 0.2f))
                .padding(horizontal = 12.dp),  // Padding inside the box
            contentAlignment = Alignment.Center // Ensure content stays centered in the box
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically, // Align icon and text vertically
                horizontalArrangement = Arrangement.Center // Align content horizontally
            ) {
                // Small launcher icon
                Icon(
                    painter = painterResource(id = R.drawable.launcher), // Replace with your custom launcher icon
                    contentDescription = "Launcher Icon",
                    modifier = Modifier.size(24.dp) // Smaller size for the icon
                )

                Spacer(modifier = Modifier.width(8.dp)) // Space between the icon and text

                // Text "Get Plus"
                Text(
                    text = "Get Plus",
                    fontSize = 16.sp, // Font size for the text
                    fontWeight = FontWeight.Bold // Make the text bold
                )
            }
        }

        // Spacer to push the options icon to the right
        Spacer(modifier = Modifier.weight(1f))

        // 3. Third icon (Three Dots)
        IconButton(onClick = {
            showMenu = !showMenu // Toggle menu visibility
        }) {
            Icon(
                painter = painterResource(id = R.drawable.three_dots), // Replace with your custom options icon
                contentDescription = "More Options",
                modifier = Modifier.size(24.dp)
            )
        }

        // Floating menu options displayed when showMenu is true
        if (showMenu) {
            // Popup for floating menu
            Popup(
                alignment = Alignment.TopEnd,
                properties = PopupProperties(focusable = true),
                onDismissRequest = { showMenu = false }
            ) {
                Surface(
                    modifier = Modifier
                        .wrapContentSize()
                        .background(Color.White)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column {
                        // Menu option for Logout with icon
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    navigateToLoginActivity(context)
                                    showMenu = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_file), // Replace with your custom logout icon
                                contentDescription = "Logout",
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Logout")
                        }

                        // Menu option for Learn More with icon
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Open website
                                    val url = "https://sites.google.com/view/blitz-help-centre?usp=sharing"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                    showMenu = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_image), // Replace with your custom learn more icon
                                contentDescription = "Learn More",
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Learn More")
                        }

                        // Menu option for Privacy Policy with icon
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Open website
                                    val url = "https://sites.google.com/view/blitz-privacy-policy/home"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                    showMenu = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_camera), // Replace with your custom privacy icon
                                contentDescription = "Privacy Policy",
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Privacy Policy")
                        }

                        // Menu option for Model Version with icon
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Handle model version click
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.launcher), // Replace with your custom model version icon
                                contentDescription = "Model Version",
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Model Version 1.1.9")
                        }
                    }
                }
            }
        }
    }
}
fun navigateToLoginActivity(context: Context) {
    // Sign out from Firebase
    FirebaseAuth.getInstance().signOut()

    // Clear any user session or authentication token here
    clearUserSession(context)

    // Navigate to LoginActivity
    val logoutIntent = Intent(context, LoginActivity::class.java)
    logoutIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    context.startActivity(logoutIntent)
}


fun clearUserSession(context: Context) {
    // Clear shared preferences, tokens, etc.
    val sharedPreferences = context.getSharedPreferences("YourPrefs", Context.MODE_PRIVATE)
    with(sharedPreferences.edit()) {
        clear() // Clear all data
        apply() // Apply changes
    }
}





@Composable
fun ChatSuggestions(onSuggestionClick: (String) -> Unit) {
    Column(modifier = Modifier.padding(8.dp)) {
        // Horizontal scrolling cubical suggestion boxes with icons and multiline text
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp), // Adds padding between items
        ) {
            items(listOf(
                SuggestionData(R.drawable.ic_camera, "Plan a trip to london"),
                SuggestionData(R.drawable.ic_file, "Google ai is better than Open ai"),
                SuggestionData(R.drawable.ic_image, "Isaac Newton vs Albert Einstein"),
                SuggestionData(R.drawable.ic_camera, "Study techniques to learn more"),
                SuggestionData(R.drawable.ic_file, "Aliens are real") // Added one more cubical box
            )) { suggestion ->
                SuggestionBox(
                    icon = painterResource(id = suggestion.icon), // Replace with actual icons
                    text = suggestion.text,
                    onClick = { onSuggestionClick(suggestion.text) }
                )
            }
        }

        // Horizontal scrolling suggestions (looping)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp), // Adds padding to separate from cubical boxes
            horizontalArrangement = Arrangement.spacedBy(8.dp) // Adds padding between text suggestions
        ) {
            items(listOf("How can u assist me?", "Tell me a joke", "What can you do?", "Start a conversation")) { suggestion ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Gray.copy(alpha = 0.2f))
                        .clickable { onSuggestionClick(suggestion) }
                        .padding(8.dp)
                ) {
                    Text(text = suggestion, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun SuggestionBox(icon: Painter, text: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Gray.copy(alpha = 0.2f)) // Styling of the suggestion box
            .clickable { onClick() }
            .padding(24.dp) // Padding for the content
            .size(90.dp) // Size of each box
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = text,
            fontSize = 14.sp,
            maxLines = 2, // Limit text to two lines
            textAlign = TextAlign.Center // Center text inside the box
        )
    }
}

// Data class to store icon and text
data class SuggestionData(val icon: Int, val text: String)
