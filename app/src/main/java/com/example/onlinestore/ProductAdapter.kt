package com.example.onlinestore

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.onlinestore.databinding.ItemProductBinding
import java.util.Locale

class ProductAdapter(
    private var products: List<Product>,
    private val onAddToCart: (Product, Int) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val quantities = mutableMapOf<Int, Int>()

    class ProductViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val currentQty = quantities[product.id] ?: 1

        holder.binding.tvProductName.text = product.name
        holder.binding.tvProductCategory.text = product.category
        holder.binding.tvProductPrice.text = String.format(Locale.US, "%.2f EUR", product.price)
        holder.binding.tvQuantity.text = currentQty.toString()

        holder.binding.btnDecreaseQty.setOnClickListener {
            val qty = quantities[product.id] ?: 1
            if (qty > 1) {
                val updated = qty - 1
                quantities[product.id] = updated
                holder.binding.tvQuantity.text = updated.toString()
            }
        }

        holder.binding.btnIncreaseQty.setOnClickListener {
            val qty = quantities[product.id] ?: 1
            val updated = qty + 1
            quantities[product.id] = updated
            holder.binding.tvQuantity.text = updated.toString()
        }

        holder.binding.btnAddToCart.setOnClickListener {
            val qty = quantities[product.id] ?: 1
            onAddToCart(product, qty)
            quantities[product.id] = 1
            holder.binding.tvQuantity.text = "1"
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}
