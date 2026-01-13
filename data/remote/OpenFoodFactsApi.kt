package com.example.smartpantry.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface OpenFoodFactsApi {
    // Thêm categories và quantity vào danh sách fields
    @GET("api/v2/product/{barcode}.json?fields=product_name,brands,image_url,categories,quantity")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String
    ): Response<OpenFoodFactsResponse>
}