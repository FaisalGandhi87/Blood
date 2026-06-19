package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "donors")
data class Donor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val mobile: String,
    val email: String,
    val bloodGroup: String,
    val city: String,
    val locationGps: String, // e.g. "37.7749,-122.4194"
    val lastDonationDate: String, // YYYY-MM-DD or "None"
    val isAvailable: Boolean = true,
    val isPlasmaDonor: Boolean = false,
    val isPlateletDonor: Boolean = false,
    val isThalassemiaSupport: Boolean = false,
    val donationHistoryCount: Int = 0
)

@Entity(tableName = "blood_requests")
data class BloodRequest(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val patientName: String,
    val bloodGroupRequired: String,
    val unitsRequired: Int,
    val hospitalName: String,
    val urgencyLevel: String, // "Critical (1 hour)", "Urgent (6 hours)", "Normal (24 hours)"
    val contactNumber: String,
    val medicalReportPath: String? = null, // URI string of mockup file
    val isEmergencySos: Boolean = false,
    val sosRadiusKm: Int = 10, // 5, 10, 20 km
    val status: String = "Pending", // "Pending", "Accepted", "Completed"
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double = 37.7749,
    val longitude: Double = -122.4194
)

@Entity(tableName = "request_tracking")
data class RequestTracking(
    @PrimaryKey val requestId: Long,
    val donorsContacted: Int = 0,
    val donorsAccepted: Int = 0,
    val donorsEnRoute: Int = 0,
    val bloodCollectedUnits: Int = 0,
    val isCompleted: Boolean = false
)

@Entity(tableName = "blood_banks")
data class BloodBank(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: String, // "Blood Bank", "Hospital", "Donation Center"
    val city: String,
    val address: String,
    val contact: String,
    val latitude: Double,
    val longitude: Double,
    val aPositiveUnits: Int = 10,
    val aNegativeUnits: Int = 5,
    val bPositiveUnits: Int = 12,
    val bNegativeUnits: Int = 4,
    val abPositiveUnits: Int = 6,
    val abNegativeUnits: Int = 2,
    val oPositiveUnits: Int = 20,
    val oNegativeUnits: Int = 8
)
