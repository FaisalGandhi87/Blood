package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DonorDao {
    @Query("SELECT * FROM donors ORDER BY id DESC")
    fun getAllDonors(): Flow<List<Donor>>

    @Query("""
        SELECT * FROM donors 
        WHERE (:bloodGroup = 'All' OR bloodGroup = :bloodGroup) 
          AND (:city = 'All' OR city LIKE '%' || :city || '%')
    """)
    fun searchDonors(bloodGroup: String, city: String): Flow<List<Donor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonor(donor: Donor): Long

    @Update
    suspend fun updateDonor(donor: Donor)

    @Delete
    suspend fun deleteDonor(donor: Donor)

    @Query("SELECT * FROM donors WHERE id = :id")
    suspend fun getDonorById(id: Long): Donor?
}

@Dao
interface BloodRequestDao {
    @Query("SELECT * FROM blood_requests ORDER BY timestamp DESC")
    fun getAllRequests(): Flow<List<BloodRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: BloodRequest): Long

    @Update
    suspend fun updateRequest(request: BloodRequest)

    @Delete
    suspend fun deleteRequest(request: BloodRequest)

    @Query("SELECT * FROM blood_requests WHERE id = :id")
    suspend fun getRequestById(id: Long): BloodRequest?

    @Query("SELECT * FROM request_tracking WHERE requestId = :requestId")
    fun getTrackingForRequest(requestId: Long): Flow<RequestTracking?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracking(tracking: RequestTracking)

    @Update
    suspend fun updateTracking(tracking: RequestTracking)
}

@Dao
interface BloodBankDao {
    @Query("SELECT * FROM blood_banks ORDER BY name ASC")
    fun getAllBloodBanks(): Flow<List<BloodBank>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodBank(bank: BloodBank): Long

    @Update
    suspend fun updateBloodBank(bank: BloodBank)

    @Delete
    suspend fun deleteBloodBank(bank: BloodBank)
}
