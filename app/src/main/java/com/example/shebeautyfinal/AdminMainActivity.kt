package com.example.shebeautyfinal

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.shebeautyfinal.databinding.ActivityAdminMainBinding

class AdminMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Add Product Page
        binding.addProductCard.setOnClickListener {
            startActivity(Intent(this, AdminAddProductActivity::class.java))
        }

        // Manage / Delete Products Page
        binding.manageProductsCard.setOnClickListener {
            startActivity(Intent(this, AdminViewProductsActivity::class.java))
        }

        // View Orders Card - Properly redirecting to AdminOrdersActivity
        binding.viewOrdersCard.setOnClickListener {
            startActivity(Intent(this, AdminOrdersActivity::class.java))
        }

        binding.exitAdminBtn.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
