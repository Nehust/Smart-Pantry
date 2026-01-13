package com.example.smartpantry.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: PantryItem)

    @Update
    suspend fun updateItem(item: PantryItem)

    @Delete
    suspend fun deleteItem(item: PantryItem)

    @Query("SELECT * FROM pantry_items ORDER BY expiryDate ASC")
    fun getAllSortedByExpiry(): Flow<List<PantryItem>>

    @Query("SELECT * FROM pantry_items WHERE name LIKE '%' || :query || '%' ORDER BY expiryDate ASC")
    fun searchByName(query: String): Flow<List<PantryItem>>

    @Query("SELECT * FROM pantry_items WHERE expiryDate <= :maxExpiryMillis ORDER BY expiryDate ASC")
    fun getExpiringSoon(maxExpiryMillis: Long): Flow<List<PantryItem>>

    @Query("SELECT * FROM pantry_items WHERE barcode = :barcode LIMIT 1")
    suspend fun getItemByBarcode(barcode: String): PantryItem?
}