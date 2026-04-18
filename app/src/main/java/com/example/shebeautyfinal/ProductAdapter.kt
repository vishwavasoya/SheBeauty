package com.example.shebeautyfinal

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.shebeautyfinal.databinding.ItemProductBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProductAdapter(private var products: List<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val firebaseHelper = FirebaseHelper()
    private val auth = FirebaseAuth.getInstance()

    class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.binding.productName.text = product.name
        holder.binding.productPrice.text = "₹${product.price}"

        // પ્રોફેશનલ ઈમેજ લોડિંગ
        if (!product.imageUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(product.imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(holder.binding.productImage)
        } else {
            holder.binding.productImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        checkWishlistStatus(product.id, holder)

        holder.binding.root.setOnClickListener {
            val intent = Intent(holder.itemView.context, ProductDetailActivity::class.java)
            intent.putExtra("PRODUCT_ID", product.id)
            intent.putExtra("PRODUCT_NAME", product.name)
            intent.putExtra("PRODUCT_PRICE", product.price)
            intent.putExtra("PRODUCT_IMAGE", product.imageUrl)
            intent.putExtra("PRODUCT_DESC", product.description)
            intent.putExtra("PRODUCT_BRAND", product.brand)
            holder.itemView.context.startActivity(intent)
        }

        holder.binding.wishlistBtn.setOnClickListener {
            toggleWishlist(product, holder)
        }
    }

    private fun checkWishlistStatus(productId: String, holder: ProductViewHolder) {
        val userId = auth.currentUser?.uid ?: return
        val wishlistRef = FirebaseDatabase.getInstance().getReference("Wishlist").child(userId).child(productId)
        
        wishlistRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    holder.binding.wishlistBtn.setImageResource(android.R.drawable.btn_star_big_on)
                } else {
                    holder.binding.wishlistBtn.setImageResource(android.R.drawable.btn_star_big_off)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun toggleWishlist(product: Product, holder: ProductViewHolder) {
        val userId = auth.currentUser?.uid ?: return
        val wishlistRef = FirebaseDatabase.getInstance().getReference("Wishlist").child(userId).child(product.id)

        wishlistRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    firebaseHelper.removeFromWishlist(product.id) { success ->
                        if (success) Toast.makeText(holder.itemView.context, "Removed from Wishlist", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    firebaseHelper.addToWishlist(product) { success ->
                        if (success) Toast.makeText(holder.itemView.context, "Added to Wishlist", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    override fun getItemCount() = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}
