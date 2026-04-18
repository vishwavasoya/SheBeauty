package com.example.shebeautyfinal

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.shebeautyfinal.databinding.ActivityAdminAddProductBinding
import com.google.firebase.database.FirebaseDatabase

class AdminAddProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminAddProductBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.uploadProductBtn.setOnClickListener {
            uploadProduct()
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun uploadProduct() {
        val name = binding.adminProductName.text.toString().trim()
        val brand = binding.adminProductBrand.text.toString().trim()
        val priceStr = binding.adminProductPrice.text.toString().trim()
        val category = binding.adminProductCategory.text.toString().trim()
        val imageUrl = binding.adminProductImageUrl.text.toString().trim()
        val desc = binding.adminProductDesc.text.toString().trim()

        if (name.isEmpty() || brand.isEmpty() || priceStr.isEmpty() || category.isEmpty() || imageUrl.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        val database = FirebaseDatabase.getInstance().getReference("Products")
        val productId = database.push().key ?: return

        val product = Product(productId, name, brand, price, imageUrl, category, desc)

        database.child(productId).setValue(product).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(this, "Product Uploaded Successfully!", Toast.LENGTH_SHORT).show()
                clearFields()
            } else {
                Toast.makeText(this, "Upload Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearFields() {
        binding.adminProductName.text?.clear()
        binding.adminProductBrand.text?.clear()
        binding.adminProductPrice.text?.clear()
        binding.adminProductCategory.text?.clear()
        binding.adminProductImageUrl.text?.clear()
        binding.adminProductDesc.text?.clear()
    }
}
