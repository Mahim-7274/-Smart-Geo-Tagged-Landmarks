package com.example.labmidexam_smartgeo.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.labmidexam_smartgeo.data.local.AppDatabase
import com.example.labmidexam_smartgeo.data.local.LandmarkEntity
import com.example.labmidexam_smartgeo.data.local.VisitEntity
import com.example.labmidexam_smartgeo.data.remote.ApiService
import com.example.labmidexam_smartgeo.data.remote.RetrofitClient
import com.example.labmidexam_smartgeo.data.worker.VisitSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class LandmarkRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val landmarkDao = db.landmarkDao()
    private val visitDao = db.visitDao()
    private val apiService = RetrofitClient.apiService

    val landmarksFlow: Flow<List<LandmarkEntity>> = landmarkDao.getActiveLandmarksFlow()
    val visitsFlow: Flow<List<VisitEntity>> = visitDao.getAllVisitsFlow()

    suspend fun refreshLandmarks(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getLandmarks(
                action = "get_landmarks",
                key = ApiService.STUDENT_KEY
            )
            if (response.isSuccessful && response.body() != null) {
                val dtos = response.body()!!
                val entities = dtos.map { dto ->
                    LandmarkEntity(
                        dto.id,
                        dto.title ?: "Untitled Landmark",
                        dto.lat,
                        dto.lon,
                        dto.image,
                        dto.isActive ?: 1,
                        dto.visitCount ?: 0,
                        dto.avgDistance ?: 0.0,
                        dto.score ?: 0.0,
                        false
                    )
                }
                landmarkDao.insertOrUpdateLandmarks(entities)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to fetch landmarks: ${response.code()}"))
            }
        } catch (e: Exception) {
            // Offline or network failure: data remains available from Room cache
            Result.failure(e)
        }
    }

    suspend fun visitLandmark(
        landmarkId: Int,
        landmarkTitle: String,
        userLat: Double,
        userLon: Double
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val newVisit = VisitEntity(
                0,
                null,
                landmarkId,
                landmarkTitle,
                userLat,
                userLon,
                System.currentTimeMillis(),
                null,
                "QUEUED_OFFLINE",
                null
            )
            val localId = visitDao.insertVisit(newVisit)

            scheduleSyncWorker()
            Result.success(localId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createLandmark(
        title: String,
        lat: Double,
        lon: Double,
        imageFile: File?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val titlePart = MultipartBody.Part.createFormData("title", title)
            val latPart = MultipartBody.Part.createFormData("lat", lat.toString())
            val lonPart = MultipartBody.Part.createFormData("lon", lon.toString())

            val imagePart = imageFile?.let { file ->
                val mediaType = "image/*".toMediaTypeOrNull()
                val requestFile = file.asRequestBody(mediaType)
                MultipartBody.Part.createFormData("image", file.name, requestFile)
            }

            val response = apiService.createLandmark(
                action = "create_landmark",
                key = ApiService.STUDENT_KEY,
                titlePart = titlePart,
                latPart = latPart,
                lonPart = lonPart,
                image = imagePart
            )

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.id != null) {
                    refreshLandmarks()
                    Result.success("Landmark created successfully (ID: ${body.id})")
                } else {
                    Result.failure(Exception(body.error ?: "Failed to create landmark"))
                }
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteLandmark(landmarkId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            landmarkDao.markAsDeletedLocally(landmarkId)
            val response = apiService.deleteLandmark(
                action = "delete_landmark",
                key = ApiService.STUDENT_KEY,
                id = landmarkId
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.success(Unit) // Handled locally even if network fails
            }
        } catch (e: Exception) {
            Result.success(Unit) // Offline soft delete succeeded locally
        }
    }

    fun scheduleSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueue(syncRequest)
    }
}
