package com.example.shebeautyfinal

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shebeautyfinal.databinding.ActivityAdminOrdersBinding
import com.google.firebase.database.*

class AdminOrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminOrdersBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: AdminOrderAdapter
    private var orderList = mutableListOf<Order>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Orders")

        setupRecyclerView()
        fetchOrders()

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = AdminOrderAdapter(orderList)
        binding.adminOrdersRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.adminOrdersRecyclerView.adapter = adapter
    }

    private fun fetchOrders() {
        binding.progressBar.visibility = View.VISIBLE
        
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                binding.progressBar.visibility = View.GONE
                orderList.clear()
                
                // Fetching all orders from all users
                for (userSnapshot in snapshot.children) {
                    for (orderSnapshot in userSnapshot.children) {
                        val order = orderSnapshot.getValue(Order::class.java)
                        order?.let { orderList.add(it) }
                    }
                }
                
                if (orderList.isEmpty()) {
                    Toast.makeText(this@AdminOrdersActivity, "No orders found", Toast.LENGTH_SHORT).show()
                }
                
                adapter.updateOrders(orderList)
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@AdminOrdersActivity, "Database Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
