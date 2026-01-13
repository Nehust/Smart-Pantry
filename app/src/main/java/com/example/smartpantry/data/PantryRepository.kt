package com.example.smartpantry.data

import com.example.smartpantry.data.local.PantryDao
import com.example.smartpantry.data.local.PantryItem
import com.example.smartpantry.data.remote.ProductInfo
import com.example.smartpantry.data.remote.ProductMapper
import com.example.smartpantry.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PantryRepository(private val pantryDao: PantryDao) {

    // --- Local Operations (Room) ---

    val allItems: Flow<List<PantryItem>> = pantryDao.getAllSortedByExpiry()

    fun getExpiringItems(maxExpiryMillis: Long): Flow<List<PantryItem>> {
        return pantryDao.getExpiringSoon(maxExpiryMillis)
    }
    
    fun searchItems(query: String): Flow<List<PantryItem>> {
        return pantryDao.searchByName(query)
    }

    suspend fun insertItem(item: PantryItem) {
        withContext(Dispatchers.IO) {
            pantryDao.insertItem(item)
        }
    }

    suspend fun updateItem(item: PantryItem) {
        withContext(Dispatchers.IO) {
            pantryDao.updateItem(item)
        }
    }

    suspend fun deleteItem(item: PantryItem) {
        withContext(Dispatchers.IO) {
            pantryDao.deleteItem(item)
        }
    }

    suspend fun getItemByBarcode(barcode: String): PantryItem? {
        return withContext(Dispatchers.IO) {
            pantryDao.getItemByBarcode(barcode)
        }
    }

    // --- Remote Operations (Retrofit) ---

    suspend fun lookupProduct(barcode: String): Result<ProductInfo> {
        return withContext(Dispatchers.IO) {
            try {
                val response = RetrofitClient.api.getProductByBarcode(barcode)
                if (response.isSuccessful) {
                    val productInfo = ProductMapper.mapDtoToModel(response.body())
                    if (productInfo != null) {
                        Result.success(productInfo)
                    } else {
                        Result.failure(Exception("Sản phẩm không tìm thấy hoặc thiếu tên"))
                    }
                } else {
                    Result.failure(Exception("Lỗi máy chủ: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}