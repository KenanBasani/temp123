package com.example.onlinestore

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.onlinestore.databinding.ActivityAddProductBinding
import kotlinx.coroutines.launch

class AddProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddProductBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val customer = StoreRepository.currentCustomer
        if (customer == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        if (!customer.isAdmin) {
            Toast.makeText(this, "Only admins can add items", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val initialLeft = binding.main.paddingLeft
        val initialTop = binding.main.paddingTop
        val initialRight = binding.main.paddingRight
        val initialBottom = binding.main.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                initialLeft + systemBars.left,
                initialTop + systemBars.top,
                initialRight + systemBars.right,
                initialBottom + systemBars.bottom
            )
            insets
        }

        setupCategorySpinner()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnCancelAddProduct.setOnClickListener {
            onCancelAddProduct()
        }

        binding.btnSaveProduct.setOnClickListener {
            onSaveProduct()
        }
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            StoreRepository.categories
        )
        binding.spCategory.adapter = adapter
    }

    private fun onSaveProduct() {
        val name = binding.etProductName.text.toString().trim()
        val category = binding.spCategory.selectedItem?.toString().orEmpty()
        val price = binding.etProductPrice.text.toString().trim().toDoubleOrNull()

        if (name.isEmpty()) {
            Toast.makeText(this, "Enter a product name", Toast.LENGTH_SHORT).show()
            return
        }
        if (price == null || !price.isFinite() || price < 0.0) {
            Toast.makeText(this, "Enter a valid non-negative price", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSaveProduct.isEnabled = false
        lifecycleScope.launch {
            try {
                val created = StoreRepository.addProduct(name, category, price)
                Toast.makeText(
                    this@AddProductActivity,
                    "Added '${created.name}' to catalog",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            } catch (e: IllegalArgumentException) {
                binding.btnSaveProduct.isEnabled = true
                Toast.makeText(
                    this@AddProductActivity,
                    e.message ?: "Invalid product input",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                binding.btnSaveProduct.isEnabled = true
                Toast.makeText(
                    this@AddProductActivity,
                    "Failed to add product: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun onCancelAddProduct() {
        finish()
    }
}
