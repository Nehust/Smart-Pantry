package com.example.smartpantry.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartpantry.data.PantryRepository
import com.example.smartpantry.data.local.PantryItem
import kotlinx.coroutines.launch

class ItemDetailViewModel(private val repository: PantryRepository) : ViewModel() {

    private val _item = MutableLiveData<PantryItem?>()
    val item: LiveData<PantryItem?> = _item

    // Load item by Barcode (Tạm thời dùng barcode vì DAO chưa có getById)
    fun loadItemByBarcode(barcode: String) {
         viewModelScope.launch {
             val foundItem = repository.getItemByBarcode(barcode)
             _item.value = foundItem
         }
    }
    
    // Nếu dùng SafeArgs truyền item, gọi hàm này để set value ban đầu
    fun setItem(pantryItem: PantryItem) {
        _item.value = pantryItem
    }
    
    fun deleteItem(item: PantryItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun updateQuantity(item: PantryItem, newQuantity: Int) {
        viewModelScope.launch {
            if (newQuantity <= 0) {
                repository.deleteItem(item)
            } else {
                val updatedItem = item.copy(quantity = newQuantity)
                repository.updateItem(updatedItem)
                _item.value = updatedItem
            }
        }
    }
}