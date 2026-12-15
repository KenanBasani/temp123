package com.example.onlinestore

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlinestore.databinding.ActivityCartBinding
import kotlinx.coroutines.launch
import java.util.Locale

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter
    private var cartItems: List<CartItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (StoreRepository.currentCustomer == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupListeners()
        loadCart()
    }

    override fun onResume() {
        super.onResume()
        if (StoreRepository.currentCustomer != null) {
            loadCart()
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(emptyList()) { productId ->
            onRemoveCartItem(productId)
        }
        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = cartAdapter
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

    private fun loadCart() {
        lifecycleScope.launch {
            try {
                cartItems = StoreRepository.getCartItems()
                cartAdapter.updateItems(cartItems)
                updateCartSummary()
            } catch (e: Exception) {
                Toast.makeText(
                    this@CartActivity,
                    "Failed to load cart: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun onRemoveCartItem(productId: Int) {
        lifecycleScope.launch {
            try {
                StoreRepository.removeFromCart(productId)
                loadCart()
            } catch (e: Exception) {
                Toast.makeText(
                    this@CartActivity,
                    "Failed to remove item: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun onApplyDiscount(discountText: String) {
        val trimmed = discountText.trim()
        val discount = if (trimmed.isEmpty()) 0.0 else trimmed.toDoubleOrNull()
        if (discount == null) {
            Toast.makeText(this, "Enter a valid discount number", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            0.0.applyDiscount(discount)
            StoreRepository.currentDiscount = discount
            updateCartSummary()
            Toast.makeText(
                this,
                String.format(Locale.US, "Applied %.1f%% discount", discount),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: IllegalArgumentException) {
            Toast.makeText(
                this,
                e.message ?: "Invalid discount",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun onConfirmOrder() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty! Add products first.", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnConfirmOrder.isEnabled = false
        lifecycleScope.launch {
            try {
                val order = StoreRepository.confirmOrder()
                binding.etDiscount.text.clear()
                Toast.makeText(
                    this@CartActivity,
                    String.format(
                        Locale.US,
                        "Order #%d confirmed! Total: %.2f EUR",
                        order.id,
                        order.total()
                    ),
                    Toast.LENGTH_LONG
                ).show()
                loadCart()
            } catch (e: Exception) {
                Toast.makeText(
                    this@CartActivity,
                    "Failed to confirm order: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                binding.btnConfirmOrder.isEnabled = true
            }
        }
    }

    private fun updateCartSummary() {
        val subtotal = cartItems.sumOf { it.subtotal() }
        val discount = StoreRepository.currentDiscount
        val total = subtotal.applyDiscount(discount)

        binding.tvSubtotal.text = String.format(Locale.US, "Subtotal: %.2f EUR", subtotal)
        binding.tvTotal.text = String.format(
            Locale.US,
            "Total (%.1f%% off): %.2f EUR",
            discount,
            total
        )
        binding.tvEmptyCart.visibility = if (cartItems.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openCatalogScreen() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    private fun openOrdersScreen() {
        startActivity(Intent(this, OrdersActivity::class.java))
        finish()
    }
}
