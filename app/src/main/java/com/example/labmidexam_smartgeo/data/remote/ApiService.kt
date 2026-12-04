package com.example.labmidexam_smartgeo.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {

    companion object {
        const val STUDENT_KEY = "22299351"
        const val BASE_URL = "https://labs.anontech.info/cse489/exm3/"
    }

    @GET("api.php")
    suspend fun getLandmarks(
        @Query("action") action: String,
        @Query("key") key: String
    ): Response<List<LandmarkDto>>

    @POST("api.php")
    suspend fun visitLandmark(
        @Query("action") action: String,
        @Query("key") key: String,
        @Body request: VisitRequest
    ): Response<VisitResponse>

    @GET("api.php")
    suspend fun getJobStatus(
        @Query("action") action: String,
        @Query("key") key: String,
        @Query("job_id") jobId: Int
    ): Response<JobStatusResponse>

    @Multipart
    @POST("api.php")
    suspend fun createLandmark(
        @Query("action") action: String,
        @Query("key") key: String,
        @Part titlePart: MultipartBody.Part,
        @Part latPart: MultipartBody.Part,
        @Part lonPart: MultipartBody.Part,
        @Part image: MultipartBody.Part?
    ): Response<CreateLandmarkResponse>

    @FormUrlEncoded
    @POST("api.php")
    suspend fun deleteLandmark(
        @Query("action") action: String,
        @Query("key") key: String,
        @Field("id") id: Int
    ): Response<DeleteRestoreResponse>

    @FormUrlEncoded
    @POST("api.php")
    suspend fun restoreLandmark(
        @Query("action") action: String,
        @Query("key") key: String,
        @Field("id") id: Int
    ): Response<DeleteRestoreResponse>
}
