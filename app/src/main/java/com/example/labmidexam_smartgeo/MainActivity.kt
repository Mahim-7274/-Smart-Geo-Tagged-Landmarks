package com.example.labmidexam_smartgeo

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labmidexam_smartgeo.ui.MainViewModel
import com.example.labmidexam_smartgeo.ui.screens.ActivityScreen
import com.example.labmidexam_smartgeo.ui.screens.AddLandmarkScreen
import com.example.labmidexam_smartgeo.ui.screens.LandmarksListScreen
import com.example.labmidexam_smartgeo.ui.screens.MapViewScreen
import com.example.labmidexam_smartgeo.ui.theme.LabMidExam_SmartGeoTheme

class MainActivity : ComponentActivity() {

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request location permissions
        locationPermissionRequest.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        setContent {
            LabMidExam_SmartGeoTheme {
                SmartGeoApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartGeoApp(viewModel: MainViewModel = viewModel()) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val landmarks by viewModel.filteredAndSortedLandmarks.collectAsState()
    val visits by viewModel.visitsState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val minScore by viewModel.minScoreFilter.collectAsState()
    val sortAscending by viewModel.sortAscending.collectAsState()
    val isSubmitting by viewModel.isSubmittingLandmark.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Smart Landmarks",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = Color(0xFF1B4332)
                        )
                        Text(
                            text = "Landmarks synchronized",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = { viewModel.refreshLandmarks() },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Refresh", color = Color(0xFF1B4332))
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    icon = { Icon(Icons.Default.Place, contentDescription = "Map") },
                    label = { Text("Map") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.setSelectedTab(1) },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Landmarks") },
                    label = { Text("Landmarks") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.setSelectedTab(2) },
                    icon = { Icon(Icons.Default.History, contentDescription = "Activity") },
                    label = { Text("Activity") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { viewModel.setSelectedTab(3) },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add/View") },
                    label = { Text("Add/View") }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> MapViewScreen(
                    landmarks = landmarks,
                    onVisitClick = { landmark ->
                        viewModel.visitLandmark(landmark)
                    }
                )
                1 -> LandmarksListScreen(
                    landmarks = landmarks,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    minScore = minScore,
                    onMinScoreChange = { viewModel.setMinScoreFilter(it) },
                    sortAscending = sortAscending,
                    onSortToggle = { viewModel.setSortAscending(!sortAscending) },
                    onVisitClick = { landmark -> viewModel.visitLandmark(landmark) },
                    onDeleteClick = { landmark -> viewModel.deleteLandmark(landmark.id) }
                )
                2 -> ActivityScreen(
                    visits = visits
                )
                3 -> AddLandmarkScreen(
                    isSubmitting = isSubmitting,
                    onFetchLocation = { viewModel.getCurrentLocation() },
                    onSubmitLandmark = { title, lat, lon, imageFile ->
                        viewModel.addLandmark(title, lat, lon, imageFile)
                    }
                )
            }
        }
    }
}
