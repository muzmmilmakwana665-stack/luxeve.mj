package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.models.CartItem
import com.example.data.models.Order
import com.example.data.models.Product
import com.example.data.models.ProductCatalog
import com.example.data.models.WishlistItem
import com.example.data.repository.ThreadCraftRepository
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object Home : Screen()
    data class ProductDetail(val product: Product) : Screen()
    data class CustomDesign(val baseProduct: Product? = null) : Screen()
    object Wishlist : Screen()
    object Cart : Screen()
    object Checkout : Screen()
    data class OrderTracking(val orderId: String) : Screen()
    object Profile : Screen()
    object About : Screen()
}

class ThreadCraftViewModel(application: Application) : AndroidViewModel(application) {

    // Initialize Room DB & Repository
    private val database = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "threadcraft_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = ThreadCraftRepository(
        database.cartDao(),
        database.wishlistDao(),
        database.orderDao()
    )

    // Navigation Backstack implementation
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val backStack = java.util.Stack<Screen>()

    fun navigateTo(screen: Screen) {
        backStack.push(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack() {
        if (!backStack.isEmpty()) {
            _currentScreen.value = backStack.pop()
        } else {
            // Default fallback
            _currentScreen.value = Screen.Home
        }
    }

    // Catalog Browsing & Search States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _filteredProducts = MutableStateFlow<List<Product>>(repository.getProducts())
    val filteredProducts: StateFlow<List<Product>> = _filteredProducts.asStateFlow()

    init {
        // Automatically combine search and categories to update the list
        viewModelScope.launch {
            combine(_searchQuery, _selectedCategory) { query, category ->
                val categoryFiltered = if (category == "All") {
                    repository.getProducts()
                } else {
                    repository.getProductsByCategory(category)
                }

                if (query.isEmpty()) {
                    categoryFiltered
                } else {
                    categoryFiltered.filter {
                        it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
                    }
                }
            }.collect {
                _filteredProducts.value = it
            }
        }

        // Add some mock previous orders if no orders exist, to make the Profile screen feel full and useful!
        viewModelScope.launch {
            repository.orders.collect { existingOrders ->
                if (existingOrders.isEmpty()) {
                    val initialOrder = Order(
                        id = "TC-74931",
                        totalAmount = 74.98,
                        status = "Delivered",
                        promoApplied = "STREET25",
                        itemsJson = "CYBERPUNK NEON DRIFT (M) x1, JANOON (L) x1",
                        trackingHistoryJson = "Order Placed,Printing Complete,Shipped,Delivered",
                        deliveryAddress = "Streetwear Alley, NY 10012"
                    )
                    repository.placeOrder(initialOrder)
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    // Cart and Wishlist Reactive Flows
    val cartItems = repository.cartItems.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val wishlistItems = repository.wishlistItems.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val orders = repository.orders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Cart calculations
    val cartSubtotal: StateFlow<Double> = cartItems
        .map { items -> items.sumOf { it.price * it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _activePromoCode = MutableStateFlow<String?>(null)
    val activePromoCode = _activePromoCode.asStateFlow()

    private val _promoDiscount = MutableStateFlow(0.0)
    val promoDiscount = _promoDiscount.asStateFlow()

    fun applyPromoCode(code: String): Boolean {
        return when (code.uppercase().trim()) {
            "STREET25" -> {
                _activePromoCode.value = "STREET25"
                viewModelScope.launch {
                    cartSubtotal.collect { sub ->
                        _promoDiscount.value = sub * 0.25
                    }
                }
                true
            }
            "FIRSTDROP" -> {
                _activePromoCode.value = "FIRSTDROP"
                _promoDiscount.value = 10.0
                true
            }
            else -> false
        }
    }

    fun removePromoCode() {
        _activePromoCode.value = null
        _promoDiscount.value = 0.0
    }

    // Cart Operations
    fun addToCart(product: Product, size: String, color: String, quantity: Int = 1) {
        viewModelScope.launch {
            val existing = cartItems.value.find { 
                it.productId == product.id && it.size == size && it.color == color && !it.isCustom 
            }
            if (existing != null) {
                repository.updateCartQuantity(existing.id, existing.quantity + quantity)
            } else {
                repository.addToCart(
                    CartItem(
                        productId = product.id,
                        title = product.title,
                        price = product.price,
                        imageUrl = product.imageUrls.firstOrNull() ?: "black_shirt",
                        size = size,
                        color = color,
                        quantity = quantity,
                        isCustom = false
                    )
                )
            }
        }
    }

    fun addCustomToCart(
        productId: String,
        title: String,
        price: Double,
        color: String,
        size: String,
        customText: String,
        customTextColor: String,
        customTextFont: String,
        customTextSize: Float
    ) {
        viewModelScope.launch {
            repository.addToCart(
                CartItem(
                    productId = productId,
                    title = title,
                    price = price,
                    imageUrl = "custom_shirt",
                    size = size,
                    color = color,
                    quantity = 1,
                    isCustom = true,
                    customText = customText,
                    customTextColor = customTextColor,
                    customTextFont = customTextFont,
                    customTextSize = customTextSize
                )
            )
        }
    }

    fun updateQuantity(id: Int, quantity: Int) {
        viewModelScope.launch {
            if (quantity <= 0) {
                val item = cartItems.value.find { it.id == id }
                if (item != null) repository.removeFromCart(item)
            } else {
                repository.updateCartQuantity(id, quantity)
            }
        }
    }

    fun removeFromCart(item: CartItem) {
        viewModelScope.launch {
            repository.removeFromCart(item)
        }
    }

    // Wishlist Operations
    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            val isSaved = wishlistItems.value.any { it.productId == product.id }
            if (isSaved) {
                repository.removeFromWishlist(product.id)
            } else {
                repository.addToWishlist(
                    WishlistItem(
                        productId = product.id,
                        title = product.title,
                        price = product.price,
                        imageUrl = product.imageUrls.firstOrNull() ?: "black_shirt",
                        category = product.category,
                        tag = product.tag
                    )
                )
            }
        }
    }

    fun isWishlisted(productId: String): Boolean {
        return wishlistItems.value.any { it.productId == productId }
    }

    fun removeFromWishlist(productId: String) {
        viewModelScope.launch {
            repository.removeFromWishlist(productId)
        }
    }

    // Design Customizer States & Actions
    private val _customTshirtColor = MutableStateFlow("#000000") // Default Black
    val customTshirtColor = _customTshirtColor.asStateFlow()

    private val _customTshirtText = MutableStateFlow("CHOOSE PATIENCE")
    val customTshirtText = _customTshirtText.asStateFlow()

    private val _customTshirtTextColor = MutableStateFlow("#CCFF00") // Default Neon Green / Volt
    val customTshirtTextColor = _customTshirtTextColor.asStateFlow()

    private val _customTshirtTextFont = MutableStateFlow("Bebas Neue")
    val customTshirtTextFont = _customTshirtTextFont.asStateFlow()

    private val _customTshirtTextSize = MutableStateFlow(24f)
    val customTshirtTextSize = _customTshirtTextSize.asStateFlow()

    private val _customTshirtSize = MutableStateFlow("M")
    val customTshirtSize = _customTshirtSize.asStateFlow()

    private val _geminiPrompt = MutableStateFlow("")
    val geminiPrompt = _geminiPrompt.asStateFlow()

    private val _geminiLoading = MutableStateFlow(false)
    val geminiLoading = _geminiLoading.asStateFlow()

    fun updateCustomColor(hex: String) {
        _customTshirtColor.value = hex
    }

    fun updateCustomText(text: String) {
        _customTshirtText.value = text
    }

    fun updateCustomTextColor(hex: String) {
        _customTshirtTextColor.value = hex
    }

    fun updateCustomTextFont(font: String) {
        _customTshirtTextFont.value = font
    }

    fun updateCustomTextSize(size: Float) {
        _customTshirtTextSize.value = size
    }

    fun updateCustomShirtSize(size: String) {
        _customTshirtSize.value = size
    }

    fun updateGeminiPrompt(prompt: String) {
        _geminiPrompt.value = prompt
    }

    fun triggerGeminiTextGeneration() {
        val prompt = _geminiPrompt.value
        if (prompt.trim().isEmpty()) return

        viewModelScope.launch {
            _geminiLoading.value = true
            val generated = GeminiApiClient.generateSlogan(prompt)
            _customTshirtText.value = generated
            _geminiLoading.value = false
        }
    }

    // Checkout Flow States
    private val _checkoutName = MutableStateFlow("")
    val checkoutName = _checkoutName.asStateFlow()

    private val _checkoutEmail = MutableStateFlow("")
    val checkoutEmail = _checkoutEmail.asStateFlow()

    private val _checkoutAddress = MutableStateFlow("")
    val checkoutAddress = _checkoutAddress.asStateFlow()

    private val _checkoutPaymentMethod = MutableStateFlow("Credit Card")
    val checkoutPaymentMethod = _checkoutPaymentMethod.asStateFlow()

    fun updateCheckoutDetails(name: String, email: String, address: String, payment: String) {
        _checkoutName.value = name
        _checkoutEmail.value = email
        _checkoutAddress.value = address
        _checkoutPaymentMethod.value = payment
    }

    fun completeCheckout(subtotal: Double, discount: Double): String {
        val newOrderId = "TC-" + (10000..99999).random()
        val itemsSummary = cartItems.value.joinToString(", ") {
            "${it.title} (${it.size}) x${it.quantity}"
        }

        val trackingHistory = "Order Placed,Received by Design Studio,Printing (Queued)"

        val newOrder = Order(
            id = newOrderId,
            totalAmount = (subtotal - discount + 5.99), // + $5.99 shipping
            promoApplied = _activePromoCode.value,
            status = "Processing",
            itemsJson = itemsSummary,
            deliveryAddress = _checkoutAddress.value.ifBlank { "123 Streetwear Ave, NY 10001" },
            trackingHistoryJson = trackingHistory
        )

        viewModelScope.launch {
            repository.placeOrder(newOrder)
            repository.clearCart()
            removePromoCode()
        }

        return newOrderId
    }

    // Dynamic mock process for Order Tracking demo
    fun simulateOrderStatusAdvance(orderId: String) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId) ?: return@launch
            val currentStatus = order.status
            val nextStatus = when (currentStatus) {
                "Processing" -> "Printing"
                "Printing" -> "Shipped"
                "Shipped" -> "Delivered"
                else -> "Delivered"
            }

            val nextHistory = when (nextStatus) {
                "Printing" -> "Order Placed,Received by Design Studio,Printing Complete"
                "Shipped" -> "Order Placed,Received by Design Studio,Printing Complete,Shipped via Courier"
                "Delivered" -> "Order Placed,Received by Design Studio,Printing Complete,Shipped via Courier,Delivered To Safe Place"
                else -> order.trackingHistoryJson
            }

            val updatedOrder = order.copy(
                status = nextStatus,
                trackingHistoryJson = nextHistory
            )
            repository.placeOrder(updatedOrder)
        }
    }
}
