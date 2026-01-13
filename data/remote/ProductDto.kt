package com.example.smartpantry.data.remote

import com.google.gson.annotations.SerializedName

data class OpenFoodFactsResponse(
    @SerializedName("product")
    val product: ProductDto?,
    @SerializedName("status")
    val status: Int
)

data class ProductDto(
    @SerializedName("product_name")
    val productName: String?,
    
    @SerializedName("brands")
    val brands: String?,
    
    @SerializedName("image_url")
    val imageUrl: String?,

    @SerializedName("categories")
    val categories: String?,

    @SerializedName("quantity")
    val productQuantity: String?
)