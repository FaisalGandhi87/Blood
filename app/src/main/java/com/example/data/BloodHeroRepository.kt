package com.example.data

import kotlinx.coroutines.flow.Flow

class BloodHeroRepository(
    private val donorDao: DonorDao,
    private val bloodRequestDao: BloodRequestDao,
    private val bloodBankDao: BloodBankDao
) {
    val allDonors: Flow<List<Donor>> = donorDao.getAllDonors()

    fun searchDonors(bloodGroup: String, city: String): Flow<List<Donor>> {
        return donorDao.searchDonors(bloodGroup, city)
    }

    suspend fun insertDonor(donor: Donor): Long {
        return donorDao.insertDonor(donor)
    }

    suspend fun updateDonor(donor: Donor) {
        donorDao.updateDonor(donor)
    }

    suspend fun deleteDonor(donor: Donor) {
        donorDao.deleteDonor(donor)
    }

    val allRequests: Flow<List<BloodRequest>> = bloodRequestDao.getAllRequests()

    suspend fun insertRequest(request: BloodRequest): Long {
        return bloodRequestDao.insertRequest(request)
    }

    suspend fun getRequestById(id: Long): BloodRequest? {
        return bloodRequestDao.getRequestById(id)
    }

    suspend fun updateRequest(request: BloodRequest) {
        bloodRequestDao.updateRequest(request)
    }

    suspend fun deleteRequest(request: BloodRequest) {
        bloodRequestDao.deleteRequest(request)
    }

    fun getTrackingForRequest(requestId: Long): Flow<RequestTracking?> {
        return bloodRequestDao.getTrackingForRequest(requestId)
    }

    suspend fun insertTracking(tracking: RequestTracking) {
        bloodRequestDao.insertTracking(tracking)
    }

    suspend fun updateTracking(tracking: RequestTracking) {
        bloodRequestDao.updateTracking(tracking)
    }

    val allBloodBanks: Flow<List<BloodBank>> = bloodBankDao.getAllBloodBanks()

    suspend fun insertBloodBank(bank: BloodBank): Long {
        return bloodBankDao.insertBloodBank(bank)
    }

    suspend fun updateBloodBank(bank: BloodBank) {
        bloodBankDao.updateBloodBank(bank)
    }

    suspend fun deleteBloodBank(bank: BloodBank) {
        bloodBankDao.deleteBloodBank(bank)
    }
}
