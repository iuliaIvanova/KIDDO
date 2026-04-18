package com.example.parentingsupport.data.ai

import android.content.Context
import android.util.Log
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ImageRepository {

    suspend fun uploadImage(context: Context, imageFile: File): File? {
        return try {
            val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("photo", imageFile.name, requestFile)

            val response = ImageRetrofitInstance.api.transformToCartoon(body)

            Log.d("AI_DEBUG", "Code: ${response.code()}")
            Log.d("AI_DEBUG", "Message: ${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val outputFile = File(context.cacheDir, "generated_family.png")
                response.body()!!.byteStream().use { input ->
                    outputFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                Log.d("AI_DEBUG", "Imagine salvată la: ${outputFile.absolutePath}")
                outputFile
            } else {
                Log.e("AI_DEBUG", "Eroare server: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            Log.e("AI_DEBUG", "Excepție: ${e.message}", e)
            null
        }
    }
}