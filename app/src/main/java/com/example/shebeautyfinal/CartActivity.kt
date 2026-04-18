package com.example.shebeautyfinal

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shebeautyfinal.databinding.ActivityCartBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter
    private lateinit var database: DatabaseReference
    private var cartList = mutableListOf<CartItem>()
    private val firebaseHelper = FirebaseHelper()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            database = FirebaseDatabase.getInstance().getReference("Cart").child(userId)
            setupRecyclerView()
            fetchCartItems()
        }

        binding.continueBtn.setOnClickListener {
            if (cartList.isNotEmpty()) {
                startActivity(Intent(this, CheckoutActivity::class.java))
            } else {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            }
        }

        binding.cartTitle.setOnClickListener {
             finish()
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(cartList) { productId ->
            // Delete functionality on long click
            firebaseHelper.removeFromCart(productId) { success ->
                if (success) {
                    Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show()
                }
            }
        }
        binding.cartRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cartRecyclerView.adapter = cartAdapter
    }

    private fun fetchCartItems() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                cartList.clear()
                var total = 0.0
                for (postSnapshot in snapshot.children) {
                    val item = postSnapshot.getValue(CartItem::class.java)
                    item?.let { 
                        cartList.add(it)
                        total += it.productPrice * it.quantity
                    }
                }
                
                binding.totalPriceText.text = "₹$total"
                cartAdapter.updateItems(cartList)
                
                if (cartList.isEmpty()) {
                    binding.totalPriceText.text = "₹0.0"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@CartActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
