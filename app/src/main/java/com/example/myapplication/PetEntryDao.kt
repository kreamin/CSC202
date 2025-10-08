package com.example.myapplication

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface PetEntryDao {
    @Query("SELECT * FROM pet_entries ORDER BY date DESC")
    suspend fun getAll(): List<PetEntry>

    @Insert
    suspend fun insert(entry: PetEntry)

    @Delete
    suspend fun delete(entry: PetEntry)

    @Update
    suspend fun update(entry: PetEntry)

    @Query("SELECT * FROM pet_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PetEntry?

    @Query("DELETE FROM pet_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}