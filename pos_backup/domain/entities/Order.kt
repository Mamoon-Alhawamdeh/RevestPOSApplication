package com.revest.pos.domain.entities

import com.benasher44.uuid.uuid4
import kotlinx.serialization.Serializable

@Serializable
enum class OrderStatus {
    PENDING,
    SYNCED,
    FAILED
}

@Serializable
data class OrderItem(
    val id: String,
    val productId: String,
    val productName: String,
    val price: Double,
    val quantity: Int,
    val isTaxable: Boolean
) {
    companion object {
        fun fromCartItem(cartItem: CartItem): OrderItem {
            return OrderItem(
                id = uuid4().toString(),
                productId = cartItem.product.id,
                productName = cartItem.product.name,
                price = cartItem.product.price,
                quantity = cartItem.quantity,
                isTaxable = cartItem.product.isTaxable
            )
        }
    }

    fun getSubtotal(): Double = price * quantity

    fun getTax(taxRate: Double): Double = if (isTaxable) price * taxRate * quantity else 0.0
}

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
) {
    companion object {
        fun create(
            items: List<OrderItem>,
            subtotal: Double,
            tax: Double,
            discount: Double,
            total: Double,
            createdAt: Long = System.currentTimeMillis()
        ): Order {
            require(items.isNotEmpty()) { "Order must have at least one item" }
            require(subtotal >= 0) { "Subtotal cannot be negative" }
            require(tax >= 0) { "Tax cannot be negative" }
            require(discount >= 0) { "Discount cannot be negative" }
            require(total >= 0) { "Total cannot be negative" }

            return Order(
                id = uuid4().toString(),
                items = items,
                subtotal = subtotal,
                tax = tax,
                discount = discount,
                total = total,
                status = OrderStatus.PENDING,
                createdAt = createdAt,
                syncedAt = null
            )
        }
    }

    fun isPending(): Boolean = status == OrderStatus.PENDING

    fun isSynced(): Boolean = status == OrderStatus.SYNCED

    fun markAsSynced(syncedAt: Long = System.currentTimeMillis()): Order {
        return copy(status = OrderStatus.SYNCED, syncedAt = syncedAt)
    }

    fun markAsFailed(): Order {
        return copy(status = OrderStatus.FAILED)
    }

    fun getTotalItems(): Int = items.sumOf { it.quantity }
}