package com.example.onlinestore

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order as SortOrder
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object StoreRepository {
    const val STORE_NAME = "Tech & Home Store"
    val categories = listOf("Tech", "Home")

    var currentCustomer: Customer? = null
        private set

    var currentDiscount: Double = 0.0

    private val postgrest
        get() = SupabaseClientProvider.client.from("products")

    private fun requireCustomer(): Customer =
        checkNotNull(currentCustomer) { "Please log in first" }

    suspend fun login(username: String, password: String): Customer? {
        val cleanName = username.trim()
        require(cleanName.isNotEmpty()) { "Username cannot be blank" }
        require(password.isNotEmpty()) { "Password cannot be blank" }

        val matches = SupabaseClientProvider.client.from("customers")
            .select {
                filter {
                    eq("name", cleanName)
                    eq("password", password)
                }
            }
            .decodeList<CustomerRow>()

        val row = matches.firstOrNull() ?: return null
        val customer = Customer(id = row.id, name = row.name, isAdmin = row.isAdmin)
        currentCustomer = customer
        currentDiscount = 0.0
        return customer
    }

    suspend fun getProducts(): List<Product> {
        return postgrest
            .select {
                order("id", SortOrder.ASCENDING)
            }
            .decodeList<ProductRow>()
            .map { Product(id = it.id, name = it.name, category = it.category, price = it.price) }
    }

    suspend fun addProduct(name: String, category: String, price: Double): Product {
        val customer = requireCustomer()
        check(customer.isAdmin) { "Only admins can add items" }

        val cleanName = name.trim()
        val cleanCategory = category.trim()
        require(cleanName.isNotEmpty()) { "Product name cannot be blank" }
        require(cleanCategory.isNotEmpty()) { "Category cannot be blank" }
        require(price >= 0.0 && price.isFinite()) { "Price must be valid and non-negative" }

        val existing = postgrest
            .select {
                filter {
                    ilike("name", cleanName)
                }
            }
            .decodeList<ProductRow>()
        require(existing.none { it.name.equals(cleanName, ignoreCase = true) }) {
            "Product '$cleanName' already exists"
        }

        val inserted = postgrest
            .insert(NewProductInsert(name = cleanName, category = cleanCategory, price = price)) {
                select()
            }
            .decodeSingle<ProductRow>()

        return Product(
            id = inserted.id,
            name = inserted.name,
            category = inserted.category,
            price = inserted.price
        )
    }

    suspend fun getCartItems(): List<CartItem> {
        val customer = requireCustomer()
        val cartRows = SupabaseClientProvider.client.from("cart_items")
            .select {
                filter {
                    eq("customer_id", customer.id)
                }
            }
            .decodeList<CartItemRow>()

        if (cartRows.isEmpty()) return emptyList()

        val productsById = getProducts().associateBy { it.id }
        return cartRows
            .mapNotNull { row ->
                val product = productsById[row.productId] ?: return@mapNotNull null
                CartItem(product = product, quantity = row.quantity)
            }
            .sortedBy { it.product.id }
    }

    suspend fun addToCart(product: Product, quantity: Int) {
        val customer = requireCustomer()
        require(quantity > 0) { "Quantity must be positive" }

        val existing = SupabaseClientProvider.client.from("cart_items")
            .select {
                filter {
                    eq("customer_id", customer.id)
                    eq("product_id", product.id)
                }
            }
            .decodeList<CartItemRow>()
            .firstOrNull()

        val newQuantity = Math.addExact(existing?.quantity ?: 0, quantity)
        SupabaseClientProvider.client.from("cart_items")
            .upsert(
                CartItemRow(
                    customerId = customer.id,
                    productId = product.id,
                    quantity = newQuantity
                )
            )
    }

    suspend fun removeFromCart(productId: Int) {
        val customer = requireCustomer()
        SupabaseClientProvider.client.from("cart_items")
            .delete {
                filter {
                    eq("customer_id", customer.id)
                    eq("product_id", productId)
                }
            }
    }

    suspend fun confirmOrder(): Order {
        val customer = requireCustomer()
        val items = getCartItems()
        check(items.isNotEmpty()) { "Cart is empty! Add products before confirming." }

        val discount = currentDiscount
        0.0.applyDiscount(discount)

        val insertedOrder = SupabaseClientProvider.client.from("orders")
            .insert(
                NewOrderInsert(
                    customerId = customer.id,
                    status = OrderStatus.CONFIRMED.name,
                    discountPercent = discount
                )
            ) {
                select()
            }
            .decodeSingle<OrderRow>()

        val itemInserts = items.map { item ->
            NewOrderItemInsert(
                orderId = insertedOrder.id,
                productId = item.product.id,
                quantity = item.quantity,
                unitPrice = item.product.price
            )
        }
        SupabaseClientProvider.client.from("order_items").insert(itemInserts)

        SupabaseClientProvider.client.from("cart_items")
            .delete {
                filter {
                    eq("customer_id", customer.id)
                }
            }

        currentDiscount = 0.0

        return Order(
            id = insertedOrder.id,
            customer = customer,
            items = items,
            discountPercent = discount,
            initialStatus = OrderStatus.CONFIRMED
        )
    }

    suspend fun getOrders(): List<Order> {
        requireCustomer()

        val orderRows = SupabaseClientProvider.client.from("orders")
            .select {
                order("id", SortOrder.ASCENDING)
            }
            .decodeList<OrderRow>()

        if (orderRows.isEmpty()) return emptyList()

        val orderItemRows = SupabaseClientProvider.client.from("order_items")
            .select {
                order("id", SortOrder.ASCENDING)
            }
            .decodeList<OrderItemRow>()

        val productsById = getProducts().associateBy { it.id }
        val customersById = SupabaseClientProvider.client.from("customers")
            .select()
            .decodeList<CustomerRow>()
            .associate { it.id to Customer(id = it.id, name = it.name, isAdmin = it.isAdmin) }

        val itemsByOrderId = orderItemRows.groupBy { it.orderId }

        return orderRows.mapNotNull { orderRow ->
            val customer = customersById[orderRow.customerId]
                ?: Customer(id = orderRow.customerId, name = "User #${orderRow.customerId}")

            val cartItems = itemsByOrderId[orderRow.id].orEmpty().map { itemRow ->
                val baseProduct = productsById[itemRow.productId]
                val productSnapshot = if (baseProduct != null) {
                    baseProduct.copy(price = itemRow.unitPrice)
                } else {
                    Product(
                        id = itemRow.productId,
                        name = "Product #${itemRow.productId}",
                        category = "Unknown",
                        price = itemRow.unitPrice
                    )
                }
                CartItem(product = productSnapshot, quantity = itemRow.quantity)
            }

            if (cartItems.isEmpty()) return@mapNotNull null

            Order(
                id = orderRow.id,
                customer = customer,
                items = cartItems,
                discountPercent = orderRow.discountPercent,
                initialStatus = OrderStatus.valueOf(orderRow.status)
            )
        }
    }

    suspend fun changeOrderStatus(order: Order, nextStatus: OrderStatus) {
        requireCustomer()
        order.changeStatus(nextStatus)
        SupabaseClientProvider.client.from("orders")
            .update(OrderStatusUpdate(status = nextStatus.name)) {
                filter {
                    eq("id", order.id)
                }
            }
    }

    @Serializable
    private data class CustomerRow(
        val id: Int,
        val name: String,
        val password: String = "",
        @SerialName("is_admin") val isAdmin: Boolean = false
    )

    @Serializable
    private data class ProductRow(
        val id: Int,
        val name: String,
        val category: String,
        val price: Double
    )

    @Serializable
    private data class NewProductInsert(
        val name: String,
        val category: String,
        val price: Double
    )

    @Serializable
    private data class CartItemRow(
        @SerialName("customer_id") val customerId: Int,
        @SerialName("product_id") val productId: Int,
        val quantity: Int
    )

    @Serializable
    private data class OrderRow(
        val id: Int,
        @SerialName("customer_id") val customerId: Int,
        val status: String,
        @SerialName("discount_percent") val discountPercent: Double = 0.0
    )

    @Serializable
    private data class NewOrderInsert(
        @SerialName("customer_id") val customerId: Int,
        val status: String,
        @SerialName("discount_percent") val discountPercent: Double
    )

    @Serializable
    private data class OrderStatusUpdate(
        val status: String
    )

    @Serializable
    private data class OrderItemRow(
        val id: Int,
        @SerialName("order_id") val orderId: Int,
        @SerialName("product_id") val productId: Int,
        val quantity: Int,
        @SerialName("unit_price") val unitPrice: Double
    )

    @Serializable
    private data class NewOrderItemInsert(
        @SerialName("order_id") val orderId: Int,
        @SerialName("product_id") val productId: Int,
        val quantity: Int,
        @SerialName("unit_price") val unitPrice: Double
    )
}
