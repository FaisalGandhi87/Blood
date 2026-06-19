package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.viewmodel.BloodHeroViewModel

@Composable
fun DirectoryScreen(
    viewModel: BloodHeroViewModel
) {
    val context = LocalContext.current
    val facilities by viewModel.allBloodBanks.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("All") }

    val filterOptions = listOf("All", "Blood Bank", "Hospital", "Donation Center")

    val filteredFacilities = facilities.filter { fac ->
        val matchSearch = fac.name.contains(searchQuery, ignoreCase = true) || fac.city.contains(searchQuery, ignoreCase = true)
        val matchFilter = selectedTypeFilter == "All" || fac.type == selectedTypeFilter
        matchSearch && matchFilter
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("directory_screen")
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
                    imageVector = Icons.Default.LocalHospital,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Facility & Blood Bank Directory",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Verify real-time blood storage levels in nearby hubs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Search Input & Filtering Bar
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name or city...") },
                        leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("directory_search_input"),
                        singleLine = true
                    )

                    // Horizontally scrolling filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filterOptions.forEach { opt ->
                            val isSelected = selectedTypeFilter == opt
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedTypeFilter = opt },
                                label = { Text(opt, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("fac_filter_${opt.replace(" ","_")}")
                            )
                        }
                    }
                }
            }
        }

        // List facilities
        if (filteredFacilities.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No local facilities match search.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredFacilities) { fac ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when (fac.type) {
                                        "Blood Bank" -> MaterialTheme.colorScheme.primaryContainer
                                        "Hospital" -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    Text(
                                        text = fac.type.uppercase(),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Text(
                                    text = fac.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = fac.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }

                            // GPS / Call Quick Trigger Actions
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        val geoIntent = Intent(Intent.ACTION_VIEW).apply {
                                            data = Uri.parse("geo:${fac.latitude},${fac.longitude}?q=${Uri.encode(fac.name)}")
                                        }
                                        context.startActivity(geoIntent)
                                        viewModel.addLog("Navigated via Map API to ${fac.name}")
                                    },
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                        .size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Directions,
                                        contentDescription = "Map route",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${fac.contact}")
                                        }
                                        context.startActivity(dialIntent)
                                        viewModel.addLog("Triggered contact dial to facility ${fac.name}")
                                    },
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                        .size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = "Contact facility",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Complete Blood Stock Inventory grid!
                        Text(
                            text = "Real-Time Blood Storage Levels",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                "A+" to fac.aPositiveUnits,
                                "A-" to fac.aNegativeUnits,
                                "B+" to fac.bPositiveUnits,
                                "B-" to fac.bNegativeUnits,
                                "AB+" to fac.abPositiveUnits,
                                "AB-" to fac.abNegativeUnits,
                                "O+" to fac.oPositiveUnits,
                                "O-" to fac.oNegativeUnits
                            ).forEach { (group, units) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .border(
                                            0.5.dp,
                                            if (units < 5) MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                                            else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = group,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (units < 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$units U",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (units < 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                        )
                                        // Low stock alert label
                                        if (units < 5) {
                                            Text("CRIT", fontSize = 6.sp, color = Color.Red, fontWeight = FontWeight.Bold)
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
