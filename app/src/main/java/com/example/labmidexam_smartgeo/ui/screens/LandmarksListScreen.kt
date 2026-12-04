package com.example.labmidexam_smartgeo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.labmidexam_smartgeo.data.local.LandmarkEntity
import com.example.labmidexam_smartgeo.data.remote.ApiService
import java.util.Locale

@Composable
fun LandmarksListScreen(
    landmarks: List<LandmarkEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    minScore: Float,
    onMinScoreChange: (Float) -> Unit,
    sortAscending: Boolean,
    onSortToggle: () -> Unit,
    onVisitClick: (LandmarkEntity) -> Unit,
    onDeleteClick: (LandmarkEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search & Filter controls
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text("Search Landmarks") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Min Score: ${minScore.toInt()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.width(100.dp)
            )
            Slider(
                value = minScore,
                onValueChange = onMinScoreChange,
                valueRange = 0f..100f,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(onClick = onSortToggle) {
                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (sortAscending) "Score ▲" else "Score ▼")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (landmarks.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No landmarks found",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(landmarks) { landmark ->
                    LandmarkItemCard(
                        landmark = landmark,
                        onVisitClick = { onVisitClick(landmark) },
                        onDeleteClick = { onDeleteClick(landmark) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LandmarkItemCard(
    landmark: LandmarkEntity,
    onVisitClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val imageUrl = when {
                    landmark.image.isNullOrBlank() -> null
                    landmark.image.startsWith("http") -> landmark.image
                    else -> ApiService.BASE_URL + landmark.image
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(72.dp)
                ) {
                    if (imageUrl != null) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = landmark.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = landmark.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ScoreBadge(score = landmark.score)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Visits: ${landmark.visitCount}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "Avg Dist: %.1f m", landmark.avgDistance),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Landmark",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onVisitClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Visit Landmark")
            }
        }
    }
}

@Composable
private fun ScoreBadge(score: Double) {
    val (bgColor, textColor) = when {
        score >= 70.0 -> Pair(Color(0xFF4CAF50), Color.White)
        score >= 30.0 -> Pair(Color(0xFFFF9800), Color.White)
        else -> Pair(Color(0xFFF44336), Color.White)
    }

    Text(
        text = String.format(Locale.US, "Score %.1f", score),
        style = MaterialTheme.typography.labelMedium,
        color = textColor,
        modifier = Modifier
            .background(bgColor, CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
