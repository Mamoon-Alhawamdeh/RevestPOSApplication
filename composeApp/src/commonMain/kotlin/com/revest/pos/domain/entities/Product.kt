package com.revest.pos.domain.entities

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val isTaxable: Boolean,
    val stock: Int
)