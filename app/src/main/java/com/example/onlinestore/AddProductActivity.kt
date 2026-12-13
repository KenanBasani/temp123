package com.example.onlinestore

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.onlinestore.databinding.ActivityAddProductBinding

class AddProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddProductBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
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
        // TODO: Populate spCategory spinner options
    }

    private fun onSaveProduct() {
        // TODO: Validate inputs and add new product to store
    }

    private fun onCancelAddProduct() {
        // TODO: Close AddProductActivity without saving
    }
}
