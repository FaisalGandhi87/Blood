package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BloodBank
import com.example.data.BloodRequest
import com.example.viewmodel.BloodHeroViewModel

@Composable
fun AdminScreen(
    viewModel: BloodHeroViewModel
) {
    val context = LocalContext.current
    val donors by viewModel.allDonors.collectAsStateWithLifecycle()
    val requests by viewModel.allRequests.collectAsStateWithLifecycle()
    val facilities by viewModel.allBloodBanks.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("Inventory") } // "Inventory", "Requests", "FacilityForm"

    // Form states for adding new bank
    var facName by remember { mutableStateOf("") }
    var facType by remember { mutableStateOf("Blood Bank") } // Hospital, Donation Center, etc.
    var facCity by remember { mutableStateOf("") }
    var facAddress by remember { mutableStateOf("") }
    var facContact by remember { mutableStateOf("") }

    val facTypes = listOf("Blood Bank", "Hospital", "Donation Center")
    var expandedType by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_screen")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Admin Panel & Governance",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Manage stocks, verify registries, and register medical hubs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Horizontal toggle tab-bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Inventory", "Requests", "Add Facilities").forEach { tab ->
                    val isSelected = activeTab == tab
                    Button(
                        onClick = { activeTab = tab },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_tab_${tab.replace(" ", "_")}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text(
                            text = tab,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // TAB CONTENT: Inventory Manager Grid
        if (activeTab == "Inventory") {
            item {
                Text(
                    text = "Manage Hub Registries and Stocks",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (facilities.isEmpty()) {
                item {
                    Text("No hubs active to manage storage.", modifier = Modifier.padding(12.dp))
                }
            } else {
                items(facilities) { fac ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = fac.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${fac.type} • ${fac.city}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Action adjust table
                            listOf(
                                "A+" to fac.aPositiveUnits,
                                "A-" to fac.aNegativeUnits,
                                "B+" to fac.bPositiveUnits,
                                "B-" to fac.bNegativeUnits,
                                "AB+" to fac.abPositiveUnits,
                                "AB-" to fac.abNegativeUnits,
                                "O+" to fac.oPositiveUnits,
                                "O-" to fac.oNegativeUnits
                            ).chunked(4).forEach { rowStock ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowStock.forEach { (grp, units) ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                .padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(text = grp, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            Text(text = "$units U", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                // Decrement button
                                                IconButton(
                                                    onClick = { viewModel.manageInventory(fac.id, grp, -1) },
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    Icon(Icons.Default.Remove, contentDescription = "Decrease stock", modifier = Modifier.size(10.dp))
                                                }
                                                // Increment button
                                                IconButton(
                                                    onClick = { viewModel.manageInventory(fac.id, grp, 1) },
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "Increase stock", modifier = Modifier.size(10.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB CONTENT: Request Governance Manager
        if (activeTab == "Requests") {
            item {
                Text(
                    text = "Govern Active Requests Database",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (requests.isEmpty()) {
                item {
                    Text("No blood requests logged in historical logs.", modifier = Modifier.padding(12.dp))
                }
            } else {
                items(requests) { req ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${req.patientName} (${req.bloodGroupRequired})",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Req: ${req.unitsRequired} U • Hospital: ${req.hospitalName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = when (req.status) {
                                        "Completed" -> Color(0xFF4CAF50).copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                    }
                                ) {
                                    Text(
                                        text = req.status.uppercase(),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (req.status == "Completed") Color(0xFF4CAF50) else Color.Red,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Mark Fulfill Button
                                if (req.status != "Completed") {
                                    Button(
                                        onClick = { viewModel.updateRequestStatusInDb(req.id, "Completed") },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .testTag("admin_complete_${req.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                    ) {
                                        Text("Fulfill Request", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Delete Request Button
                                OutlinedButton(
                                    onClick = { viewModel.deleteBloodRequest(req) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("admin_delete_${req.id}"),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                ) {
                                    Text("Delete Entry", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB CONTENT: Form to Add New Facilities
        if (activeTab == "Add Facilities") {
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
                            text = "Register Facility Hub",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )

                        // Name
                        OutlinedTextField(
                            value = facName,
                            onValueChange = { facName = it },
                            label = { Text("Facility / Hospital Name") },
                            leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_fac_name"),
                            singleLine = true
                        )

                        // Type Dropdown dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = "Type: $facType",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { expandedType = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedType = true }
                            )
                            DropdownMenu(
                                expanded = expandedType,
                                onDismissRequest = { expandedType = false }
                            ) {
                                facTypes.forEach { typ ->
                                    DropdownMenuItem(
                                        text = { Text(typ) },
                                        onClick = {
                                            facType = typ
                                            expandedType = false
                                        }
                                    )
                                }
                            }
                        }

                        // City
                        OutlinedTextField(
                            value = facCity,
                            onValueChange = { facCity = it },
                            label = { Text("City") },
                            leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_fac_city"),
                            singleLine = true
                        )

                        // Address
                        OutlinedTextField(
                            value = facAddress,
                            onValueChange = { facAddress = it },
                            label = { Text("Full Street Address") },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Contact Number
                        OutlinedTextField(
                            value = facContact,
                            onValueChange = { facContact = it },
                            label = { Text("Contact Telephone") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (facName.isEmpty() || facCity.isEmpty()) {
                                    Toast.makeText(context, "Name and City of facility are required!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.addNewBloodBank(
                                        name = facName,
                                        type = facType,
                                        city = facCity,
                                        address = facAddress,
                                        contact = facContact,
                                        latitude = 37.7749,
                                        longitude = -122.4194
                                    )
                                    Toast.makeText(context, "Facility successfully registered!", Toast.LENGTH_SHORT).show()
                                    facName = ""
                                    facCity = ""
                                    facAddress = ""
                                    facContact = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("admin_save_facility"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Create Facility Entry", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
