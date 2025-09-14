package com.example.imageclassfier.model

import com.google.gson.annotations.SerializedName

data class Prediction (
    val classIndex: Int,
    @SerializedName("predictedLabel")
    val predictedStyle: String,
    val confidences: List<Float>
)