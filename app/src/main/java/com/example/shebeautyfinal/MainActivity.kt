package com.example.shebeautyfinal

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shebeautyfinal.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var productAdapter: ProductAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var database: DatabaseReference
    private var productList = mutableListOf<Product>()
    private var categoryList = mutableListOf<Category>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            database = FirebaseDatabase.getInstance().getReference("Products")

            setupRecyclerViews()
            setupListeners()
            
            fetchCategories()
            fetchProducts()
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate: ${e.message}")
            Toast.makeText(this, "Error starting app: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerViews() {
        productAdapter = ProductAdapter(productList)
        binding.productRecyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.productRecyclerView.adapter = productAdapter

        categoryAdapter = CategoryAdapter(categoryList)
        binding.categoryRecyclerView.layoutManager = 
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.categoryRecyclerView.adapter = categoryAdapter
    }

    private fun setupListeners() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_categories -> {
                    startActivity(Intent(this, WishlistActivity::class.java))
                    true
                }
                R.id.nav_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }

        binding.profileIcon.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.viewAllText.setOnClickListener {
            Toast.makeText(this, "Showing all products", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchCategories() {
        categoryList.clear()
        categoryList.add(Category("1", "Makeup"))
        categoryList.add(Category("2", "Skincare"))
        categoryList.add(Category("3", "Haircare"))
        categoryList.add(Category("4", "Fragrance"))
        categoryAdapter.notifyDataSetChanged()
    }

    private fun fetchProducts() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                productList.clear()
                for (postSnapshot in snapshot.children) {
                    try {
                        val product = postSnapshot.getValue(Product::class.java)
                        product?.let { productList.add(it) }
                    } catch (e: Exception) {
                        Log.e("MainActivity", "Error parsing product: ${e.message}")
                    }
                }
                
                if (productList.isEmpty()) {
                    addDummyProducts()
                } else {
                    productAdapter.updateProducts(productList)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("MainActivity", "Firebase Error: ${error.message}")
            }
        })
    }

    private fun addDummyProducts() {
        val dummy = listOf(
            Product("1", "Matte Lipstick", "She Beauty", 599.0, "https://via.placeholder.com/150", "Makeup", "Best matte lipstick"),
            Product("2", "Face Serum", "She Beauty", 899.0, "https://via.placeholder.com/150", "Skincare", "Glowing skin serum")
        )
        productAdapter.updateProducts(dummy)
    }
}
