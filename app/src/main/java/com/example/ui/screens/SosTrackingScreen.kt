package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.BloodHeroViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SosTrackingScreen(
    viewModel: BloodHeroViewModel,
    onNavigateHome: () -> Unit
) {
    val context = LocalContext.current
    val requests by viewModel.allRequests.collectAsStateWithLifecycle()
    val trackedId by viewModel.trackedRequestId.collectAsStateWithLifecycle()
    val activeTracking by viewModel.activeTracking.collectAsStateWithLifecycle()
    val systemLogs by viewModel.liveAlertsLog.collectAsStateWithLifecycle()

    val currentSosRequest = requests.find { it.id == trackedId }

    // Visual map simulation state: pulse radiuses
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_map")
    val pulseMapVal by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "map_pulse"
    )

    // Simulating volunteer dots positions over time
    val donorPointers = remember {
        listOf(
            Offset(-50f, -80f),
            Offset(70f, 60f),
            Offset(-90f, 40f),
            Offset(30f, -110f),
            Offset(100f, -20f),
            Offset(-60f, -120f)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sos_tracking_screen")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CellTower,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Live SOS Response Dashboard",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Real-time dispatch, routing, and volunteer tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (currentSosRequest == null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Active Recipient SOS Selected",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "To track a live response dashboard, please trigger or select an active SOS request from the home dashboard.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onNavigateHome) {
                            Text("Go to Dashboard")
                        }
                    }
                }
            }
        } else {
            // Tracked Request context
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "PATIENT SOS CASE: #${currentSosRequest.id}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "${currentSosRequest.patientName} (${currentSosRequest.bloodGroupRequired})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Required: ${currentSosRequest.unitsRequired} Units • ${currentSosRequest.hospitalName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Giant badge
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Active alert",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Real-Time Response Counter Metrics
            item {
                val tracking = activeTracking
                val countContacted = tracking?.donorsContacted ?: 0
                val countAccepted = tracking?.donorsAccepted ?: 0
                val countEnRoute = tracking?.donorsEnRoute ?: 0
                val countCollected = tracking?.bloodCollectedUnits ?: 0

                val targetUnits = currentSosRequest.unitsRequired

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Fulfillment Status: $countCollected / $targetUnits Units Collected",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Linear indicator
                    val progressPercent = (countCollected.toFloat() / targetUnits.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progressPercent },
                        color = if (progressPercent >= 1.0) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .testTag("collection_progress")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Contacted Column Card
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Contacted", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "$countContacted",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black
                                )
                                Text("SMS & Pushes", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // Accepted Column Card
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Accepted", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "$countAccepted",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF4CAF50)
                                )
                                Text("Registered", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // En Route Column Card
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("En Route", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "$countEnRoute",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Vehicles Live", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // High Fidelity Custom Canvas Radar/Map Widget
            item {
                Text(
                    text = "Interactive Volunteer Relay Map",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .testTag("interactive_radar_map"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val errorColor = MaterialTheme.colorScheme.error
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val strokeColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val canvasWidth = size.width
                            val canvasHeight = size.height
                            val center = Offset(canvasWidth / 2f, canvasHeight / 2f)

                            // Draw central alert concentric target circles
                            drawCircle(
                                color = strokeColor,
                                radius = 40.dp.toPx(),
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawCircle(
                                color = strokeColor,
                                radius = 80.dp.toPx(),
                                style = Stroke(width = 1.dp.toPx())
                            )

                            // Active simulated radio pulse radial ring
                            drawCircle(
                                color = errorColor.copy(alpha = (1f - pulseMapVal).coerceIn(0f, 1f)),
                                radius = (pulseMapVal * 120.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx())
                            )

                            // Draw coordinates crosshairs-lines
                            drawLine(
                                color = strokeColor,
                                start = Offset(0f, center.y),
                                end = Offset(canvasWidth, center.y),
                                strokeWidth = 0.5.dp.toPx()
                            )
                            drawLine(
                                color = strokeColor,
                                start = Offset(center.x, 0f),
                                end = Offset(center.x, canvasHeight),
                                strokeWidth = 0.5.dp.toPx()
                            )

                            // Render simulated donor pinpoints
                            val progressMultiplier = (pulseMapVal * 0.4f) + 0.6f
                            donorPointers.forEachIndexed { i, offset ->
                                // Slowly converge some pointers towards the center
                                val xPos = center.x + (offset.x * (1f - (progressMultiplier * 0.1f * (i % 3 + 1))))
                                val yPos = center.y + (offset.y * (1f - (progressMultiplier * 0.1f * (i % 3 + 1))))

                                // Glowing donor aura
                                drawCircle(
                                    color = Color(0xFF4CAF50).copy(alpha = 0.3f),
                                    radius = 6.dp.toPx() + (cos(pulseMapVal * 5f) * 2.dp.toPx()),
                                    center = Offset(xPos, yPos)
                                )
                                // Donor pin dot
                                drawCircle(
                                    color = Color(0xFF4CAF50),
                                    radius = 4.dp.toPx(),
                                    center = Offset(xPos, yPos)
                                )
                            }

                            // Glowing Central Hospital Marker
                            drawCircle(
                                color = errorColor.copy(alpha = 0.2f),
                                radius = 16.dp.toPx(),
                                center = center
                            )
                            drawCircle(
                                color = errorColor,
                                radius = 7.dp.toPx(),
                                center = center
                            )
                        }

                        // Overlay labels
                        Surface(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(top = 34.dp),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.error,
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "HOSPITAL",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        // Stats overlay at bottom-left
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                .padding(8.dp)
                        ) {
                            Text(
                                "Live GPS Feed",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Relaying 6 nearby O- Heroes...",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Notification alert info overlay at top-right
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF4CAF50).copy(alpha = 0.9f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "GPS MATCHED within 10km",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Real-Time Dispatch and API Logs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapCalls,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Automated Dispatch Logs",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        systemLogs.take(8).forEach { log ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = if (log.contains("🚨")) Icons.Default.Favorite else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (log.contains("🚨")) Color.Red else Color(0xFF4CAF50),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = log,
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Active Controls Dashboard
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Emergency Response Controls",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // WhatsApp Sharing Trigger
                            Button(
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "🚨 EMERGENCY SOS BLOOD REQUEST 🚨\nPATIENT: ${currentSosRequest.patientName}\nGROUP REQUIRED: ${currentSosRequest.bloodGroupRequired}\nUNITS: ${currentSosRequest.unitsRequired}\nHOSPITAL: ${currentSosRequest.hospitalName}\nCONTACT: ${currentSosRequest.contactNumber}\nJoin BloodHero and volunteer now!"
                                        )
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Share Emergency SOS")
                                    context.startActivity(shareIntent)
                                    viewModel.addLog("Triggered WhatsApp share dialog for general public engagement.")
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)), // WhatsApp Green
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(44.dp)
                                    .testTag("whatsapp_share_btn")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Broadcast to WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            // Manual cancellation/Fulfill
                            FilledTonalButton(
                                onClick = {
                                    viewModel.updateRequestStatusInDb(currentSosRequest.id, "Completed")
                                    Toast.makeText(context, "SOS marked completed! Volunteers thanked.", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("fulfill_sos_btn")
                            ) {
                                Text("Mark Fulfilled", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
