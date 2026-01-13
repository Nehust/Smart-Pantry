package com.example.smartpantry.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smartpantry.data.PantryRepository

class PantryViewModelFactory(private val repository: PantryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PantryListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PantryListViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(AddScanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddScanViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(ItemDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ItemDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}