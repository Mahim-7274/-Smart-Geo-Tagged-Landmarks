package com.example.labmidexam_smartgeo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.labmidexam_smartgeo.SmartGeoApplication
import com.example.labmidexam_smartgeo.data.local.LandmarkEntity
import com.example.labmidexam_smartgeo.data.local.VisitEntity
import com.example.labmidexam_smartgeo.util.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as SmartGeoApplication).repository
    private val locationHelper = LocationHelper(application)

    // Navigation & UI state
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _minScoreFilter = MutableStateFlow(0f)
    val minScoreFilter: StateFlow<Float> = _minScoreFilter.asStateFlow()

    private val _sortAscending = MutableStateFlow(false) // Default descending score sort
    val sortAscending: StateFlow<Boolean> = _sortAscending.asStateFlow()

    private val _isSubmittingLandmark = MutableStateFlow(false)
    val isSubmittingLandmark: StateFlow<Boolean> = _isSubmittingLandmark.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    // Filtered & Sorted Landmarks Flow
    val filteredAndSortedLandmarks: StateFlow<List<LandmarkEntity>> = combine(
        repository.landmarksFlow,
        _searchQuery,
        _minScoreFilter,
        _sortAscending
    ) { landmarks, query, minScore, sortAsc ->
        landmarks
            .filter { entity ->
                entity.title.contains(query, ignoreCase = true) && entity.score >= minScore
            }
            .sortedWith { a, b ->
                if (sortAsc) a.score.compareTo(b.score) else b.score.compareTo(a.score)
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Visits Flow
    val visitsState: StateFlow<List<VisitEntity>> = repository.visitsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSelectedTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setMinScoreFilter(score: Float) {
        _minScoreFilter.value = score
    }

    fun setSortAscending(ascending: Boolean) {
        _sortAscending.value = ascending
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun refreshLandmarks() {
        viewModelScope.launch {
            _userMessage.value = "Refreshing landmarks..."
            val result = repository.refreshLandmarks()
            result.onSuccess {
                _userMessage.value = "Landmarks updated!"
            }.onFailure {
                _userMessage.value = "Loaded offline landmarks"
            }
        }
    }

    suspend fun getCurrentLocation(): Pair<Double, Double> = withContext(Dispatchers.IO) {
        try {
            val location = withTimeoutOrNull(2000L) {
                locationHelper.getCurrentLocation()
            }
            if (location != null) {
                Pair(location.latitude, location.longitude)
            } else {
                Pair(23.7625, 90.3782) // Default Dhaka coordinates
            }
        } catch (_: Exception) {
            Pair(23.7625, 90.3782)
        }
    }

    fun visitLandmark(landmark: LandmarkEntity) {
        viewModelScope.launch {
            _userMessage.value = "Recording visit to ${landmark.title}..."
            val (userLat, userLon) = getCurrentLocation()
            val result = repository.visitLandmark(landmark.id, landmark.title, userLat, userLon)
            result.onSuccess {
                _userMessage.value = "Visit recorded for '${landmark.title}'!"
                _selectedTab.value = 2 // Automatically switch to Activity tab to show recorded visit
            }.onFailure { err ->
                _userMessage.value = "Failed to record visit: ${err.message}"
            }
        }
    }

    fun addLandmark(title: String, lat: Double, lon: Double, imageFile: File?) {
        viewModelScope.launch {
            _isSubmittingLandmark.value = true
            val result = repository.createLandmark(title, lat, lon, imageFile)
            _isSubmittingLandmark.value = false
            result.onSuccess { msg ->
                _userMessage.value = msg
                _selectedTab.value = 1 // Switch to Landmarks tab on success
            }.onFailure { err ->
                _userMessage.value = "Error: ${err.message}"
            }
        }
    }

    fun deleteLandmark(landmarkId: Int) {
        viewModelScope.launch {
            val result = repository.deleteLandmark(landmarkId)
            result.onSuccess {
                _userMessage.value = "Landmark deleted"
            }
        }
    }
}
