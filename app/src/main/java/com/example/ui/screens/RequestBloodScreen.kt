package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.BloodHeroViewModel

@Composable
fun RequestBloodScreen(
    viewModel: BloodHeroViewModel,
    onSuccessSubmitted: () -> Unit
) {
    val context = LocalContext.current

    var patientName by remember { mutableStateOf("") }
    var bloodGroupRequired by remember { mutableStateOf("O-") }
    var unitsRequired by remember { mutableStateOf("2") }
    var hospitalName by remember { mutableStateOf("") }
    var urgencyLevel by remember { mutableStateOf("Urgent (6 hours)") }
    var contactNumber by remember { mutableStateOf("") }
    var reportPath by remember { mutableStateOf<String?>(null) }
    var isEmergencySos by remember { mutableStateOf(false) }
    var radiusKm by remember { mutableStateOf(10) }

    var expandedGroup by remember { mutableStateOf(false) }
    var expandedUrgency by remember { mutableStateOf(false) }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    val urgencyLevels = listOf("Critical (1 hour)", "Urgent (6 hours)", "Normal (24 hours)")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("request_blood_screen")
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
                    imageVector = Icons.Default.PostAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Create Blood Request",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Submit emergency SOS alerts or standard request schedules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Recipient & Patient Information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Patient Name
                    OutlinedTextField(
                        value = patientName,
                        onValueChange = { patientName = it },
                        label = { Text("Patient Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("request_patient_name")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Blood Group Selection
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = bloodGroupRequired,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Group Required") },
                                leadingIcon = { Icon(Icons.Default.Bloodtype, contentDescription = null, tint = Color.Red) },
                                trailingIcon = {
                                    IconButton(onClick = { expandedGroup = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedGroup = true }
                            )
                            DropdownMenu(
                                expanded = expandedGroup,
                                onDismissRequest = { expandedGroup = false }
                            ) {
                                bloodGroups.forEach { grp ->
                                    DropdownMenuItem(
                                        text = { Text(grp) },
                                        onClick = {
                                            bloodGroupRequired = grp
                                            expandedGroup = false
                                        }
                                    )
                                }
                            }
                        }

                        // Units Required
                        OutlinedTextField(
                            value = unitsRequired,
                            onValueChange = { unitsRequired = it },
                            label = { Text("Units (Bags)") },
                            leadingIcon = { Icon(Icons.Default.LocalMall, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("request_units_required")
                        )
                    }

                    // Hospital Name
                    OutlinedTextField(
                        value = hospitalName,
                        onValueChange = { hospitalName = it },
                        label = { Text("Hospital Name & Department") },
                        leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("request_hospital")
                    )

                    // Contact Phone
                    OutlinedTextField(
                        value = contactNumber,
                        onValueChange = { contactNumber = it },
                        label = { Text("Contact Phone Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("request_contact")
                    )

                    // Urgency dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = urgencyLevel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Urgency Level / Priority") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = if (urgencyLevel.contains("Critical")) Color.Red else MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { expandedUrgency = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedUrgency = true }
                        )
                        DropdownMenu(
                            expanded = expandedUrgency,
                            onDismissRequest = { expandedUrgency = false }
                        ) {
                            urgencyLevels.forEach { lvl ->
                                DropdownMenuItem(
                                    text = { Text(lvl) },
                                    onClick = {
                                        urgencyLevel = lvl
                                        expandedUrgency = false
                                    }
                                )
                            }
                        }
                    }

                    // Medical Report attachment mockup
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            "Upload Medical Report",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Required to verify urgency authentic state and prevent spam.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = reportPath ?: "No file attached",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                fontWeight = if (reportPath != null) FontWeight.Medium else FontWeight.Normal,
                                color = if (reportPath != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FilledTonalButton(
                                onClick = {
                                    reportPath = "verification_report_bloodhero_${System.currentTimeMillis() % 1000}.pdf"
                                    Toast.makeText(context, "Mock Document Attached Successfully!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Select PDF/JPG", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    // Emergency SOS Toggle Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isEmergencySos) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            )
                            .border(
                                1.5.dp,
                                if (isEmergencySos) MaterialTheme.colorScheme.error
                                else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = if (isEmergencySos) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "SOS EMERGENCY ALERT",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isEmergencySos) Color.Red else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Activate real-time volunteer response panel.",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }

                            Switch(
                                checked = isEmergencySos,
                                onCheckedChange = { isEmergencySos = it },
                                modifier = Modifier.testTag("sos_switch")
                            )
                        }

                        // SOS custom settings
                        AnimatedVisibility(visible = isEmergencySos) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Text(
                                    text = "SMS Broadcast Notifications Radius",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Donors within this km range will be pushed SMS gateways & WhatsApp links.",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(5, 10, 20).forEach { km ->
                                        val isSelected = radiusKm == km
                                        OutlinedButton(
                                            onClick = { radiusKm = km },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.error else Color.Transparent
                                            ),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                                            )
                                        ) {
                                            Text(
                                                text = "${km} KM",
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Action Submit Button
                    Button(
                        onClick = {
                            val bags = unitsRequired.toIntOrNull() ?: 1
                            if (patientName.isEmpty() || hospitalName.isEmpty() || contactNumber.isEmpty()) {
                                Toast.makeText(context, "All form fields are required!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.createBloodRequest(
                                    patientName = patientName,
                                    bloodGroupRequired = bloodGroupRequired,
                                    unitsRequired = bags,
                                    hospitalName = hospitalName,
                                    urgencyLevel = urgencyLevel,
                                    contactNumber = contactNumber,
                                    medicalReportPath = reportPath,
                                    isEmergencySos = isEmergencySos,
                                    radiusKm = radiusKm
                                )
                                Toast.makeText(context, "Request successfully posted to relay database!", Toast.LENGTH_LONG).show()
                                onSuccessSubmitted()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEmergencySos) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_request_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isEmergencySos) "LAUNCH EMERGENCY SOS ALERTS" else "Submit Blood Donation Request",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
