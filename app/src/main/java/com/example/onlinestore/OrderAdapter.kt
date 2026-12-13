package com.example.onlinestore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.onlinestore.databinding.ItemOrderBinding
import java.util.Locale

class OrderAdapter(
    private var orders: List<Order>,
    private val onStatusChange: (Int, OrderStatus) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.binding.tvOrderHeader.text = "Order #${order.id} - ${order.customer.name}"
        holder.binding.tvOrderStatus.text = order.status.name
        holder.binding.tvOrderItems.text = order.getItems()
            .joinToString(", ") { "${it.product.name} x${it.quantity}" }
        holder.binding.tvOrderTotal.text = String.format(
            Locale.US,
            "Total: %.2f EUR (Discount: %.1f%%)",
            order.total(),
            order.discountPercent
        )

        holder.binding.btnShipOrder.visibility =
            if (order.status == OrderStatus.CONFIRMED) View.VISIBLE else View.GONE
        holder.binding.btnDeliverOrder.visibility =
            if (order.status == OrderStatus.SHIPPED) View.VISIBLE else View.GONE
        holder.binding.btnCancelOrder.visibility =
            if (order.status == OrderStatus.NEW || order.status == OrderStatus.CONFIRMED) {
                View.VISIBLE
            } else {
                View.GONE
            }

        holder.binding.btnShipOrder.setOnClickListener {
            onStatusChange(order.id, OrderStatus.SHIPPED)
        }
        holder.binding.btnDeliverOrder.setOnClickListener {
            onStatusChange(order.id, OrderStatus.DELIVERED)
        }
        holder.binding.btnCancelOrder.setOnClickListener {
            onStatusChange(order.id, OrderStatus.CANCELLED)
        }
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
