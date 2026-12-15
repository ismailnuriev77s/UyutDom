package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "viewing_requests")
data class ViewingRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val apartmentId: Long,
    val apartmentTitle: String,
    val apartmentAddress: String,
    val visitorName: String,
    val visitorPhone: String,
    val preferredDate: String,
    val preferredTime: String,
    val comment: String,
    val reminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
