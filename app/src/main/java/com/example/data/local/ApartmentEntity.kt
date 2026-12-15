package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apartments")
data class ApartmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val city: String,
    val district: String,
    val address: String,
    val pricePerMonthRub: Int,
    val depositRub: Int,
    val rooms: Int, // 0 = Студия, 1, 2, 3+
    val areaSqm: Double,
    val floor: Int,
    val totalFloors: Int,
    val description: String,
    val ownerName: String,
    val ownerPhone: String,
    val imageKey: String, // "loft", "studio", "family", "penthouse", or "content://..." URI
    val hasWifi: Boolean = true,
    val petsAllowed: Boolean = false,
    val hasParking: Boolean = false,
    val hasBalcony: Boolean = true,
    val hasAc: Boolean = false,
    val isFavorite: Boolean = false,
    val isUserListing: Boolean = false,
    val rating: Double = 4.8,
    val createdAt: Long = System.currentTimeMillis()
)
