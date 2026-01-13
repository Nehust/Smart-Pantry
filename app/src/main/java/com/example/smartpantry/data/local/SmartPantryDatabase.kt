package com.example.smartpantry.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Version 3
@Database(entities = [PantryItem::class], version = 3, exportSchema = true)
abstract class SmartPantryDatabase : RoomDatabase() {

    abstract fun pantryDao(): PantryDao

    companion object {
        @Volatile
        private var INSTANCE: SmartPantryDatabase? = null

        fun getDatabase(context: Context): SmartPantryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmartPantryDatabase::class.java,
                    "smart_pantry_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}