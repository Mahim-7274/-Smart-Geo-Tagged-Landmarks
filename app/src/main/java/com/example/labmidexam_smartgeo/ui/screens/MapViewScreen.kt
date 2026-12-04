package com.example.labmidexam_smartgeo.ui.screens

import android.graphics.Color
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.labmidexam_smartgeo.data.local.LandmarkEntity
import com.example.labmidexam_smartgeo.data.remote.ApiService
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private val OSM_DE_TILE_SOURCE = XYTileSource(
    "OSM_DE",
    0,
    19,
    256,
    ".png",
    arrayOf("https://tile.openstreetmap.de/")
)

@Composable
fun MapViewScreen(
    landmarks: List<LandmarkEntity>,
    onVisitClick: (LandmarkEntity) -> Unit
) {
    var selectedLandmark by remember { mutableStateOf<LandmarkEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // "Explore Bangladesh" Header
        Text(
            text = "Explore Bangladesh",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            ),
            color = ComposeColor(0xFF1B4332)
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${landmarks.size} active landmarks • colors relative to scores",
            style = MaterialTheme.typography.bodyMedium,
            color = ComposeColor.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Low / Medium / High Legend Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            LegendItem(color = ComposeColor(0xFFD32F2F), label = "Low")
            LegendItem(color = ComposeColor(0xFFF57C00), label = "Medium")
            LegendItem(color = ComposeColor(0xFF388E3C), label = "High")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Map View Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    Configuration.getInstance().userAgentValue = "Mozilla/5.0 (Android; Mobile; rv:120.0) Gecko/120.0 Firefox/120.0"
                    MapView(context).apply {
                        setTileSource(OSM_DE_TILE_SOURCE)
                        setMultiTouchControls(true)
                        controller.setZoom(7.2)
                        // Center map on Bangladesh
                        controller.setCenter(GeoPoint(23.6850, 90.3563))
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()

                    for (landmark in landmarks) {
                        val marker = Marker(mapView)
                        marker.position = GeoPoint(landmark.lat, landmark.lon)
                        marker.title = landmark.title
                        marker.snippet = "Score: ${String.format("%.1f", landmark.score)}"

                        // Color tint marker based on score
                        val colorHex = when {
                            landmark.score >= 70.0 -> Color.rgb(56, 142, 60)   // Green
                            landmark.score >= 30.0 -> Color.rgb(245, 124, 0)  // Orange
                            else -> Color.rgb(211, 47, 47)                     // Red
                        }
                        marker.icon?.setTint(colorHex)

                        marker.setOnMarkerClickListener { clickedMarker, _ ->
                            selectedLandmark = landmark
                            clickedMarker.showInfoWindow()
                            true
                        }

                        mapView.overlays.add(marker)
                    }
                    mapView.invalidate()
                }
            )

            // Selected Landmark Card Popup
            val landmark = selectedLandmark
            if (landmark != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = landmark.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { selectedLandmark = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close")
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val imageUrl = if (!landmark.image.isNullOrBlank()) {
                                    if (landmark.image.startsWith("http")) landmark.image
                                    else ApiService.BASE_URL + landmark.image
                                } else null

                                if (imageUrl != null) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = landmark.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(70.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                }

                                Column {
                                    Text(
                                        text = "Score: ${String.format("%.1f", landmark.score)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Visits: ${landmark.visitCount}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Avg Dist: ${String.format("%.1f", landmark.avgDistance)} m",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { onVisitClick(landmark) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Visit Landmark")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Tap a marker for details and GPS visit. © OpenStreetMap contributors",
            style = MaterialTheme.typography.bodySmall,
            color = ComposeColor.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun LegendItem(color: ComposeColor, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
