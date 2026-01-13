package com.example.smartpantry.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface OpenFoodFactsApi {
    // Tạm thời bỏ "nutriments" để debug
    @GET("api/v2/product/{barcode}.json?fields=product_name,brands,image_url,categories,quantity,nutriscore_grade,ingredients_text")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String
    ): Response<OpenFoodFactsResponse>
}