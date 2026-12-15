package com.example.onlinestore

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlinestore.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var productAdapter: ProductAdapter
    private var allProducts: List<Product> = emptyList()
    private var currentQuery: String = ""
    private var selectedCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (StoreRepository.currentCustomer == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupListeners()
        loadCatalog()
    }

    override fun onResume() {
        super.onResume()
        if (StoreRepository.currentCustomer != null) {
            loadCatalog()
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(emptyList()) { product, quantity ->
            onAddToCart(product, quantity)
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = productAdapter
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

    private fun loadCatalog() {
        lifecycleScope.launch {
            try {
                allProducts = StoreRepository.getProducts()
                applyCatalogFilters()
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Failed to load catalog: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun applyCatalogFilters() {
        val query = currentQuery.trim()
        val category = selectedCategory
        val filtered = allProducts.filter { product ->
            val matchesQuery = query.isEmpty() || product.name.contains(query, ignoreCase = true)
            val matchesCategory = category == null || product.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
        productAdapter.updateProducts(filtered)
        binding.tvEmptyCatalog.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun onSearchProducts(query: String) {
        currentQuery = query
        applyCatalogFilters()
    }

    private fun onCategorySelected(checkedId: Int) {
        selectedCategory = when (checkedId) {
            R.id.rbTech -> "Tech"
            R.id.rbHome -> "Home"
            else -> null
        }
        applyCatalogFilters()
    }

    private fun onAddToCart(product: Product, quantity: Int) {
        lifecycleScope.launch {
            try {
                StoreRepository.addToCart(product, quantity)
                Toast.makeText(
                    this@MainActivity,
                    "Added $quantity x ${product.name} to cart",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Failed to add to cart: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun openAddProductScreen() {
        if (StoreRepository.currentCustomer?.isAdmin == true) {
            startActivity(Intent(this, AddProductActivity::class.java))
        } else {
            Toast.makeText(this, "Only admins can add items", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openCartScreen() {
        startActivity(Intent(this, CartActivity::class.java))
    }

    private fun openOrdersScreen() {
        startActivity(Intent(this, OrdersActivity::class.java))
    }
}
