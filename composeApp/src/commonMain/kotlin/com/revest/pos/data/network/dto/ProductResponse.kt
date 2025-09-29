package com.revest.pos.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProductListResponse(
    val products: List<ProductDto>
)

@Serializable
data class ProductDto(
    val id: String,
    val name: String,
    val price: Double,
    val isTaxable: Boolean,
    val stock: Int
)

@Serializable
data class SyncResponse(
    val success: Boolean,
    val message: String
)