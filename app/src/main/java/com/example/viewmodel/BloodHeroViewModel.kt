package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class BloodHeroViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = BloodHeroRepository(
        database.donorDao(),
        database.bloodRequestDao(),
        database.bloodBankDao()
    )

    // Data lists from DB
    val allDonors: StateFlow<List<Donor>> = repository.allDonors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRequests: StateFlow<List<BloodRequest>> = repository.allRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBloodBanks: StateFlow<List<BloodBank>> = repository.allBloodBanks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently registered profile of "This User" on device
    private val _currentUserProfile = MutableStateFlow<Donor?>(null)
    val currentUserProfile: StateFlow<Donor?> = _currentUserProfile.asStateFlow()

    // Search filter states
    val searchBloodGroup = MutableStateFlow("All")
    val searchCity = MutableStateFlow("All")
    val searchDistance = MutableStateFlow(10) // default 10 km
    val searchOnlyAvailable = MutableStateFlow(false)
    val searchModuleFilter = MutableStateFlow("Whole Blood") // "Whole Blood", "Plasma", "Platelet", "Thalassemia support"

    // Search results combining all filters
    val filteredDonors: StateFlow<List<Donor>> = combine(
        allDonors,
        searchBloodGroup,
        searchCity,
        searchOnlyAvailable,
        searchModuleFilter
    ) { donors, group, city, onlyAvailable, module ->
        donors.filter { donor ->
            val matchGroup = group == "All" || donor.bloodGroup == group
            val matchCity = city == "All" || donor.city.equals(city, ignoreCase = true)
            val matchAvailable = !onlyAvailable || donor.isAvailable
            val matchModule = when (module) {
                "Plasma" -> donor.isPlasmaDonor
                "Platelet" -> donor.isPlateletDonor
                "Thalassemia support" -> donor.isThalassemiaSupport
                else -> true
            }
            matchGroup && matchCity && matchAvailable && matchModule
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Request SOS Tracking
    private val _trackedRequestId = MutableStateFlow<Long?>(null)
    val trackedRequestId: StateFlow<Long?> = _trackedRequestId.asStateFlow()

    val activeTracking: StateFlow<RequestTracking?> = _trackedRequestId.flatMapLatest { id ->
        if (id != null) {
            repository.getTrackingForRequest(id)
        } else {
            flowOf(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Simulation log alerts ("SMS sent", "WhatsApp ready", etc.)
    private val _liveAlertsLog = MutableStateFlow<List<String>>(
        listOf("System initialized: Ready for alerts.")
    )
    val liveAlertsLog: StateFlow<List<String>> = _liveAlertsLog.asStateFlow()

    // Map of active simulator jobs
    private val simulationJobs = mutableMapOf<Long, Job>()

    init {
        // Auto-detect a current user if John Doe is initial mock, let's load first donor as current user or none
        viewModelScope.launch {
            allDonors.collect { list ->
                if (list.isNotEmpty() && _currentUserProfile.value == null) {
                    _currentUserProfile.value = list.first() // mock logged-in user
                }
            }
        }
    }

    fun selectTrackedRequest(requestId: Long) {
        _trackedRequestId.value = requestId
    }

    fun addLog(message: String) {
        val current = _liveAlertsLog.value.toMutableList()
        current.add(0, "[${System.currentTimeMillis().toTimeString()}] $message")
        _liveAlertsLog.value = current.take(30) // Cap to last 30 logs
    }

    // 1. Donor Registration
    fun registerOrUpdateDonor(
        name: String,
        mobile: String,
        email: String,
        bloodGroup: String,
        city: String,
        locationGps: String,
        lastDonationDate: String,
        isAvailable: Boolean,
        isPlasma: Boolean,
        isPlatelet: Boolean,
        isThalassemia: Boolean
    ) {
        viewModelScope.launch {
            val existing = _currentUserProfile.value
            val donor = Donor(
                id = existing?.id ?: 0L,
                name = name,
                mobile = mobile,
                email = email,
                bloodGroup = bloodGroup,
                city = city,
                locationGps = locationGps,
                lastDonationDate = lastDonationDate,
                isAvailable = isAvailable,
                isPlasmaDonor = isPlasma,
                isPlateletDonor = isPlatelet,
                isThalassemiaSupport = isThalassemia,
                donationHistoryCount = existing?.donationHistoryCount ?: 0
            )

            val id = repository.insertDonor(donor)
            val finalDonor = donor.copy(id = if (donor.id == 0L) id else donor.id)
            _currentUserProfile.value = finalDonor
            addLog("Profile updated for user ${name} (${bloodGroup})")
        }
    }

    // Increments donation count and updates the date
    fun recordDonation(date: String) {
        val current = _currentUserProfile.value ?: return
        viewModelScope.launch {
            val updated = current.copy(
                donationHistoryCount = current.donationHistoryCount + 1,
                lastDonationDate = date,
                isAvailable = false // Usually unavailable for 56 days after donation
            )
            repository.updateDonor(updated)
            _currentUserProfile.value = updated
            addLog("Logged donation on $date. Keep up the hero work!")
        }
    }

    // 2. Create recipient request (Optionally triggers simulated SMS alerts if isSos is true)
    fun createBloodRequest(
        patientName: String,
        bloodGroupRequired: String,
        unitsRequired: Int,
        hospitalName: String,
        urgencyLevel: String,
        contactNumber: String,
        medicalReportPath: String? = null,
        isEmergencySos: Boolean = false,
        radiusKm: Int = 10
    ) {
        viewModelScope.launch {
            val newRequest = BloodRequest(
                patientName = patientName,
                bloodGroupRequired = bloodGroupRequired,
                unitsRequired = unitsRequired,
                hospitalName = hospitalName,
                urgencyLevel = urgencyLevel,
                contactNumber = contactNumber,
                medicalReportPath = medicalReportPath,
                isEmergencySos = isEmergencySos,
                sosRadiusKm = radiusKm,
                status = "Pending"
            )

            val id = repository.insertRequest(newRequest)
            addLog("Request created for patient $patientName. Urgency: $urgencyLevel.")

            if (isEmergencySos) {
                // Initialize default SOS response tracker
                val tracking = RequestTracking(
                    requestId = id,
                    donorsContacted = 0,
                    donorsAccepted = 0,
                    donorsEnRoute = 0,
                    bloodCollectedUnits = 0
                )
                repository.insertTracking(tracking)
                _trackedRequestId.value = id

                // Direct SOS trigger
                triggerSosAlertsAndSimulation(id, bloodGroupRequired, radiusKm, unitsRequired)
            }
        }
    }

    // 3. Trigger Emergency SOS and simulate live tracking + SMS/push notifications
    fun triggerSosAlertsAndSimulation(requestId: Long, bloodGroup: String, radiusKm: Int, unitsRequired: Int) {
        // Cancel existing simulation for this requestId if any
        simulationJobs[requestId]?.cancel()

        addLog("🚨 ONE-CLICK SOS SOS TRIGGERED FOR REQUEST ID: #$requestId 🚨")
        addLog("📲 [PUSH NOTIFICATION] Alerting all $bloodGroup donors within ${radiusKm}km radius...")
        addLog("💬 [SMS GATEWAY API] Dispatched high-priority SMS containing emergency donation links.")
        addLog("🟢 [WHATSAPP SHARING API] Preparing customized sharing card for status update.")

        val job = viewModelScope.launch {
            var contacted = 5
            var accepted = 0
            var enRoute = 0
            var collected = 0

            // Start loop to simulate volunteer response live!
            while (collected < unitsRequired && contacted < 150) {
                delay(2500) // update dashboard every 2.5 seconds
                contacted += Random.nextInt(5, 15)
                
                // Acceptance logic: some percentage of contacted donors accept
                if (Random.nextDouble() < 0.60 && accepted < unitsRequired + 2) {
                    accepted += 1
                    addLog("❤️ Volunteer O- donor accepted SOS request #$requestId and is preparing!")
                }

                // En-route logic
                if (accepted > enRoute && Random.nextDouble() < 0.45) {
                    enRoute += 1
                    addLog("🚗 Registered BloodHero donor is now en route to hospital.")
                }

                // Collected logic
                if (enRoute > collected && Random.nextDouble() < 0.35) {
                    collected += 1
                    addLog("🩸 1 Unit of $bloodGroup Blood collected successfully and logged.")
                }

                // Update database tracking state
                val updatedTracking = RequestTracking(
                    requestId = requestId,
                    donorsContacted = contacted,
                    donorsAccepted = accepted,
                    donorsEnRoute = enRoute,
                    bloodCollectedUnits = collected,
                    isCompleted = collected >= unitsRequired
                )
                repository.insertTracking(updatedTracking)

                if (collected >= unitsRequired) {
                    addLog("🎯 SOS Request #$requestId is fully fulfilled! $collected/$unitsRequired units collected.")
                    // Update Request status to Completed
                    val req = repository.getRequestById(requestId)
                    if (req != null) {
                        repository.updateRequest(req.copy(status = "Completed"))
                    }
                    break
                }
            }
        }
        simulationJobs[requestId] = job
    }

    // 4. Force cancellation / fulfill of a request
    fun updateRequestStatusInDb(requestId: Long, status: String) {
        viewModelScope.launch {
            val req = repository.getRequestById(requestId)
            if (req != null) {
                repository.updateRequest(req.copy(status = status))
                addLog("Request for ${req.patientName} status updated to: $status.")
                if (status == "Completed") {
                    simulationJobs[requestId]?.cancel()
                    // Set tracking complete too
                    val tracking = RequestTracking(
                        requestId = requestId,
                        isCompleted = true
                    )
                    repository.insertTracking(tracking)
                }
            }
        }
    }

    // Admin commands: Manage inventory / and add banks/hospitals
    fun manageInventory(bankId: Long, bloodGroup: String, changeAmount: Int) {
        viewModelScope.launch {
            val list = allBloodBanks.value
            val target = list.find { it.id == bankId } ?: return@launch
            val updated = when (bloodGroup) {
                "A+" -> target.copy(aPositiveUnits = (target.aPositiveUnits + changeAmount).coerceAtLeast(0))
                "A-" -> target.copy(aNegativeUnits = (target.aNegativeUnits + changeAmount).coerceAtLeast(0))
                "B+" -> target.copy(bPositiveUnits = (target.bPositiveUnits + changeAmount).coerceAtLeast(0))
                "B-" -> target.copy(bNegativeUnits = (target.bNegativeUnits + changeAmount).coerceAtLeast(0))
                "AB+" -> target.copy(abPositiveUnits = (target.abPositiveUnits + changeAmount).coerceAtLeast(0))
                "AB-" -> target.copy(abNegativeUnits = (target.abNegativeUnits + changeAmount).coerceAtLeast(0))
                "O+" -> target.copy(oPositiveUnits = (target.oPositiveUnits + changeAmount).coerceAtLeast(0))
                "O-" -> target.copy(oNegativeUnits = (target.oNegativeUnits + changeAmount).coerceAtLeast(0))
                else -> target
            }
            repository.updateBloodBank(updated)
            addLog("Inventory updated for ${target.name}: $bloodGroup changed by $changeAmount units.")
        }
    }

    fun addNewBloodBank(
        name: String,
        type: String,
        city: String,
        address: String,
        contact: String,
        latitude: Double,
        longitude: Double
    ) {
        viewModelScope.launch {
            val bank = BloodBank(
                name = name,
                type = type,
                city = city,
                address = address,
                contact = contact,
                latitude = latitude,
                longitude = longitude
            )
            repository.insertBloodBank(bank)
            addLog("Added new facility: $name ($type)")
        }
    }

    fun deleteDonorAccount(donor: Donor) {
        viewModelScope.launch {
            repository.deleteDonor(donor)
            if (_currentUserProfile.value?.id == donor.id) {
                _currentUserProfile.value = null
            }
            addLog("Donor profile for ${donor.name} has been deleted.")
        }
    }

    fun deleteBloodRequest(request: BloodRequest) {
        viewModelScope.launch {
            repository.deleteRequest(request)
            simulationJobs[request.id]?.cancel()
            addLog("Request for ${request.patientName} was deleted.")
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJobs.values.forEach { it.cancel() }
    }

    // Helper formatting function
    private fun Long.toTimeString(): String {
        val date = java.util.Date(this)
        val format = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        return format.format(date)
    }
}
