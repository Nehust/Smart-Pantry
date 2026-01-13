package com.example.smartpantry.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pantry_items",
    indices = [Index(value = ["barcode"], unique = false)]
)
data class PantryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val barcode: String,
    val name: String,
    val imageUrl: String?,
    val brand: String?,
    val quantity: Int,
    val expiryDate: Long,
    val note: String?,
    val createdAt: Long = System.currentTimeMillis(),

    val categories: String?,
    val productQuantity: String?,

    // New nutrition fields
    val nutriScore: String?,
    val ingredients: String?,
    val calories: Int? // kcal per 100g
)