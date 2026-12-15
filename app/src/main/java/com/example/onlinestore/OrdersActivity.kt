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
import com.example.onlinestore.databinding.ActivityOrdersBinding
import kotlinx.coroutines.launch

class OrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrdersBinding
    private lateinit var orderAdapter: OrderAdapter
    private var orders: List<Order> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (StoreRepository.currentCustomer == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupListeners()
        loadOrders()
    }

    override fun onResume() {
        super.onResume()
        if (StoreRepository.currentCustomer != null) {
            loadOrders()
        }
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(emptyList()) { orderId, nextStatus ->
            onChangeOrderStatus(orderId, nextStatus)
        }
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = orderAdapter
    }

    private fun setupListeners() {
        binding.btnNavCatalog.setOnClickListener {
            openCatalogScreen()
        }

        binding.btnNavCart.setOnClickListener {
            openCartScreen()
        }
    }

    private fun loadOrders() {
        lifecycleScope.launch {
            try {
                orders = StoreRepository.getOrders()
                orderAdapter.updateOrders(orders)
                updateOrdersSummary()
            } catch (e: Exception) {
                Toast.makeText(
                    this@OrdersActivity,
                    "Failed to load orders: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun onChangeOrderStatus(orderId: Int, nextStatus: OrderStatus) {
        val order = orders.find { it.id == orderId } ?: return
        lifecycleScope.launch {
            try {
                StoreRepository.changeOrderStatus(order, nextStatus)
                Toast.makeText(
                    this@OrdersActivity,
                    "Order #${order.id} updated to ${order.status}",
                    Toast.LENGTH_SHORT
                ).show()
                loadOrders()
            } catch (e: Exception) {
                Toast.makeText(
                    this@OrdersActivity,
                    "Failed to update order: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateOrdersSummary() {
        binding.tvTotalOrders.text = "Total orders: ${orders.size}"
        binding.tvEmptyOrders.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openCatalogScreen() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    private fun openCartScreen() {
        startActivity(Intent(this, CartActivity::class.java))
        finish()
    }
}
