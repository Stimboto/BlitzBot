package com.stim.blitzbot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.common.io.ByteStreams
import com.google.common.net.HttpHeaders
import okhttp3.*
import java.io.File
import java.io.IOException
import java.net.URL
import java.util.concurrent.TimeUnit

// Replace with your actual Stable Diffusion API key
private const val STABLE_DIFFUSION_API_KEY = "sk-gS2kS8sTbnkexyOihkP0tHmYa7bUO6nWXrkj0KnYyjcBryjo"
private const val STABLE_DIFFUSION_API_URL = "https://stablediffusionapi.com/api/v1/images"
private const val IMAGE_CACHE_DIR = "image_cache"

object ImageGenerationUtils {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun generateImage(prompt: String, context: Context): String {
        val requestBody = FormBody.Builder()
            .add("prompt", prompt)
            .add("api_key", STABLE_DIFFUSION_API_KEY)
            .build()

        val request = Request.Builder()
            .url(STABLE_DIFFUSION_API_URL)
            .post(requestBody)
            .build()

        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body!!.bytes()
                val imageFilePath = saveImage(context, responseBody) // Pass context and imageData
                return imageFilePath
            } else {
                throw IOException("Failed to generate image: ${response.code}")
            }
        } catch (e: Exception) {
            throw IOException("Error generating image: ${e.message}", e)
        }
    }

    private fun saveImage(context: Context, imageData: ByteArray): String { // Parameter 'imageData' added
        val cacheDir = File(context.cacheDir, IMAGE_CACHE_DIR)
        cacheDir.mkdirs()
        val fileName = "generated_${System.currentTimeMillis()}.jpg"
        val imageFile = File(cacheDir, fileName)
        imageFile.createNewFile()

        imageFile.writeBytes(imageData)

        return imageFile.absolutePath
    }
    // Helper function to convert a URL to a Bitmap (consider using Picasso or Glide for image loading in your Compose UI)
    fun getBitmapFromUrl(url: String): Bitmap? {
        return try {
            val inputStream = URL(url).openStream()
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            null
        }
    }

    // ... (Additional helper functions for caching or image loading)
}