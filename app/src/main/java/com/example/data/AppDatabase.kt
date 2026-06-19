package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Donor::class, BloodRequest::class, RequestTracking::class, BloodBank::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun donorDao(): DonorDao
    abstract fun bloodRequestDao(): BloodRequestDao
    abstract fun bloodBankDao(): BloodBankDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "blood_hero_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        private suspend fun populateInitialData(db: AppDatabase) {
            val donorDao = db.donorDao()
            val bloodBankDao = db.bloodBankDao()
            val requestDao = db.bloodRequestDao()

            // Insert initial default Donors
            val initialDonors = listOf(
                Donor(
                    name = "John Doe",
                    mobile = "+1 555-0192",
                    email = "john@example.com",
                    bloodGroup = "O+",
                    city = "San Francisco",
                    locationGps = "37.7749,-122.4194",
                    lastDonationDate = "2026-03-10",
                    isAvailable = true,
                    isPlasmaDonor = true,
                    donationHistoryCount = 5
                ),
                Donor(
                    name = "Sarah Jenkins",
                    mobile = "+1 555-0143",
                    email = "sarah.j@example.com",
                    bloodGroup = "A-",
                    city = "San Francisco",
                    locationGps = "37.7694,-122.4862",
                    lastDonationDate = "2026-05-15",
                    isAvailable = true,
                    isPlateletDonor = true,
                    donationHistoryCount = 3
                ),
                Donor(
                    name = "Michael Chang",
                    mobile = "+1 555-0177",
                    email = "m.chang@example.com",
                    bloodGroup = "B+",
                    city = "Oakland",
                    locationGps = "37.8044,-122.2711",
                    lastDonationDate = "2025-11-20",
                    isAvailable = true,
                    isThalassemiaSupport = true,
                    donationHistoryCount = 12
                ),
                Donor(
                    name = "Emma Watson",
                    mobile = "+1 555-0188",
                    email = "emma@example.com",
                    bloodGroup = "AB-",
                    city = "San Jose",
                    locationGps = "37.3382,-121.8863",
                    lastDonationDate = "None",
                    isAvailable = true,
                    donationHistoryCount = 0
                ),
                Donor(
                    name = "Carlos Ramirez",
                    mobile = "+1 555-0125",
                    email = "carlos@example.com",
                    bloodGroup = "O-",
                    city = "San Francisco",
                    locationGps = "37.7501,-122.4332",
                    lastDonationDate = "2026-04-01",
                    isAvailable = false, // Not available currently
                    donationHistoryCount = 7
                )
            )
            for (donor in initialDonors) {
                donorDao.insertDonor(donor)
            }

            // Insert initial default Blood Banks / Donation Centers
            val initialBanks = listOf(
                BloodBank(
                    name = "Bay Area Central Blood Bank",
                    type = "Blood Bank",
                    city = "San Francisco",
                    address = "270 Masonic Ave, San Francisco, CA",
                    contact = "+1 415-555-0111",
                    latitude = 37.7785,
                    longitude = -122.4468,
                    aPositiveUnits = 25,
                    aNegativeUnits = 8,
                    bPositiveUnits = 18,
                    bNegativeUnits = 5,
                    abPositiveUnits = 10,
                    abNegativeUnits = 3,
                    oPositiveUnits = 45,
                    oNegativeUnits = 14
                ),
                BloodBank(
                    name = "St. Mary's Medical Center Center",
                    type = "Hospital",
                    city = "San Francisco",
                    address = "450 Stanyan St, San Francisco, CA",
                    contact = "+1 415-555-0222",
                    latitude = 37.7725,
                    longitude = -122.4534,
                    aPositiveUnits = 12,
                    aNegativeUnits = 3,
                    bPositiveUnits = 8,
                    bNegativeUnits = 2,
                    abPositiveUnits = 5,
                    abNegativeUnits = 1,
                    oPositiveUnits = 15,
                    oNegativeUnits = 5
                ),
                BloodBank(
                    name = "Red Cross Donation Hub",
                    type = "Donation Center",
                    city = "Oakland",
                    address = "3901 Broadway, Oakland, CA",
                    contact = "+1 510-555-0333",
                    latitude = 37.8248,
                    longitude = -122.2536,
                    aPositiveUnits = 30,
                    aNegativeUnits = 10,
                    bPositiveUnits = 20,
                    bNegativeUnits = 6,
                    abPositiveUnits = 12,
                    abNegativeUnits = 4,
                    oPositiveUnits = 50,
                    oNegativeUnits = 18
                )
            )
            for (bank in initialBanks) {
                bloodBankDao.insertBloodBank(bank)
            }

            // Insert a default pending Emergency Request & Tracking to populate dashboard
            val defaultRequest = BloodRequest(
                patientName = "Alex Harrison",
                bloodGroupRequired = "O-",
                unitsRequired = 4,
                hospitalName = "UCSF Medical Center",
                urgencyLevel = "Critical (1 hour)",
                contactNumber = "+1 555-1234",
                isEmergencySos = true,
                sosRadiusKm = 10,
                status = "Pending",
                timestamp = System.currentTimeMillis() - 15 * 60 * 1000 // 15 mins ago
            )
            val reqId = requestDao.insertRequest(defaultRequest)
            
            // Default track
            requestDao.insertTracking(
                RequestTracking(
                    requestId = reqId,
                    donorsContacted = 43,
                    donorsAccepted = 2,
                    donorsEnRoute = 1,
                    bloodCollectedUnits = 1,
                    isCompleted = false
                )
            )
        }
    }
}
