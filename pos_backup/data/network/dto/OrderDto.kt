package com.revest.pos.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class OrderDto(
    val id: String,
    val items: List<OrderItemDto>,
    val subtotal: Double,
    val tax: Double,
    val discount: Double,
    val total: Double,
    val createdAt: Long
)

@Serializable
data class OrderItemDto(
    val id: String,
    val productId: String,
    val productName: String,
    val price: Double,
    val quantity: Int,
    val isTaxable: Boolean
)

@Serializable
data class SyncResponse(
    val success: Boolean,
    val message: String
)