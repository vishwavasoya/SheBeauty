package com.example.shebeautyfinal

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.shebeautyfinal.databinding.ItemCategoryBinding

class CategoryAdapter(private val categories: List<Category>) :
    RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    class CategoryViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.binding.categoryName.text = category.name
        
        // કેટેગરી આઇકોન સેટ કરવા (તમે drawable માંથી સેટ કરી શકો છો)
        when(category.name) {
            "Makeup" -> holder.binding.categoryImage.setImageResource(android.R.drawable.ic_menu_camera)
            "Skincare" -> holder.binding.categoryImage.setImageResource(android.R.drawable.ic_menu_gallery)
            "Haircare" -> holder.binding.categoryImage.setImageResource(android.R.drawable.ic_menu_manage)
            "Fragrance" -> holder.binding.categoryImage.setImageResource(android.R.drawable.ic_menu_send)
        }

        holder.binding.root.setOnClickListener {
            val intent = Intent(holder.itemView.context, CategoryActivity::class.java)
            intent.putExtra("CATEGORY_NAME", category.name)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = categories.size
}
