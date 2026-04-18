package com.example.shebeautyfinal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.shebeautyfinal.databinding.ItemAdminOrderBinding

class AdminOrderAdapter(private var orders: List<Order>) :
    RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(val binding: ItemAdminOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemAdminOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.binding.orderIdText.text = "Order ID: #${order.orderId.takeLast(5)}"
        holder.binding.orderStatusText.text = order.status
        holder.binding.orderUserEmail.text = order.userEmail
        holder.binding.orderTotalText.text = "Total: ₹${order.total}"
        
        holder.binding.updateStatusBtn.setOnClickListener {
            // Logic to update status can be added here
        }
    }

    override fun getItemCount() = orders.size

    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
