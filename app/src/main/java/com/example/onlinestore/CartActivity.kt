package com.example.onlinestore

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.onlinestore.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnApplyDiscount.setOnClickListener {
            onApplyDiscount(binding.etDiscount.text.toString())
        }

        binding.btnConfirmOrder.setOnClickListener {
            onConfirmOrder()
        }

        binding.btnNavCatalog.setOnClickListener {
            openCatalogScreen()
        }

        binding.btnNavOrders.setOnClickListener {
            openOrdersScreen()
        }
    }

    private fun onRemoveCartItem(productId: Int) {
        // TODO: Triggered later by CartAdapter when Remove is clicked
    }

    private fun onApplyDiscount(discountText: String) {
        // TODO: Validate and apply discount percentage
    }

    private fun onConfirmOrder() {
        // TODO: Confirm order from current cart
    }

    private fun updateCartSummary() {
        // TODO: Update subtotal, total, and empty cart visibility
    }

    private fun openCatalogScreen() {
        // TODO: Navigate to MainActivity
    }

    private fun openOrdersScreen() {
        // TODO: Navigate to OrdersActivity
    }
}
