package com.example.proyectojulio.incidents.services

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyectojulio.incidents.entities.IncidentLocalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {

    @Query("SELECT * FROM incidents ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<IncidentLocalEntity>>

    @Query("SELECT * FROM incidents WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<IncidentLocalEntity?>

    @Query("SELECT * FROM incidents WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): IncidentLocalEntity?

    @Query("SELECT COUNT(*) FROM incidents")
    suspend fun countAll(): Int

    @Query("SELECT * FROM incidents WHERE pendingSync = 1")
    suspend fun getPendingSync(): List<IncidentLocalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(incident: IncidentLocalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(incidents: List<IncidentLocalEntity>)

    @Query("UPDATE incidents SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE incidents SET upvotes = upvotes + 1 WHERE id = :id")
    suspend fun incrementUpvote(id: String)

    @Query("DELETE FROM incidents WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM incidents WHERE pendingSync = 0")
    suspend fun clearSynced()
}
