package com.example.smartpantry.data.remote

data class ProductInfo(
    val name: String,
    val brand: String?,
    val imageUrl: String?,
    val categories: String?,
    val productQuantity: String?,
    val nutriScore: String?,
    val ingredients: String?,
    val calories: Int? // Giữ lại nhưng sẽ luôn là null
)

object ProductMapper {
    fun mapDtoToModel(response: OpenFoodFactsResponse?): ProductInfo? {
        if (response == null || response.status != 1 || response.product == null) {
            return null
        }
        
        val dto = response.product
        if (dto.productName.isNullOrBlank()) {
            return null
        }

        return ProductInfo(
            name = dto.productName,
            brand = dto.brands,
            imageUrl = dto.imageUrl,
            categories = dto.categories,
            productQuantity = dto.productQuantity,
            nutriScore = dto.nutriScore?.uppercase(),
            ingredients = dto.ingredients,
            calories = null // Luôn set là null
        )
    }
}