package com.example.smartpantry.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartpantry.data.PantryRepository
import com.example.smartpantry.data.local.PantryItem
import com.example.smartpantry.data.remote.ProductInfo
import com.example.smartpantry.utils.UiState
import kotlinx.coroutines.launch

class AddScanViewModel(private val repository: PantryRepository) : ViewModel() {

    val currentBarcode = MutableLiveData<String>()

    private val _lookupState = MutableLiveData<UiState<ProductInfo>>(UiState.Idle)
    val lookupState: MutableLiveData<UiState<ProductInfo>> = _lookupState
    
    private val _saveState = MutableLiveData<UiState<Boolean>>()
    val saveState: MutableLiveData<UiState<Boolean>> = _saveState

    fun setBarcode(barcode: String) {
        currentBarcode.value = barcode
        lookupBarcode(barcode)
    }

    private fun lookupBarcode(barcode: String) {
        viewModelScope.launch {
            _lookupState.value = UiState.Loading
            
            val result = repository.lookupProduct(barcode)
            result.onSuccess { productInfo ->
                _lookupState.value = UiState.Success(productInfo)
            }.onFailure { exception ->
                _lookupState.value = UiState.Error(exception.message ?: "Unknown error")
            }
        }
    }

    fun saveItem(
        nameFromInput: String,
        quantity: Int,
        expiryDate: Long,
        note: String?
    ) {
        val barcode = currentBarcode.value ?: return
        
        val productInfo = if (_lookupState.value is UiState.Success) {
            (_lookupState.value as UiState.Success<ProductInfo>).data
        } else {
            null
        }

        viewModelScope.launch {
            try {
                val item = PantryItem(
                    barcode = barcode,
                    name = nameFromInput,
                    imageUrl = productInfo?.imageUrl,
                    brand = productInfo?.brand,
                    quantity = quantity,
                    expiryDate = expiryDate,
                    note = note,
                    categories = productInfo?.categories,
                    productQuantity = productInfo?.productQuantity,
                    nutriScore = productInfo?.nutriScore,
                    ingredients = productInfo?.ingredients,
                    calories = null // Tạm thời không lưu calories
                )
                repository.insertItem(item)
                _saveState.value = UiState.Success(true)
            } catch (e: Exception) {
                _saveState.value = UiState.Error("Lỗi khi lưu: ${e.message}")
            }
        }
    }
    
    fun resetState() {
        currentBarcode.value = ""
        _lookupState.value = UiState.Idle
    }
}