package com.example.safecar.network

import com.google.gson.annotations.SerializedName

data class DamageResponse(
    @SerializedName("damage_percent") val damagePercent: Double = 0.0,
    @SerializedName("damages") val damages: List<String> = emptyList(),
    @SerializedName("result_image") val resultImage: String = "",
    @SerializedName("input_image") val inputImage: String = "",
    @SerializedName("error") val error: String? = null
)
