package com.example.smartpantry.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.smartpantry.data.PantryRepository
import com.example.smartpantry.data.local.PantryItem
import com.example.smartpantry.utils.TimeUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest

@OptIn(ExperimentalCoroutinesApi::class)
class PantryListViewModel(private val repository: PantryRepository) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    val pantryItems: LiveData<List<PantryItem>> = searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            repository.allItems
        } else {
            repository.searchItems(query)
        }
    }.asLiveData()

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    private val expiringDays = MutableStateFlow(7)

    val expiringItems: LiveData<List<PantryItem>> = expiringDays.flatMapLatest { days ->
        val maxExpiryMillis = TimeUtils.getFutureDate(days)
        repository.getExpiringItems(maxExpiryMillis)
    }.asLiveData()

    fun loadExpiringItemsByDays(days: Int) {
        expiringDays.value = days
    }
}