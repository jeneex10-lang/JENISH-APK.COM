package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HospitalDao {
    @Query("SELECT * FROM hospital_beds ORDER BY id ASC")
    fun observeAllBeds(): Flow<List<HospitalBedEntity>>

    @Query("SELECT COUNT(*) FROM hospital_beds")
    suspend fun getBedCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeds(beds: List<HospitalBedEntity>)

    @Update
    suspend fun updateBed(bed: HospitalBedEntity)

    @Query("SELECT * FROM hospital_beds WHERE wardName = :ward AND status = 'AVAILABLE' ORDER BY id ASC LIMIT 1")
    suspend fun findFirstAvailableBedInWard(ward: String): HospitalBedEntity?

    @Query("SELECT * FROM hospital_beds WHERE status = 'AVAILABLE' ORDER BY id ASC LIMIT 1")
    suspend fun findAnyAvailableBed(): HospitalBedEntity?

    @Query(
        """
        SELECT * FROM opd_tokens
        ORDER BY
            CASE status
                WHEN 'IN_CONSULTATION' THEN 0
                WHEN 'WAITING' THEN 1
                ELSE 2
            END,
            CASE priority
                WHEN 'EMERGENCY' THEN 0
                WHEN 'SENIOR' THEN 1
                ELSE 2
            END,
            createdAt ASC
        """
    )
    fun observeAllOpdTokens(): Flow<List<OpdTokenEntity>>

    @Query("SELECT COUNT(*) FROM opd_tokens")
    suspend fun getOpdTokenCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpdToken(token: OpdTokenEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpdTokens(tokens: List<OpdTokenEntity>)

    @Update
    suspend fun updateOpdToken(token: OpdTokenEntity)

    @Query("SELECT * FROM blood_inventory ORDER BY bloodGroup ASC")
    fun observeBloodInventory(): Flow<List<BloodUnitEntity>>

    @Query("SELECT COUNT(*) FROM blood_inventory")
    suspend fun getBloodInventoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodUnits(units: List<BloodUnitEntity>)

    @Update
    suspend fun updateBloodUnit(unit: BloodUnitEntity)

    @Query("SELECT * FROM triage_records ORDER BY recordedAt DESC LIMIT 20")
    fun observeRecentTriageRecords(): Flow<List<TriageRecordEntity>>

    @Query("SELECT COUNT(*) FROM triage_records")
    suspend fun getTriageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTriageRecord(record: TriageRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTriageRecords(records: List<TriageRecordEntity>)
}
