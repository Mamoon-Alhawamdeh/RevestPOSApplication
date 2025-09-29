package com.mamoon.revesttechnicalassignment

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform