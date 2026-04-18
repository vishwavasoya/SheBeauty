package com.example.shebeautyfinal

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.shebeautyfinal.databinding.ActivityCategoryBinding
import com.google.firebase.database.*

class CategoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCategoryBinding
    private lateinit var productAdapter: ProductAdapter
    private lateinit var database: DatabaseReference
    private var productList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "Category"
        binding.categoryTitle.text = categoryName

        database = FirebaseDatabase.getInstance().getReference("Products")

        setupRecyclerView()
        fetchCategoryProducts(categoryName)

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(productList)
        binding.categoryProductRecyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.categoryProductRecyclerView.adapter = productAdapter
    }

    private fun fetchCategoryProducts(category: String) {
        binding.progressBar.visibility = View.VISIBLE
        
        // Query Firebase for products in this category
        database.orderByChild("category").equalTo(category)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    binding.progressBar.visibility = View.GONE
                    productList.clear()
                    for (postSnapshot in snapshot.children) {
                        val product = postSnapshot.getValue(Product::class.java)
                        product?.let { productList.add(it) }
                    }

                    if (productList.isEmpty()) {
                        binding.noProductText.visibility = View.VISIBLE
                    } else {
                        binding.noProductText.visibility = View.GONE
                    }
                    productAdapter.updateProducts(productList)
                }

                override fun onCancelled(error: DatabaseError) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@CategoryActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
