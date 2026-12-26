package com.example.safecar

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class InspectionHistory(
    val carName: String,
    val date: String,
    val interiorCount: Int,
    val exteriorCount: Int,
    val paperworkCount: Int,
    val overallScore: Int,
    val aiDamagePercent: Double = 0.0,
    val aiDamages: List<String> = emptyList(),
    val resultImageUrls: List<String> = emptyList(),
    val inputImageUrls: List<String> = emptyList(),
    val carNumber: String = "",
    val id: String = java.util.UUID.randomUUID().toString()
) : Parcelable
