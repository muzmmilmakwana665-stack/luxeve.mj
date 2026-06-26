package com.example.data.repository

import com.example.data.local.CartDao
import com.example.data.local.WishlistDao
import com.example.data.local.OrderDao
import com.example.data.models.CartItem
import com.example.data.models.WishlistItem
import com.example.data.models.Order
import com.example.data.models.Product
import com.example.data.models.ProductCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class ThreadCraftRepository(
    private val cartDao: CartDao,
    private val wishlistDao: WishlistDao,
    private val orderDao: OrderDao
) {
    // Products Catalog Access
    fun getProducts(): List<Product> = ProductCatalog.products
    fun getProductById(id: String): Product? = ProductCatalog.products.find { it.id == id }
    fun getProductsByCategory(category: String): List<Product> = ProductCatalog.getByCategory(category)

    // Shopping Cart Reactive Flow & Actions
    val cartItems: Flow<List<CartItem>> = cartDao.getAllCartItems()

    suspend fun addToCart(item: CartItem) {
        cartDao.insertCartItem(item)
    }

    suspend fun removeFromCart(item: CartItem) {
        cartDao.deleteCartItem(item)
    }

    suspend fun updateCartQuantity(id: Int, quantity: Int) {
        if (quantity <= 0) {
            // Remove item instead of zero quantity
            // Since we need the full CartItem, we can't delete directly without it or we delete via SQL query.
            // Let's keep it simple: if quantity is updated, save it. We'll handle removal in the ViewModel.
        } else {
            cartDao.updateQuantity(id, quantity)
        }
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // Wishlist Reactive Flow & Actions
    val wishlistItems: Flow<List<WishlistItem>> = wishlistDao.getAllWishlist()

    suspend fun addToWishlist(item: WishlistItem) {
        wishlistDao.insertWishlist(item)
    }

    suspend fun removeFromWishlist(productId: String) {
        wishlistDao.deleteWishlist(productId)
    }

    fun isProductWishlisted(productId: String): Flow<Boolean> {
        return wishlistDao.isWishlisted(productId)
    }

    // Orders Reactive Flow & Actions
    val orders: Flow<List<Order>> = orderDao.getAllOrders()

    suspend fun placeOrder(order: Order) {
        orderDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        orderDao.updateOrderStatus(orderId, status)
    }

    suspend fun getOrderById(orderId: String): Order? {
        return orderDao.getOrderById(orderId)
    }
}
