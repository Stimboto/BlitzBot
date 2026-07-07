package com.stim.blitzbot

data class MessageModel(
    val message : String,
    val role : String,
    val hasLauncherIcon: Boolean = false,
    val launcherIcon: Int? = null,
    val isCode: Boolean = false,
    val isImage: Boolean = false
)

