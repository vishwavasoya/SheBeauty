package com.example.shebeautyfinal

data class CartItem(
    val productId: String = "",
    val productName: String = "",
    val productPrice: Double = 0.0,
    val productImage: String = "",
    var quantity: Int = 1
)
