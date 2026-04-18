package com.example.shebeautyfinal

data class Order(
    val orderId: String = "",
    val userEmail: String = "",
    val items: List<CartItem> = emptyList(),
    val total: Double = 0.0,
    val status: String = "Placed",
    val timestamp: Long = 0L
)
