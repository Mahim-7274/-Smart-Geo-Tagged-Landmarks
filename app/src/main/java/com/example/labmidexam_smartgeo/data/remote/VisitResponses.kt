package com.example.labmidexam_smartgeo.data.remote

import com.google.gson.annotations.SerializedName

data class VisitRequest(
    @SerializedName("landmark_id")
    val landmarkId: Int,

    @SerializedName("user_lat")
    val userLat: Double,

    @SerializedName("user_lon")
    val userLon: Double
)

data class VisitResponse(
    @SerializedName("job_id")
    val jobId: Int? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("error")
    val error: String? = null
)

data class JobStatusResponse(
    @SerializedName("job_id")
    val jobId: Int? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("distance")
    val distance: Double? = null,

    @SerializedName("error")
    val error: String? = null
)

data class CreateLandmarkResponse(
    @SerializedName("id")
    val id: Any? = null,

    @SerializedName("error")
    val error: String? = null
)

data class DeleteRestoreResponse(
    @SerializedName("status")
    val status: String? = null,

    @SerializedName("error")
    val error: String? = null
)

data class ErrorResponse(
    @SerializedName("error")
    val error: String? = null
)
