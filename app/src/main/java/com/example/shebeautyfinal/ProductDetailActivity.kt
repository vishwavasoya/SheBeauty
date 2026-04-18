package com.example.shebeautyfinal

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.shebeautyfinal.databinding.ActivityProductDetailBinding

class ProductDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailBinding
    private var quantity = 1
    private val firebaseHelper = FirebaseHelper()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productId = intent.getStringExtra("PRODUCT_ID") ?: ""
        val productName = intent.getStringExtra("PRODUCT_NAME") ?: ""
        val productPrice = intent.getDoubleExtra("PRODUCT_PRICE", 0.0)
        val productImg = intent.getStringExtra("PRODUCT_IMAGE") ?: ""
        val productDesc = intent.getStringExtra("PRODUCT_DESC") ?: ""

        // Data Display
        binding.productName.text = productName
        binding.productPrice.text = "₹$productPrice"
        binding.productDescription.text = if (productDesc.isEmpty()) "No description available" else productDesc

        // Pro Image Loading
        if (productImg.isNotEmpty()) {
            Glide.with(this)
                .load(productImg)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(binding.productImage)
        }

        // Quantity Logic
        binding.plusBtn.setOnClickListener {
            quantity++
            binding.quantityText.text = quantity.toString()
        }

        binding.minusBtn.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.quantityText.text = quantity.toString()
            }
        }

        // Add to Cart Logic
        binding.addToBagBtn.setOnClickListener {
            val cartItem = CartItem(productId, productName, productPrice, productImg, quantity)
            firebaseHelper.addToCart(cartItem) { success ->
                if (success) {
                    Toast.makeText(this, "Added to Cart", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, CartActivity::class.java))
                } else {
                    Toast.makeText(this, "Failed to add", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }
}
