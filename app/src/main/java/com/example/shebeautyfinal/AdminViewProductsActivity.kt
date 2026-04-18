package com.example.shebeautyfinal

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shebeautyfinal.databinding.ActivityAdminViewProductsBinding
import com.google.firebase.database.*

class AdminViewProductsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminViewProductsBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: AdminProductAdapter
    private var productList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminViewProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Products")

        setupRecyclerView()
        fetchProducts()

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = AdminProductAdapter(productList) { productId ->
            deleteProduct(productId)
        }
        binding.adminProductRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.adminProductRecyclerView.adapter = adapter
    }

    private fun fetchProducts() {
        binding.progressBar.visibility = View.VISIBLE
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                binding.progressBar.visibility = View.GONE
                productList.clear()
                for (postSnapshot in snapshot.children) {
                    val product = postSnapshot.getValue(Product::class.java)
                    product?.let { productList.add(it) }
                }
                adapter.updateProducts(productList)
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBar.visibility = View.GONE
            }
        })
    }

    private fun deleteProduct(productId: String) {
        database.child(productId).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(this, "Product Deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
