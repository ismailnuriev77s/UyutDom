package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ViewingDao {
    @Query("SELECT * FROM viewing_requests ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ViewingRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(request: ViewingRequestEntity): Long

    @Query("UPDATE viewing_requests SET reminderEnabled = :enabled WHERE id = :id")
    suspend fun updateReminder(id: Long, enabled: Boolean)

    @Query("DELETE FROM viewing_requests WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM viewing_requests WHERE apartmentId = :apartmentId")
    suspend fun deleteByApartmentId(apartmentId: Long)
}
