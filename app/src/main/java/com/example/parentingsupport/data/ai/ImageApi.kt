package com.example.parentingsupport.data.ai

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ImageApi {

    @Multipart
    @POST("transformToCartoon")
    suspend fun transformToCartoon(
        @Part photo: MultipartBody.Part
    ): Response<ResponseBody>

    @POST("generateChildImage")
    suspend fun generateChildImage(
        @Body request: ImageGenerateRequest
    ): Response<ResponseBody>
}