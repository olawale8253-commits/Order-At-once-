package com.example.data

import java.util.UUID

enum class StoreCategory(val displayName: String, val iconName: String) {
    RESTAURANTS("Restaurants", "restaurant"),
    FAST_FOOD("Fast Food", "fastfood"),
    SUPERMARKETS("Supermarkets", "local_grocery_store"),
    PHARMACIES("Pharmacies", "local_pharmacy"),
    ELECTRONICS("Electronics", "devices"),
    DRINKS_SNACKS("Drinks & Snacks", "local_bar"),
    LOCAL_STORES("Local Stores", "storefront")
}

data class Store(
    val id: String,
    val name: String,
    val category: StoreCategory,
    val description: String,
    val rating: Double,
    val waitTimeMin: Int,
    val baseDeliveryFee: Double,
    val primaryColor: String,
    val distanceKm: Double,
    val neighborhood: String,
    val tagLine: String = "Smarter, faster delivery",
    val deliveryZone: String = "Lekki"
)

data class Product(
    val id: String,
    val storeId: String,
    val storeName: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val popular: Boolean = false
)

data class CartItem(
    val product: Product,
    var quantity: Int,
    val addedBy: String = "Me" // Useful for Group Ordering split logic!
)

data class GroupContributor(
    val name: String,
    val avatarColor: String,
    val items: List<CartItem>
)

data class Rider(
    val name: String,
    val vehicleNumber: String,
    val rating: Double,
    val phoneNumber: String,
    val avatarEmoji: String = "🛵"
)

enum class OrderStepStatus {
    PREPARING,
    RIDER_ARRIVED,
    PICKUP_COMPLETED,
    DELIVERED
}

data class OrderTimelineEvent(
    val title: String,
    val description: String,
    val timeString: String,
    val isCompleted: Boolean,
    val isActive: Boolean
)

data class Order(
    val id: String = UUID.randomUUID().toString(),
    val items: List<CartItem>,
    val orderedAt: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val deliveryFee: Double,
    val rider: Rider?,
    val isGroupOrder: Boolean,
    val groupContributors: List<GroupContributor> = emptyList(),
    val scheduledTime: String? = null,
    val currentStep: OrderStepStatus = OrderStepStatus.PREPARING,
    val estimatedMinutesRemaining: Int = 35,
    val progressPercent: Float = 0.15f
)
