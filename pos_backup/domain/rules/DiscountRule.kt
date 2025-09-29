package com.revest.pos.domain.rules

object DiscountRule {
    const val DISCOUNT_THRESHOLD = 50.0
    const val DISCOUNT_RATE = 0.05 // 5% discount

    fun calculateDiscount(subtotal: Double): Double {
        return if (subtotal >= DISCOUNT_THRESHOLD) {
            subtotal * DISCOUNT_RATE
        } else {
            0.0
        }
    }

    fun isEligibleForDiscount(subtotal: Double): Boolean {
        return subtotal >= DISCOUNT_THRESHOLD
    }

    fun getDiscountAmount(subtotal: Double): Double {
        return calculateDiscount(subtotal)
    }

    fun getDiscountPercentage(): Double = DISCOUNT_RATE * 100
}