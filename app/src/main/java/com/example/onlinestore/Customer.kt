package com.example.onlinestore

data class Customer(
    val id: Int,
    val name: String,
    val isAdmin: Boolean = false
) {
    init {
        require(id > 0) { "Customer ID must be positive" }
        require(name.isNotBlank()) { "Customer name cant be blank" }
    }
}