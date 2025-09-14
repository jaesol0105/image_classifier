package com.example.imageclassfier.repository

import android.util.Log
import com.example.imageclassfier.model.Prediction
import com.example.imageclassfier.network.ClassifierClient
import okhttp3.MultipartBody

class ClassifierRepository {
    suspend fun imageClassify(body : MultipartBody.Part) : Prediction?{
        return try {
            ClassifierClient.service.uploadImage(body)
        } catch (e: Exception) {
            Log.d("retrofit", "error: ${e.message}")
            null
        }
    }
}