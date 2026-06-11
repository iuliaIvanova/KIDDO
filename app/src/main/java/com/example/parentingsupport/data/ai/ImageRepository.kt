package com.example.parentingsupport.data.ai

import android.content.Context
import android.util.Log
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ImageRepository {

    suspend fun generateImageFromPrompt(context: Context, prompt: String): File? {
        return try {
            val response = ImageRetrofitInstance.api.generateChildImage(
                ImageGenerateRequest(prompt)
            )

            Log.d("AI_DEBUG", "Generate Code: ${response.code()}")
            Log.d("AI_DEBUG", "Generate Message: ${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val outputFile = File(context.cacheDir, "generated_child_image.png")

                response.body()!!.byteStream().use { input ->
                    outputFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                Log.d("AI_DEBUG", "Imagine generată salvată la: ${outputFile.absolutePath}")
                outputFile
            } else {
                Log.e("AI_DEBUG", "Eroare generate: ${response.errorBody()?.string()}")
                null
            }

        } catch (e: Exception) {
            Log.e("AI_DEBUG", "Excepție generate: ${e.message}", e)
            null
        }
    }

    suspend fun uploadImage(context: Context, imageFile: File): File? {
        return try {
            val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData(
                "photo",
                imageFile.name,
                requestFile
            )

            val response = ImageRetrofitInstance.api.transformToCartoon(body)

            Log.d("AI_DEBUG", "Upload Code: ${response.code()}")
            Log.d("AI_DEBUG", "Upload Message: ${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val outputFile = File(context.cacheDir, "generated_family.png")

                response.body()!!.byteStream().use { input ->
                    outputFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                Log.d("AI_DEBUG", "Imagine transformată salvată la: ${outputFile.absolutePath}")
                outputFile
            } else {
                Log.e("AI_DEBUG", "Eroare upload: ${response.errorBody()?.string()}")
                null
            }

        } catch (e: Exception) {
            Log.e("AI_DEBUG", "Excepție upload: ${e.message}", e)
            null
        }
    }
}