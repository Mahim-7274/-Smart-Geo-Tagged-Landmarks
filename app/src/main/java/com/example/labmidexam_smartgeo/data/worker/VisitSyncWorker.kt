package com.example.labmidexam_smartgeo.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.labmidexam_smartgeo.data.local.AppDatabase
import com.example.labmidexam_smartgeo.data.local.LandmarkEntity
import com.example.labmidexam_smartgeo.data.local.VisitEntity
import com.example.labmidexam_smartgeo.data.remote.ApiService
import com.example.labmidexam_smartgeo.data.remote.RetrofitClient
import com.example.labmidexam_smartgeo.data.remote.VisitRequest
import kotlinx.coroutines.delay

class VisitSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val db = AppDatabase.getInstance(context)
    private val visitDao = db.visitDao()
    private val landmarkDao = db.landmarkDao()
    private val apiService = RetrofitClient.apiService

    override suspend fun doWork(): Result {
        return try {
            val pendingOrQueued = visitDao.getPendingOrQueuedVisits()
            if (pendingOrQueued.isEmpty()) {
                return Result.success()
            }

            var hasRemainingPending = false

            for (visit in pendingOrQueued) {
                var currentVisit = visit

                // Step 1: Drain offline queued visit requests
                if (currentVisit.status == "QUEUED_OFFLINE" || (currentVisit.status == "PENDING" && currentVisit.jobId == null)) {
                    try {
                        val response = apiService.visitLandmark(
                            action = "visit_landmark",
                            key = ApiService.STUDENT_KEY,
                            request = VisitRequest(
                                landmarkId = currentVisit.landmarkId,
                                userLat = currentVisit.userLat,
                                userLon = currentVisit.userLon
                            )
                        )

                        if (response.isSuccessful && response.body() != null) {
                            val body = response.body()!!
                            if (body.jobId != null) {
                                currentVisit = VisitEntity(
                                    currentVisit.localId,
                                    body.jobId,
                                    currentVisit.landmarkId,
                                    currentVisit.landmarkTitle,
                                    currentVisit.userLat,
                                    currentVisit.userLon,
                                    currentVisit.timestamp,
                                    currentVisit.distance,
                                    "PENDING",
                                    null
                                )
                                visitDao.updateVisit(currentVisit)
                            } else if (body.error != null) {
                                currentVisit = VisitEntity(
                                    currentVisit.localId,
                                    currentVisit.jobId,
                                    currentVisit.landmarkId,
                                    currentVisit.landmarkTitle,
                                    currentVisit.userLat,
                                    currentVisit.userLon,
                                    currentVisit.timestamp,
                                    currentVisit.distance,
                                    "FAILED",
                                    body.error
                                )
                                visitDao.updateVisit(currentVisit)
                                continue
                            }
                        } else {
                            hasRemainingPending = true
                            continue
                        }
                    } catch (e: Exception) {
                        hasRemainingPending = true
                        continue
                    }
                }

                // Step 2: Poll pending visit jobs
                if (currentVisit.status == "PENDING" && currentVisit.jobId != null) {
                    var pollAttempts = 0
                    var isResolved = false

                    while (pollAttempts < 5 && !isResolved) {
                        try {
                            val statusResponse = apiService.getJobStatus(
                                action = "get_job_status",
                                key = ApiService.STUDENT_KEY,
                                jobId = currentVisit.jobId
                            )
                            if (statusResponse.isSuccessful && statusResponse.body() != null) {
                                val body = statusResponse.body()!!
                                when (body.status) {
                                    "done" -> {
                                        currentVisit = VisitEntity(
                                            currentVisit.localId,
                                            currentVisit.jobId,
                                            currentVisit.landmarkId,
                                            currentVisit.landmarkTitle,
                                            currentVisit.userLat,
                                            currentVisit.userLon,
                                            currentVisit.timestamp,
                                            body.distance,
                                            "COMPLETED",
                                            null
                                        )
                                        visitDao.updateVisit(currentVisit)
                                        isResolved = true
                                        refreshLandmarksList()
                                    }
                                    "failed" -> {
                                        currentVisit = VisitEntity(
                                            currentVisit.localId,
                                            currentVisit.jobId,
                                            currentVisit.landmarkId,
                                            currentVisit.landmarkTitle,
                                            currentVisit.userLat,
                                            currentVisit.userLon,
                                            currentVisit.timestamp,
                                            currentVisit.distance,
                                            "FAILED",
                                            body.error ?: "Job failed"
                                        )
                                        visitDao.updateVisit(currentVisit)
                                        isResolved = true
                                    }
                                    "pending" -> {
                                        pollAttempts++
                                        if (pollAttempts < 5) {
                                            delay(2000)
                                        }
                                    }
                                    else -> {
                                        pollAttempts++
                                    }
                                }
                            } else {
                                pollAttempts++
                            }
                        } catch (e: Exception) {
                            pollAttempts++
                        }
                    }

                    if (!isResolved) {
                        hasRemainingPending = true
                    }
                }
            }

            if (hasRemainingPending) {
                Result.retry()
            } else {
                Result.success()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun refreshLandmarksList() {
        try {
            val response = apiService.getLandmarks(
                action = "get_landmarks",
                key = ApiService.STUDENT_KEY
            )
            if (response.isSuccessful && response.body() != null) {
                val entities = response.body()!!.map { dto ->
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
            }
        } catch (_: Exception) {
        }
    }
}
