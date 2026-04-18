package com.example.shebeautyfinal

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.shebeautyfinal.databinding.ActivityWishlistBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class WishlistActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWishlistBinding
    private lateinit var productAdapter: ProductAdapter
    private lateinit var database: DatabaseReference
    private var wishlistProducts = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            database = FirebaseDatabase.getInstance().getReference("Wishlist").child(userId)
            setupRecyclerView()
            fetchWishlistProducts()
        }

        setupBottomNavigation()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(wishlistProducts)
        binding.wishlistRecyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.wishlistRecyclerView.adapter = productAdapter
    }

    private fun fetchWishlistProducts() {
        // Show loading if you have a progress bar
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                wishlistProducts.clear()
                for (postSnapshot in snapshot.children) {
                    val product = postSnapshot.getValue(Product::class.java)
                    product?.let { wishlistProducts.add(it) }
                }
                
                if (wishlistProducts.isEmpty()) {
                    Toast.makeText(this@WishlistActivity, "Wishlist is empty", Toast.LENGTH_SHORT).show()
                }
                productAdapter.updateProducts(wishlistProducts)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@WishlistActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.nav_categories

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
