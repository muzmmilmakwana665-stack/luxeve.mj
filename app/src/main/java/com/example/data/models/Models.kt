package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

data class Product(
    val id: String,
    val title: String,
    val category: String,
    val price: Double,
    val description: String,
    val imageUrls: List<String>, // List of product representation urls or local codes
    val colors: List<String>, // List of Hex strings or color names, e.g., "#000000" (Black), "#FFFFFF" (White)
    val sizes: List<String> = listOf("S", "M", "L", "XL", "XXL"),
    val tag: String? = null, // e.g., "LIMITED DROP", "BEST SELLER", "NEW ARRIVAL"
    val rating: Float = 4.5f,
    val reviewsCount: Int = 12,
    val isCustomizable: Boolean = false
) : Serializable

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val title: String,
    val price: Double,
    val imageUrl: String,
    val size: String,
    val color: String,
    val quantity: Int = 1,
    // Customization fields
    val isCustom: Boolean = false,
    val customText: String = "",
    val customTextColor: String = "#FFFFFF",
    val customTextFont: String = "Default",
    val customTextSize: Float = 24f
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey val productId: String,
    val title: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val tag: String? = null
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val id: String, // e.g., "TC-84920"
    val timestamp: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val promoApplied: String? = null,
    val status: String, // "Processing", "Printing", "Shipped", "Delivered"
    val itemsJson: String, // Serialized list of items
    val deliveryAddress: String = "123 Streetwear Ave, NY 10001",
    val trackingHistoryJson: String // History of status changes with timestamps
)

// In-memory highly premium and realistic streetwear / minimalist / Vintage POD catalog
object ProductCatalog {
    val products = listOf(
        Product(
            id = "min-01",
            title = "CYBERPUNK NEON DRIFT",
            category = "Streetwear",
            price = 39.99,
            description = "Heavyweight 240GSM cotton luxury t-shirt. Oversized drop-shoulder streetwear fit featuring cyber-grid high-density printing that stands out in ultraviolet light.",
            imageUrls = listOf("black_shirt", "neon_print"),
            colors = listOf("#000000", "#FFFFFF", "#CCFF00"), // Black, White, Volt
            tag = "LIMITED DROP",
            rating = 4.9f,
            reviewsCount = 42
        ),
        Product(
            id = "min-02",
            title = "TOKYO MIDNIGHT SHADOW",
            category = "Streetwear",
            price = 34.99,
            description = "Inspired by Tokyo night alleyways. Kanji graphics overlaying neon wireframes. Screen-printed with eco-friendly premium water-based inks for a ultra-soft hand feel.",
            imageUrls = listOf("charcoal_shirt", "tokyo_print"),
            colors = listOf("#1E1E1E", "#FFFFFF", "#FF0055"), // Charcoal, White, Hot Pink
            tag = "BEST SELLER",
            rating = 4.8f,
            reviewsCount = 108
        ),
        Product(
            id = "min-03",
            title = "SABR / GRAVITY (صبر)",
            category = "Urdu",
            price = 29.99,
            description = "Minimalist Urdu typographic art representing 'Sabr' (Patience). Beautiful bespoke calligraphy screenprinted on ultra-premium combed ringspun t-shirt.",
            imageUrls = listOf("white_shirt", "urdu_sabr"),
            colors = listOf("#FFFFFF", "#000000", "#8E8E93"), // White, Black, Gray
            tag = "NEW ARRIVAL",
            rating = 5.0f,
            reviewsCount = 18
        ),
        Product(
            id = "min-04",
            title = "VINTAGE CASSETTE DREAMS",
            category = "Vintage",
            price = 32.99,
            description = "Faded retro graphic print of an 80s tape recorder. Distressed washed texture for an authentic vintage thrashed feel. 100% organic custom-dyed cotton.",
            imageUrls = listOf("faded_black_shirt", "retro_cassette"),
            colors = listOf("#2B2B2A", "#E5E5EA", "#F5A623"), // Faded Black, Off-White, Retro Gold
            tag = "VINTAGE",
            rating = 4.7f,
            reviewsCount = 65
        ),
        Product(
            id = "min-05",
            title = "THE MINIMALIST SINE WAVE",
            category = "Minimal",
            price = 27.99,
            description = "Perfect visual representation of simplicity. A single embroidered white sine wave across the chest. Boxy modern streetwear silhouette with side slits.",
            imageUrls = listOf("black_shirt", "sine_wave"),
            colors = listOf("#000000", "#1C1C1E", "#FFFFFF"),
            tag = "MINIMAL",
            rating = 4.6f,
            reviewsCount = 31
        ),
        Product(
            id = "min-06",
            title = "COFFEE AND COMPILER ERROR",
            category = "Funny",
            price = 28.99,
            description = "A comical take on developer life. Highly relatable code humor beautifully laid out in a vintage badge design. The perfect gift for software engineers.",
            imageUrls = listOf("navy_shirt", "funny_compiler"),
            colors = listOf("#0F172A", "#FFFFFF", "#EF4444"), // Navy, White, Red
            tag = "BEST SELLER",
            rating = 4.9f,
            reviewsCount = 89
        ),
        Product(
            id = "min-07",
            title = "JANOON (جنون - PASSION)",
            category = "Urdu",
            price = 29.99,
            description = "Bold, modern Urdu calligraphic expression representing 'Janoon' (unbridled passion). Ideal for those who wear their heart and heritage on their sleeve.",
            imageUrls = listOf("black_shirt", "urdu_passion"),
            colors = listOf("#000000", "#FFFFFF", "#FF3B30"), // Black, White, Red
            tag = "POPULAR",
            rating = 4.8f,
            reviewsCount = 27
        ),
        Product(
            id = "min-08",
            title = "RETRO FUTURE GRID",
            category = "Vintage",
            price = 33.99,
            description = "80s outrun vaporwave wireframe sun. Neon-glowing color gradients screen-printed over custom garment-dyed ash gray structured heavy t-shirt.",
            imageUrls = listOf("ash_gray_shirt", "retro_grid"),
            colors = listOf("#8E8E93", "#FFFFFF", "#AF52DE"), // Gray, White, Purple
            tag = "LIMITED DROP",
            rating = 4.5f,
            reviewsCount = 14
        )
    )

    fun getByCategory(category: String): List<Product> {
        if (category.equals("All", ignoreCase = true)) return products
        return products.filter { it.category.equals(category, ignoreCase = true) }
    }
}
