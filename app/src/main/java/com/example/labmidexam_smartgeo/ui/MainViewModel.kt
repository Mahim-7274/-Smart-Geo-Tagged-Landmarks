package com.example.labmidexam_smartgeo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.labmidexam_smartgeo.SmartGeoApplication
import com.example.labmidexam_smartgeo.data.local.LandmarkEntity
import com.example.labmidexam_smartgeo.data.local.VisitEntity
import com.example.labmidexam_smartgeo.util.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as SmartGeoApplication).repository
    private val locationHelper = LocationHelper(application)

    val selectedTab = MutableStateFlow(0)
    val searchQuery = MutableStateFlow("")
    val minScoreFilter = MutableStateFlow(0f)
    val sortAscending = MutableStateFlow(false) // false = Descending (high score first)

    val isRefreshing = MutableStateFlow(false)
    val isSubmittingLandmark = MutableStateFlow(false)
    val userMessage = MutableStateFlow<String?>(null)

    val landmarksState: StateFlow<List<LandmarkEntity>> = repository.landmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visitsState: StateFlow<List<VisitEntity>> = repository.visitsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredAndSortedLandmarks: StateFlow<List<LandmarkEntity>> = combine(
        landmarksState,
        searchQuery,
        minScoreFilter,
        sortAscending
    ) { landmarks, query, minScore, asc ->
        landmarks
            .filter { landmark ->
                val titleText = landmark.title ?: ""
                val matchesQuery = titleText.contains(query, ignoreCase = true)
                val matchesScore = landmark.score >= minScore
                matchesQuery && matchesScore
            }
            .sortedWith { a, b ->
                if (asc) a.score.compareTo(b.score) else b.score.compareTo(a.score)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshLandmarks()
    }

    fun setSelectedTab(tabIndex: Int) {
        selectedTab.value = tabIndex
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setMinScoreFilter(score: Float) {
        minScoreFilter.value = score
    }

    fun setSortAscending(ascending: Boolean) {
        sortAscending.value = ascending
    }

    fun clearUserMessage() {
        userMessage.value = null
    }

    fun refreshLandmarks() {
        viewModelScope.launch {
            isRefreshing.value = true
            val result = repository.refreshLandmarks()
            isRefreshing.value = false
            if (result.isFailure) {
                userMessage.value = "Offline mode: Showing cached landmarks"
            }
        }
    }

    fun visitLandmark(landmark: LandmarkEntity) {
        viewModelScope.launch {
            val (lat, lon) = locationHelper.getCurrentLocation()
            val landmarkTitle = landmark.title ?: "Landmark #${landmark.id}"
            val result = repository.visitLandmark(
                landmarkId = landmark.id,
                landmarkTitle = landmarkTitle,
                userLat = lat,
                userLon = lon
            )
            if (result.isSuccess) {
                userMessage.value = "Visit requested for '$landmarkTitle'. Polling background job..."
            } else {
                userMessage.value = "Failed to record visit: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun addLandmark(title: String, lat: Double, lon: Double, imageFile: File?) {
        viewModelScope.launch {
            isSubmittingLandmark.value = true
            val result = repository.createLandmark(title, lat, lon, imageFile)
            isSubmittingLandmark.value = false

            if (result.isSuccess) {
                userMessage.value = result.getOrNull() ?: "Landmark created successfully"
                selectedTab.value = 1 // Switch to Landmarks list tab
            } else {
                userMessage.value = "Error: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun deleteLandmark(landmarkId: Int) {
        viewModelScope.launch {
            val result = repository.deleteLandmark(landmarkId)
            if (result.isSuccess) {
                userMessage.value = "Landmark deleted"
            } else {
                userMessage.value = "Failed to delete landmark"
            }
        }
    }

    suspend fun getCurrentLocation(): Pair<Double, Double> {
        return locationHelper.getCurrentLocation()
    }
}
