package com.example.shebeautyfinal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.shebeautyfinal.databinding.ItemCartBinding

class CartAdapter(private var cartItems: List<CartItem>, private val onDeleteClick: (String) -> Unit) :
    RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        holder.binding.cartProductName.text = item.productName
        holder.binding.cartProductPrice.text = "₹${item.productPrice * item.quantity}"
        
        Glide.with(holder.itemView.context)
            .load(item.productImage)
            .into(holder.binding.cartProductImage)

        // જો તમે item_cart.xml માં ડિલીટ બટન ઉમેરશો, તો તેનું લોજિક અહીં આવશે
        holder.binding.root.setOnLongClickListener {
            onDeleteClick(item.productId)
            true
        }
    }

    override fun getItemCount() = cartItems.size

    fun updateItems(newItems: List<CartItem>) {
        cartItems = newItems
        notifyDataSetChanged()
    }
}
