package com.revest.pos.data.network

import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun createMockHttpClient(): HttpClient {
    return HttpClient(MockEngine) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }

        install(Logging) {
            level = LogLevel.INFO
        }

        engine {
            addHandler { request ->
                when (request.url.encodedPath) {
                    "/api/products" -> {
                        val mockProductsJson = """
                        {
                            "products": [
                                {
                                    "id": "1",
                                    "name": "Coffee - Espresso",
                                    "price": 2.50,
                                    "isTaxable": true,
                                    "stock": 50
                                },
                                {
                                    "id": "2",
                                    "name": "Sandwich - BLT",
                                    "price": 8.99,
                                    "isTaxable": true,
                                    "stock": 25
                                },
                                {
                                    "id": "3",
                                    "name": "Pastry - Croissant",
                                    "price": 3.75,
                                    "isTaxable": true,
                                    "stock": 15
                                },
                                {
                                    "id": "4",
                                    "name": "Book - Magazine",
                                    "price": 5.99,
                                    "isTaxable": false,
                                    "stock": 30
                                }
                            ]
                        }
                        """.trimIndent()

                        respond(
                            content = mockProductsJson,
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    }

                    "/api/orders/sync" -> {
                        // Simulate sync endpoint
                        respond(
                            content = """{"success": true, "message": "Orders synced successfully"}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    }

                    else -> {
                        respond(
                            content = """{"error": "Not found"}""",
                            status = HttpStatusCode.NotFound,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    }
                }
            }
        }
    }
}