package com.revest.pos.data.network

import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.utils.io.*
import kotlinx.serialization.json.Json

object KtorClient {
    fun createMockClient(): HttpClient {
        return HttpClient(MockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }

            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.ALL
            }

            engine {
                addHandler { request ->
                    when (request.url.fullPath) {
                        "/api/products" -> {
                            val responseHeaders = headersOf("Content-Type" to listOf(ContentType.Application.Json.toString()))
                            respond(catalogJsonResponse, HttpStatusCode.OK, responseHeaders)
                        }
                        "/api/orders" -> {
                            // Simulate transient failure on first attempt for some orders
                            val orderData = request.body.toByteArray().decodeToString()
                            if (shouldSimulateFailure(orderData)) {
                                println("Simulating transient failure for order sync")
                                respond("Service temporarily unavailable", HttpStatusCode.ServiceUnavailable)
                            } else {
                                val responseHeaders = headersOf("Content-Type" to listOf(ContentType.Application.Json.toString()))
                                val response = """{"success": true, "message": "Order synced successfully"}"""
                                respond(response, HttpStatusCode.OK, responseHeaders)
                            }
                        }
                        else -> {
                            respond("Not Found", HttpStatusCode.NotFound)
                        }
                    }
                }
            }
        }
    }

    private var failureAttempts = mutableSetOf<String>()

    private fun shouldSimulateFailure(orderData: String): Boolean {
        // Extract order ID for failure tracking (simplified)
        val orderId = orderData.substringAfter("\"id\":\"").substringBefore("\"")

        return if (orderId !in failureAttempts) {
            failureAttempts.add(orderId)
            true // First attempt fails
        } else {
            false // Subsequent attempts succeed
        }
    }

    private val catalogJsonResponse = """
    {
      "products": [
        {
          "id": "prod_001",
          "name": "Coffee - Medium Roast",
          "price": 12.99,
          "isTaxable": true,
          "stock": 50
        },
        {
          "id": "prod_002",
          "name": "Croissant - Plain",
          "price": 3.50,
          "isTaxable": true,
          "stock": 25
        },
        {
          "id": "prod_003",
          "name": "Newspaper - Daily",
          "price": 2.00,
          "isTaxable": false,
          "stock": 100
        },
        {
          "id": "prod_004",
          "name": "Sandwich - Club",
          "price": 8.95,
          "isTaxable": true,
          "stock": 15
        },
        {
          "id": "prod_005",
          "name": "Water Bottle - 500ml",
          "price": 1.50,
          "isTaxable": false,
          "stock": 75
        },
        {
          "id": "prod_006",
          "name": "Muffin - Blueberry",
          "price": 4.25,
          "isTaxable": true,
          "stock": 20
        },
        {
          "id": "prod_007",
          "name": "Energy Drink - 250ml",
          "price": 3.75,
          "isTaxable": true,
          "stock": 30
        },
        {
          "id": "prod_008",
          "name": "Chocolate Bar - Dark",
          "price": 2.99,
          "isTaxable": true,
          "stock": 40
        },
        {
          "id": "prod_009",
          "name": "Magazine - Tech Weekly",
          "price": 5.99,
          "isTaxable": false,
          "stock": 12
        },
        {
          "id": "prod_010",
          "name": "Yogurt - Greek Vanilla",
          "price": 3.99,
          "isTaxable": true,
          "stock": 18
        }
      ]
    }
    """.trimIndent()
}