package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ApartmentDao {
    @Query("SELECT * FROM apartments ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ApartmentEntity>>

    @Query("SELECT * FROM apartments WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<ApartmentEntity>>

    @Query("SELECT * FROM apartments WHERE isUserListing = 1 ORDER BY createdAt DESC")
    fun observeUserListings(): Flow<List<ApartmentEntity>>

    @Query("SELECT * FROM apartments WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ApartmentEntity?>

    @Query("SELECT * FROM apartments WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ApartmentEntity?

    @Query("SELECT COUNT(*) FROM apartments")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(apartment: ApartmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(apartments: List<ApartmentEntity>)

    @Update
    suspend fun update(apartment: ApartmentEntity)

    @Query("UPDATE apartments SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE apartments SET isFavorite = CASE WHEN isFavorite = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleFavorite(id: Long)

    @Query("DELETE FROM apartments WHERE id = :id")
    suspend fun deleteById(id: Long)
}
