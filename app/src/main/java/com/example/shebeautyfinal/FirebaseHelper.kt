package com.example.shebeautyfinal

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference

class FirebaseHelper {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val userId = auth.currentUser?.uid

    // References
    val productsRef: DatabaseReference = database.getReference("Products")
    val usersRef: DatabaseReference = database.getReference("Users")
    val cartRef: DatabaseReference? = userId?.let { database.getReference("Cart").child(it) }
    val wishlistRef: DatabaseReference? = userId?.let { database.getReference("Wishlist").child(it) }
    val ordersRef: DatabaseReference? = userId?.let { database.getReference("Orders").child(it) }

    // Add to Cart with Quantity check
    fun addToCart(cartItem: CartItem, onComplete: (Boolean) -> Unit) {
        cartRef?.child(cartItem.productId)?.setValue(cartItem)
            ?.addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    // Delete from Cart
    fun removeFromCart(productId: String, onComplete: (Boolean) -> Unit) {
        cartRef?.child(productId)?.removeValue()
            ?.addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    // Add to Wishlist
    fun addToWishlist(product: Product, onComplete: (Boolean) -> Unit) {
        wishlistRef?.child(product.id)?.setValue(product)
            ?.addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    // Delete from Wishlist
    fun removeFromWishlist(productId: String, onComplete: (Boolean) -> Unit) {
        wishlistRef?.child(productId)?.removeValue()
            ?.addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    // Place Order
    fun placeOrder(orderItems: List<CartItem>, total: Double, onComplete: (Boolean) -> Unit) {
        val orderId = ordersRef?.push()?.key ?: return
        val orderData = hashMapOf(
            "orderId" to orderId,
            "userEmail" to (auth.currentUser?.email ?: ""),
            "items" to orderItems,
            "total" to total,
            "status" to "Placed",
            "timestamp" to System.currentTimeMillis()
        )
        
        ordersRef.child(orderId).setValue(orderData).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                // Clear cart after order
                cartRef?.removeValue()?.addOnCompleteListener {
                    onComplete(it.isSuccessful)
                }
            } else {
                onComplete(false)
            }
        }
    }
}
