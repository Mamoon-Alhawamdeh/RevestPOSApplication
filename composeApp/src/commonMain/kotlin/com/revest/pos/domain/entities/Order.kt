package com.revest.pos.domain.entities

import kotlinx.serialization.Serializable

@Serializable
data class Order(
    val id: String,
    val items: List<OrderItem>,
    val subtotal: Double,
    val tax: Double,
    val discount: Double,
    val total: Double,
    val status: OrderStatus,
    val createdAt: Long,
    val syncedAt: Long?
)

@Serializable
data class OrderItem(
    val id: String,
    val productId: String,
    val productName: String,
    val price: Double,
    val quantity: Int,
    val isTaxable: Boolean
)

@Serializable
enum class OrderStatus {
    PENDING, SYNCED, FAILED
}