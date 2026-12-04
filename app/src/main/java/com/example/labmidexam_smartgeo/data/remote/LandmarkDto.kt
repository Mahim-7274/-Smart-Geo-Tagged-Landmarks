package com.example.labmidexam_smartgeo.data.remote

import com.google.gson.annotations.SerializedName

data class LandmarkDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("lat")
    val lat: Double,

    @SerializedName("lon")
    val lon: Double,

    @SerializedName("image")
    val image: String? = null,

    @SerializedName("is_active")
    val isActive: Int? = 1,

    @SerializedName("visit_count")
    val visitCount: Int? = 0,

    @SerializedName("avg_distance")
    val avgDistance: Double? = 0.0,

    @SerializedName("score")
    val score: Double? = 0.0
)
