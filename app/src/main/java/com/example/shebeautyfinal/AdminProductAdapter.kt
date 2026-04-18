package com.example.shebeautyfinal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.shebeautyfinal.databinding.ItemAdminProductBinding

class AdminProductAdapter(private var products: List<Product>, private val onDeleteClick: (String) -> Unit) :
    RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder>() {

    class AdminProductViewHolder(val binding: ItemAdminProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminProductViewHolder {
        val binding = ItemAdminProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AdminProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminProductViewHolder, position: Int) {
        val product = products[position]
        holder.binding.adminProductName.text = product.name
        holder.binding.adminProductCategory.text = product.category
        
        Glide.with(holder.itemView.context)
            .load(product.imageUrl)
            .into(holder.binding.adminProductImage)

        holder.binding.deleteProductBtn.setOnClickListener {
            onDeleteClick(product.id)
        }
    }

    override fun getItemCount() = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}
