package com.example.onlinestore

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.onlinestore.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                onSearchProducts(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                onSearchProducts(newText.orEmpty())
                return true
            }
        })

        binding.rgCategory.setOnCheckedChangeListener { _, checkedId ->
            onCategorySelected(checkedId)
        }

        binding.btnAddProduct.setOnClickListener {
            openAddProductScreen()
        }

        binding.btnNavCart.setOnClickListener {
            openCartScreen()
        }

        binding.btnNavOrders.setOnClickListener {
            openOrdersScreen()
        }
    }

    private fun onSearchProducts(query: String) {
        // TODO: Filter catalog by search query
    }

    private fun onCategorySelected(checkedId: Int) {
        // TODO: Filter catalog by selected category radio button
    }

    private fun onAddToCart(product: Product, quantity: Int) {
        // TODO: Triggered later by ProductAdapter when Add to Cart is clicked
    }

    private fun openAddProductScreen() {
        // TODO: Navigate to AddProductActivity
    }

    private fun openCartScreen() {
        // TODO: Navigate to CartActivity
    }

    private fun openOrdersScreen() {
        // TODO: Navigate to OrdersActivity
    }
}
