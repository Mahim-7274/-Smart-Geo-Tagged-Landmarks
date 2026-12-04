package com.example.labmidexam_smartgeo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.labmidexam_smartgeo.data.local.VisitEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityScreen(
    visits: List<VisitEntity>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Recent Activity Log",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (visits.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No visits recorded yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(visits) { visit ->
                    VisitItemCard(visit = visit)
                }
            }
        }
    }
}

@Composable
private fun VisitItemCard(visit: VisitEntity) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(visit.timestamp))

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = visit.landmarkTitle,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = visit.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Time: $formattedDate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "User GPS: (${String.format(Locale.US, "%.4f", visit.userLat)}, ${String.format(Locale.US, "%.4f", visit.userLon)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            val distanceText = when {
                visit.distance != null -> {
                    if (visit.distance >= 1000.0) {
                        String.format(Locale.US, "Distance: %.2f km", visit.distance / 1000.0)
                    } else {
                        String.format(Locale.US, "Distance: %.1f m", visit.distance)
                    }
                }
                visit.status == "PENDING" -> "Distance: Polling background job..."
                visit.status == "QUEUED_OFFLINE" -> "Distance: Queued for sync"
                else -> "Distance: ${visit.errorMessage ?: "Unknown error"}"
            }

            Text(
                text = distanceText,
                style = MaterialTheme.typography.bodyMedium,
                color = if (visit.distance != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (label, bgColor) = when (status) {
        "COMPLETED" -> Pair("Completed", Color(0xFF4CAF50))
        "PENDING" -> Pair("Pending", Color(0xFFFF9800))
        "QUEUED_OFFLINE" -> Pair("Queued", Color(0xFF2196F3))
        else -> Pair("Failed", Color(0xFFF44336))
    }

    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        modifier = Modifier
            .background(bgColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}
