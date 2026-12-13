package com.example.onlinestore

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.onlinestore.databinding.ActivityOrdersBinding

class OrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrdersBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnFullReport.setOnClickListener {
            onShowFullReport()
        }

        binding.btnNavCatalog.setOnClickListener {
            openCatalogScreen()
        }

        binding.btnNavCart.setOnClickListener {
            openCartScreen()
        }
    }

    private fun onChangeOrderStatus(orderId: Int, nextStatus: OrderStatus) {
        // TODO: Triggered later by OrderAdapter when Ship/Deliver/Cancel is clicked
    }

    private fun onShowFullReport() {
        // TODO: Display full orders report
    }

    private fun updateOrdersSummary() {
        // TODO: Update total orders count, delivered revenue, and empty visibility
    }

    private fun openCatalogScreen() {
        // TODO: Navigate to MainActivity
    }

    private fun openCartScreen() {
        // TODO: Navigate to CartActivity
    }
}
