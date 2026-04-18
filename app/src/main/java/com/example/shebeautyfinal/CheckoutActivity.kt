package com.example.shebeautyfinal

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.shebeautyfinal.databinding.ActivityCheckoutBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class CheckoutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCheckoutBinding
    private val firebaseHelper = FirebaseHelper()
    private var cartItems = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fetchCartData()

        binding.paymentsBtn.setOnClickListener {
            if (cartItems.isNotEmpty()) {
                placeOrder()
            } else {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            }
        }

        binding.checkoutTitle.setOnClickListener {
            finish()
        }
    }

    private fun fetchCartData() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val cartRef = FirebaseDatabase.getInstance().getReference("Cart").child(userId)
        
        cartRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                cartItems.clear()
                var total = 0.0
                for (itemSnapshot in snapshot.children) {
                    val item = itemSnapshot.getValue(CartItem::class.java)
                    item?.let {
                        cartItems.add(it)
                        total += it.productPrice * it.quantity
                    }
                }
                // Update total in UI if needed
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun placeOrder() {
        var totalAmount = 0.0
        for (item in cartItems) {
            totalAmount += item.productPrice * item.quantity
        }
        
        // Add delivery fee if any
        totalAmount += 5.0

        firebaseHelper.placeOrder(cartItems, totalAmount) { success ->
            if (success) {
                Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, OrderPlacedActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to place order", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
