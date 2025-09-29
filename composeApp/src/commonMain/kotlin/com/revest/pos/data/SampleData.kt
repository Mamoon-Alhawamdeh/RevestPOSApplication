package com.revest.pos.data

import com.revest.pos.domain.entities.Product

object SampleData {
    val products = listOf(
        Product(
            id = "1",
            name = "Coffee - Espresso",
            price = 2.50,
            isTaxable = true,
            stock = 50
        ),
        Product(
            id = "2",
            name = "Sandwich - BLT",
            price = 8.99,
            isTaxable = true,
            stock = 25
        ),
        Product(
            id = "3",
            name = "Pastry - Croissant",
            price = 3.75,
            isTaxable = true,
            stock = 15
        ),
        Product(
            id = "4",
            name = "Book - Magazine",
            price = 5.99,
            isTaxable = false,
            stock = 30
        ),
        Product(
            id = "5",
            name = "Salad - Caesar",
            price = 12.50,
            isTaxable = true,
            stock = 20
        ),
        Product(
            id = "6",
            name = "Water Bottle",
            price = 1.99,
            isTaxable = true,
            stock = 100
        ),
        Product(
            id = "7",
            name = "Gift Card",
            price = 25.00,
            isTaxable = false,
            stock = 10
        ),
        Product(
            id = "8",
            name = "Muffin - Blueberry",
            price = 4.25,
            isTaxable = true,
            stock = 18
        )
    )
}