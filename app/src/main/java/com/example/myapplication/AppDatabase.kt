package com.example.myapplication

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Room
import android.content.Context // Added import for Context

@Database(entities = [PetEntry::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun petEntryDao(): PetEntryDao
}

object DatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "petpatrol-db"
            ).fallbackToDestructiveMigration().build()
            INSTANCE = instance
            instance
        }
    }
}