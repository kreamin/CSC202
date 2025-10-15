package com.example.myapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pet_entries")
data class PetEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val address: String,
    val date: String,
    val species: String,
    val breed: String,
    val colourMarkings: String,
    val status: String,
    val GPSLocation: String,
    val imageUri: String?
)