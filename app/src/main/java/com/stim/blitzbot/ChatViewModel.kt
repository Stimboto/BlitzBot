package com.stim.blitzbot

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.Chat
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    // 1. Message List
    private val _messageList = mutableStateListOf<MessageModel>()
    val messageList: List<MessageModel> = _messageList

    // 2. Model Thinking State (for moving dots animation)
    private val _thinkingDots = mutableStateOf("")
    val thinkingDots: String = _thinkingDots.value

    // 3. Current Chat (To keep track of the ongoing conversation)
    private var currentChat: Chat? = null

    // 4. Generative Model (with API Key)
    private val generativeModel: GenerativeModel = GenerativeModel(
        modelName = "gemini-pro",
        apiKey = Constants.apiKey
    )

    // 5. Send Message Function
    fun sendMessage(question: String) {
        viewModelScope.launch {
            try {
                // 5.1. Start Chat if Needed
                currentChat = currentChat ?: generativeModel.startChat(
                    history = messageList.map {
                        content(it.role) { text(it.message) }
                    }.toList()
                )

                // 5.2. Add User Message to List
                _messageList.add(MessageModel(question, role = "user"))

                // 5.3. Add Moving Dots Placeholder for Model
                _messageList.add(MessageModel("...", role = "model", hasLauncherIcon = true))

                // 5.4. Show Moving Dots Animation
                launch {
                    showThinkingDots()
                }

                // 5.5. Send Message to Model
                val response = currentChat!!.sendMessage(question)

                // 5.6. Remove Moving Dots Placeholder
                _messageList.removeLast()

                // 5.7. Display Response Line by Line with Typing Effect
                _messageList.add(MessageModel("", role = "model", hasLauncherIcon = true))

                for ((index, line) in response.text?.split("\n")?.withIndex()!!) {
                    _messageList[_messageList.lastIndex] = MessageModel(
                        message = if (index == 0) line else "${_messageList.last().message}\n$line",
                        role = "model",
                        hasLauncherIcon = true
                    )
                    delay(300L) // Delay for typing animation effect
                }

            } catch (e: Exception) {
                // Handle Errors
                _messageList.removeLast()
                _messageList.add(MessageModel("Error: ${e.message}", role = "model"))
            }
        }
    }

    private var isThinking = true // Create a flag to manage when to stop the animation

    // 6. Show Moving Dots Animation (Infinite Back-and-Forth Loop)
    private suspend fun showThinkingDots() {
        val dotsForward = listOf(".", "..", "...") // Moving forward dots
        val dotsBackward = listOf("...", "..", ".") // Moving backward dots
        val dotsCycle = dotsForward + dotsBackward // Combine for back and forth animation

        // Infinite loop until response arrives
        while (isThinking) {  // Use a flag instead of checking the last message condition
            for (dot in dotsCycle) {
                _thinkingDots.value = dot
                _messageList[_messageList.lastIndex] = MessageModel("Thinking$dot", role = "model", hasLauncherIcon = true)
                delay(500L) // Speed of dot animation (half-second delay)

                // Check if the last model message has two lines
                if (_messageList.lastOrNull()?.message?.lines()?.size ?: 0 >= 2) {
                    isThinking = false // Stop the animation
                    break // Exit the for loop
                }
            }
        }
        // Check if the last message was "Thinking"
        if (_messageList.lastOrNull()?.message?.startsWith("Thinking") == true) {
            _thinkingDots.value = "" // Clear the dots
            // Optionally clear the last thinking message
            _messageList[_messageList.lastIndex] = MessageModel("", role = "model", hasLauncherIcon = true) // Optionally clear the last thinking message
        }
    }
}
