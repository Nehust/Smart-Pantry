package com.example.smartpantry

import android.app.Application
import com.example.smartpantry.data.PantryRepository
import com.example.smartpantry.data.local.SmartPantryDatabase

class PantryApplication : Application() {

    // Sử dụng lazy để database và repository chỉ được khởi tạo khi cần đến.
    private val database by lazy { SmartPantryDatabase.getDatabase(this) }
    val repository by lazy { PantryRepository(database.pantryDao()) }

}