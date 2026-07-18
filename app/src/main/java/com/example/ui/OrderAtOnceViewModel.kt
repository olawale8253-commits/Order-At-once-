package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface GeminiUiState {
    object Idle : GeminiUiState
    object Loading : GeminiUiState
    data class Success(val suggestions: List<GeminiSuggestionResult>) : GeminiUiState
    data class Error(val message: String) : GeminiUiState
}

class OrderAtOnceViewModel : ViewModel() {

    // Main lists
    val storesList: List<Store> = SampleData.stores
    val productsList: List<Product> = SampleData.products
    val combosList: List<com.example.data.MarketplaceCombo> = SampleData.combos

    // Screen navigation / selection states
    private val _selectedCategory = MutableStateFlow<StoreCategory?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedStore = MutableStateFlow<Store?>(null)
    val selectedStore = _selectedStore.asStateFlow()

    // Cart details
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    // Group order mode
    private val _isGroupOrderMode = MutableStateFlow(false)
    val isGroupOrderMode = _isGroupOrderMode.asStateFlow()

    private val _groupContributors = MutableStateFlow<List<GroupContributor>>(emptyList())
    val groupContributors = _groupContributors.asStateFlow()

    private val _groupRoomName = MutableStateFlow<String?>(null)
    val groupRoomName = _groupRoomName.asStateFlow()

    private val _groupRoomCode = MutableStateFlow<String?>(null)
    val groupRoomCode = _groupRoomCode.asStateFlow()

    // Scheduled delivery (null means instant delivery)
    private val _scheduledDeliveryTime = MutableStateFlow<String?>(null)
    val scheduledDeliveryTime = _scheduledDeliveryTime.asStateFlow()

    // Placed orders list (for tracking)
    private val _placedOrders = MutableStateFlow<List<Order>>(emptyList())
    val placedOrders = _placedOrders.asStateFlow()

    // Active order tracking (if tracking a live delivery)
    private val _activeOrder = MutableStateFlow<Order?>(null)
    val activeOrder = _activeOrder.asStateFlow()

    // AI Suggestions UI state
    private val _geminiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val geminiState: StateFlow<GeminiUiState> = _geminiState.asStateFlow()

    // --- Zone based Delivery States ---
    private val _selectedZone = MutableStateFlow("Lekki")
    val selectedZone = _selectedZone.asStateFlow()

    private val _smartBordersEnabled = MutableStateFlow(true)
    val smartBordersEnabled = _smartBordersEnabled.asStateFlow()

    private val _isAutoDetectingArea = MutableStateFlow(false)
    val isAutoDetectingArea = _isAutoDetectingArea.asStateFlow()

    val zonesList = listOf("Yaba", "Bariga", "Lekki", "Ikeja", "Surulere", "Ajah")

    val borderingZonesMap = mapOf(
        "Yaba" to listOf("Yaba", "Bariga"),
        "Bariga" to listOf("Bariga", "Yaba"),
        "Lekki" to listOf("Lekki", "Victoria Island"),
        "Ikeja" to listOf("Ikeja"),
        "Surulere" to listOf("Surulere"),
        "Ajah" to listOf("Ajah")
    )

    private val _zoneWarning = MutableStateFlow<String?>(null)
    val zoneWarning = _zoneWarning.asStateFlow()

    fun showZoneWarning(msg: String?) {
        _zoneWarning.value = msg
    }

    // --- Premium Performance, Caching, and Settings States ---
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _isLightweightMode = MutableStateFlow(false)
    val isLightweightMode = _isLightweightMode.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode = _isOfflineMode.asStateFlow()

    private val _deliveryAddress = MutableStateFlow("Lekki Phase 1, Lagos")
    val deliveryAddress = _deliveryAddress.asStateFlow()

    private val _recentlyViewed = MutableStateFlow<List<Store>>(emptyList())
    val recentlyViewed = _recentlyViewed.asStateFlow()

    private val _activeNotification = MutableStateFlow<String?>(null)
    val activeNotification = _activeNotification.asStateFlow()

    private val _isSkeletonLoading = MutableStateFlow(false)
    val isSkeletonLoading = _isSkeletonLoading.asStateFlow()

    private val _walletBalance = MutableStateFlow(15600.0)
    val walletBalance = _walletBalance.asStateFlow()

    // Job for order status simulation
    private var trackingJob: Job? = null

    init {
        // Fast, elegant skeleton loading simulation on app start!
        _isSkeletonLoading.value = true
        viewModelScope.launch {
            delay(1000)
            _isSkeletonLoading.value = false
        }
    }

    fun selectCategory(category: StoreCategory?) {
        _selectedCategory.value = category
        if (category != null && !_isLightweightMode.value) {
            // Elegant speed perception - simulate ultra fast skeleton loading check
            _isSkeletonLoading.value = true
            viewModelScope.launch {
                delay(400)
                _isSkeletonLoading.value = false
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectStore(store: Store?) {
        _selectedStore.value = store
        if (store != null) {
            addRecentlyViewed(store)
            if (!_isLightweightMode.value) {
                _isSkeletonLoading.value = true
                viewModelScope.launch {
                    delay(300)
                    _isSkeletonLoading.value = false
                }
            }
        }
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
        triggerPushNotification(if (_isDarkMode.value) "Dark Mode active! Eye-safe nighttime colors enabled 🌙" else "Day Mode active! Bright sunny colors ☀️")
    }

    fun toggleLightweightMode() {
        _isLightweightMode.value = !_isLightweightMode.value
        triggerPushNotification(if (_isLightweightMode.value) "Lightweight Mode active: Animated frames and heavyweight assets hidden ⚡" else "Full assets & high-end animations active 🎨")
    }

    fun toggleOffline() {
        _isOfflineMode.value = !_isOfflineMode.value
        if (_isOfflineMode.value) {
            triggerPushNotification("No network! Switched to offline cache mode. Showing cached stores and menus. 📦")
        } else {
            triggerPushNotification("Online mode synchronized! Cache updated with latest Lekki/Lagos options.")
        }
    }

    fun triggerPushNotification(msg: String) {
        _activeNotification.value = msg
        viewModelScope.launch {
            delay(4000)
            if (_activeNotification.value == msg) {
                _activeNotification.value = null
            }
        }
    }

    fun dismissNotification() {
        _activeNotification.value = null
    }

    fun addRecentlyViewed(store: Store) {
        val current = _recentlyViewed.value.filter { it.id != store.id }.toMutableList()
        current.add(0, store)
        if (current.size > 5) {
            current.removeAt(current.size - 1)
        }
        _recentlyViewed.value = current
    }

    fun changeDeliveryAddress(newAddress: String, extraFee: Double) {
        _deliveryAddress.value = newAddress
        triggerPushNotification("Address changed to: $newAddress successfully. Rider rerouting!")
        
        // Dynamic recalculation of order if tracking
        val order = _activeOrder.value
        if (order != null && order.currentStep < OrderStepStatus.PICKUP_COMPLETED) {
            val updatedOrder = order.copy(
                deliveryFee = order.deliveryFee + extraFee,
                totalAmount = order.totalAmount + extraFee,
                estimatedMinutesRemaining = order.estimatedMinutesRemaining + 5
            )
            _activeOrder.value = updatedOrder
            
            val updatedHistory = _placedOrders.value.map {
                if (it.id == order.id) updatedOrder else it
            }
            _placedOrders.value = updatedHistory
        }
    }

    fun selectZoneAndCheckCart(newZone: String, forceClearCart: Boolean = false): Boolean {
        if (_cartItems.value.isEmpty() || forceClearCart) {
            _selectedZone.value = newZone
            _deliveryAddress.value = "$newZone, Lagos"
            if (forceClearCart) {
                clearCart()
            }
            triggerPushNotification("Area changed to $newZone! Stores updated for nearby local orders 🚀")
            return true
        }

        // Check if existing items in cart belong to stores inside the new zone
        val allowedZones = if (_smartBordersEnabled.value) {
            borderingZonesMap[newZone] ?: listOf(newZone)
        } else {
            listOf(newZone)
        }

        val hasExternalItem = _cartItems.value.any { item ->
            val store = storesList.firstOrNull { it.id == item.product.storeId }
            store != null && store.deliveryZone !in allowedZones
        }

        if (hasExternalItem) {
            // Needs UI confirmation to clear cart
            return false
        }

        _selectedZone.value = newZone
        _deliveryAddress.value = "$newZone, Lagos"
        triggerPushNotification("Area changed to $newZone successfully!")
        return true
    }

    fun autoDetectZone() {
        _isAutoDetectingArea.value = true
        triggerPushNotification("Acquiring GPS coordinates... Finding optimal Lagos delivery hub 🛰️")
        viewModelScope.launch {
            delay(1500)
            _isAutoDetectingArea.value = false
            // Randomly pick a new zone from Yaba, Lekki, Ikeja and clear cart if needed
            val pickedLoc = listOf("Yaba", "Lekki", "Ikeja").random()
            selectZoneAndCheckCart(pickedLoc, forceClearCart = true)
            triggerPushNotification("GPS Lock: Automatically detected current area as $pickedLoc 📍")
        }
    }

    fun toggleSmartBorders() {
        _smartBordersEnabled.value = !_smartBordersEnabled.value
        if (_smartBordersEnabled.value) {
            triggerPushNotification("Smart Borders Active: Allowed bordering areas for optimal deliveries 🌐")
        } else {
            triggerPushNotification("Strict Zones: Showing strictly exact selected area stores.")
        }
    }

    fun validateAndAddToCart(product: Product, addedBy: String = "Me"): String? {
        val store = storesList.firstOrNull { it.id == product.storeId } ?: return "Store not found."
        
        // Also check that ALL stores in cart are from the SAME zone (and optionally bordering)
        val currentZone = _selectedZone.value
        val allowedZones = if (_smartBordersEnabled.value) {
            borderingZonesMap[currentZone] ?: listOf(currentZone)
        } else {
            listOf(currentZone)
        }

        if (store.deliveryZone !in allowedZones) {
            return "This store is outside your selected delivery area (${currentZone}). To order from this store, start a new order for ${store.deliveryZone}."
        }

        // Further constraint: ALL stores in the cart must be in the same zone of the first store
        val distinctStoresInCart = getDistinctStoresInCart()
        if (distinctStoresInCart.isNotEmpty()) {
            val firstStoreZone = distinctStoresInCart.first().deliveryZone
            if (store.deliveryZone != firstStoreZone) {
                return "ORDER AT ONCE rule: You can only combine orders from stores within the SAME area. ${store.name} is in ${store.deliveryZone}, but your cart has items from ${firstStoreZone}."
            }
        }

        // Success!
        addToCart(product, addedBy)
        return null
    }

    fun oneTapReorder(store: Store) {
        val storeProducts = productsList.filter { it.storeId == store.id }
        if (storeProducts.isNotEmpty()) {
            addToCart(storeProducts.first())
            triggerPushNotification("One-Tap Reordered: ${storeProducts.first().name} added!")
        }
    }

    // --- Cart Actions ---
    fun addToCart(product: Product, addedBy: String = "Me") {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id && it.addedBy == addedBy }
        if (index != -1) {
            current[index] = current[index].copy(quantity = current[index].quantity + 1)
        } else {
            current.add(CartItem(product, 1, addedBy))
        }
        _cartItems.value = current
        
        // Refresh suggestions asynchronously whenever items are added or removed to keep AI alive!
        loadSmartSuggestions()
    }

    fun removeFromCart(product: Product, addedBy: String = "Me") {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id && it.addedBy == addedBy }
        if (index != -1) {
            if (current[index].quantity > 1) {
                current[index] = current[index].copy(quantity = current[index].quantity - 1)
            } else {
                current.removeAt(index)
            }
        }
        _cartItems.value = current
        loadSmartSuggestions()
    }

    fun updateCartQuantity(product: Product, quantity: Int, addedBy: String = "Me") {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id && it.addedBy == addedBy }
        if (index != -1) {
            if (quantity <= 0) {
                current.removeAt(index)
            } else {
                current[index] = current[index].copy(quantity = quantity)
            }
            _cartItems.value = current
            loadSmartSuggestions()
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _isGroupOrderMode.value = false
        _groupContributors.value = emptyList()
        _geminiState.value = GeminiUiState.Idle
    }

    // --- Multi-store Pricing Logic (The core feature!) ---
    // Why pay separate shipping? We charge a combined fee with custom discounts!
    fun getDistinctStoresInCart(): List<Store> {
        val storeIds = _cartItems.value.map { it.product.storeId }.distinct()
        return storesList.filter { it.id in storeIds }
    }

    fun getCartSubtotal(): Double {
        return _cartItems.value.sumOf { it.product.price * it.quantity }
    }

    fun getDeliveryFee(): Double {
        val distinctStores = getDistinctStoresInCart()
        if (distinctStores.isEmpty()) return 0.0
        
        // Single rider delivery discount! Max shipping is the highest base store fee
        // + 200 Naira for each additional store (for rider's extra stop logistics reward)
        val baseFee = distinctStores.maxOfOrNull { it.baseDeliveryFee } ?: 500.0
        val extraStoresCount = maxOf(0, distinctStores.size - 1)
        val extraStopFee = extraStoresCount * 250.0
        
        return baseFee + extraStopFee
    }

    fun getTotalCost(): Double {
        return getCartSubtotal() + getDeliveryFee() + getServiceCharge()
    }

    fun getServiceCharge(): Double {
        val distinctStores = getDistinctStoresInCart()
        if (distinctStores.isEmpty()) return 0.0
        // Standard service charge: 150 Naira base + 100 Naira per unique store Stop
        return 150.0 + (distinctStores.size * 100.0)
    }

    fun getCombinedDeliverySavings(): Double {
        val distinctStores = getDistinctStoresInCart()
        if (distinctStores.size <= 1) return 0.0
        // Separate delivery fees they would have paid:
        val separateFeesSum = distinctStores.sumOf { it.baseDeliveryFee }
        val combinedFee = getDeliveryFee()
        // Shipping savings + combined service charge savings (around 150 Naira per added store)
        val logisticsSavings = separateFeesSum - combinedFee
        val serviceSavings = maxOf(0.0, (distinctStores.size - 1) * 150.0)
        return logisticsSavings + serviceSavings
    }

    // --- Group Order Features ---
    fun startGroupOrder() {
        _isGroupOrderMode.value = true
        _groupRoomName.value = "General Hangout"
        _groupRoomCode.value = "PARTY-${_selectedZone.value.uppercase()}-${(1000..9999).random()}"
        _groupContributors.value = listOf(
            GroupContributor("Me (Host)", "0xFF0A5C36", emptyList())
        )
    }

    fun createGroupPartyRoom(roomName: String, theme: String) {
        _isGroupOrderMode.value = true
        _groupRoomName.value = "$roomName ($theme)"
        _groupRoomCode.value = "PARTY-${_selectedZone.value.uppercase()}-${(1000..9999).random()}"
        _groupContributors.value = listOf(
            GroupContributor("Me (Host)", "0xFF0A5C36", emptyList())
        )
        triggerPushNotification("Group Lounge: '$roomName' launched! Share code ${_groupRoomCode.value} with friends 🥳")
    }

    fun addGroupFriendItem(friendName: String, product: Product) {
        // Ensure friend exists
        val contributors = _groupContributors.value.toMutableList()
        var friendIndex = contributors.indexOfFirst { it.name.lowercase() == friendName.lowercase() }
        if (friendIndex == -1) {
            contributors.add(GroupContributor(friendName, getRandomAvatarColor(), emptyList()))
            friendIndex = contributors.size - 1
        }
        
        // Add item under their bucket in cart too!
        addToCart(product, addedBy = friendName)
        
        // Synchronize contributor list
        syncContributorsWithCart()
    }

    private fun syncContributorsWithCart() {
        val itemsGroupByAdded = _cartItems.value.groupBy { it.addedBy }
        val updatedContributors = _groupContributors.value.map { contributor ->
            val itemsForUser = itemsGroupByAdded[contributor.name] ?: emptyList()
            contributor.copy(items = itemsForUser)
        }.toMutableList()

        // If there are newly added names in cart from friends
        for ((addedBy, items) in itemsGroupByAdded) {
            if (updatedContributors.none { it.name == addedBy }) {
                updatedContributors.add(GroupContributor(addedBy, getRandomAvatarColor(), items))
            }
        }
        _groupContributors.value = updatedContributors
    }

    private fun getRandomAvatarColor(): String {
        val colors = listOf("0xFFFE6B01", "0xFF2196F3", "0xFF9C27B0", "0xFFFF9800", "0xFFE91E63", "0xFF4CAF50")
        return colors.random()
    }

    fun getBillSplitBreakdown(): Map<String, Double> {
        val itemsByOwner = _cartItems.value.groupBy { it.addedBy }
        val deliveryShare = getDeliveryFee() / maxOf(1, _groupContributors.value.size)
        val serviceShare = getServiceCharge() / maxOf(1, _groupContributors.value.size)

        val result = mutableMapOf<String, Double>()
        _groupContributors.value.forEach { contributor ->
            val subtotal = (itemsByOwner[contributor.name] ?: emptyList()).sumOf { it.product.price * it.quantity }
            result[contributor.name] = subtotal + deliveryShare + serviceShare
        }
        return result
    }

    // --- Scheduled Delivery Selection ---
    fun scheduleDeliveryFor(timeString: String?) {
        _scheduledDeliveryTime.value = timeString
    }

    // --- Active Order Tracking & Simulation ---
    fun placeOrder() {
        val distinctStores = getDistinctStoresInCart()
        if (_cartItems.value.isEmpty()) return

        // Create Rider
        val rider = Rider(
            name = listOf("Tunde Balogun", "Chidi Okafor", "Babajide Alao", "Efe Efosa").random(),
            vehicleNumber = "LA-052-COK",
            rating = 4.8,
            phoneNumber = "+234 812 345 6789"
        )

        val newOrder = Order(
            items = _cartItems.value.toList(),
            totalAmount = getTotalCost(),
            deliveryFee = getDeliveryFee(),
            rider = rider,
            isGroupOrder = _isGroupOrderMode.value,
            groupContributors = _groupContributors.value.toList(),
            scheduledTime = _scheduledDeliveryTime.value,
            currentStep = OrderStepStatus.PREPARING,
            estimatedMinutesRemaining = distinctStores.size * 12,
            progressPercent = 0.12f
        )

        _placedOrders.value = _placedOrders.value + newOrder
        _activeOrder.value = newOrder
        
        triggerPushNotification("Order Accepted! Multi-stop route consolidated for Rider ${rider.name} 🛵")
        
        // Let's run a gorgeous tracking simulation in background
        simulateActiveOrderTracking()
        
        // Empty out cart
        _cartItems.value = emptyList()
        _isGroupOrderMode.value = false
        _groupContributors.value = emptyList()
    }

    private fun simulateActiveOrderTracking() {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            val order = _activeOrder.value ?: return@launch
            val stores = getDistinctStoresInCartForOrder(order)
            val storeNames = if (stores.isEmpty()) "Merchants" else stores.joinToString(" & ") { it.name }
            
            // Step 1: PREPARING (Prepare orders in parallel!)
            delay(8000)
            if (_activeOrder.value == null) return@launch
            val step2Order = _activeOrder.value!!.copy(
                currentStep = OrderStepStatus.RIDER_ARRIVED,
                progressPercent = 0.35f,
                estimatedMinutesRemaining = maxOf(4, _activeOrder.value!!.estimatedMinutesRemaining - 4)
            )
            _activeOrder.value = step2Order
            triggerPushNotification("Rider assigned! Babajide packed orders at fast-food joints 🍳")

            // Step 2: Rider is picking up
            delay(10000)
            if (_activeOrder.value == null) return@launch
            val step3Order = _activeOrder.value!!.copy(
                currentStep = OrderStepStatus.PICKUP_COMPLETED,
                progressPercent = 0.70f,
                estimatedMinutesRemaining = 6
            )
            _activeOrder.value = step3Order
            triggerPushNotification("Dispatched! One rider package is currently on the highway. Rider nearby! ⚡")

            // Step 3: Delivered
            delay(12000)
            if (_activeOrder.value == null) return@launch
            val step4Order = _activeOrder.value!!.copy(
                currentStep = OrderStepStatus.DELIVERED,
                progressPercent = 1.0f,
                estimatedMinutesRemaining = 0
            )
            _activeOrder.value = step4Order
            triggerPushNotification("Delivery completed! Warm package consolidated and split perfectly 🤝")
            
            // Update historical order status as well
            val updatedHistory = _placedOrders.value.map {
                if (it.id == order.id) step4Order else it
            }
            _placedOrders.value = updatedHistory
        }
    }

    fun getDistinctStoresInCartForOrder(order: Order): List<Store> {
        val storeIds = order.items.map { it.product.storeId }.distinct()
        return storesList.filter { it.id in storeIds }
    }

    fun cancelActiveTracking() {
        trackingJob?.cancel()
        _activeOrder.value = null
    }

    // --- Gemini AI Suggestions Engine ---
    fun loadSmartSuggestions() {
        val items = _cartItems.value
        if (items.isEmpty()) {
            _geminiState.value = GeminiUiState.Idle
            return
        }

        _geminiState.value = GeminiUiState.Loading
        viewModelScope.launch {
            try {
                val suggestions = GeminiService.getSmartSuggestions(items)
                val currentZone = _selectedZone.value
                val allowedZones = if (_smartBordersEnabled.value) {
                    borderingZonesMap[currentZone] ?: listOf(currentZone)
                } else {
                    listOf(currentZone)
                }
                
                val filtered = suggestions.filter { sug ->
                    val store = storesList.firstOrNull { 
                        it.name.lowercase().contains(sug.storeName.lowercase()) || 
                        sug.storeName.lowercase().contains(it.name.lowercase()) 
                    }
                    store == null || store.deliveryZone in allowedZones
                }
                
                _geminiState.value = GeminiUiState.Success(filtered)
            } catch (e: Exception) {
                _geminiState.value = GeminiUiState.Error(e.message ?: "Could not load AI recommendations.")
            }
        }
    }

    fun addSuggestedProductToCart(storeName: String, productName: String): String? {
        // Try to match in sample data or create on-the-fly compatible combo product!
        val existingProduct = productsList.firstOrNull { 
            it.storeName.lowercase() == storeName.lowercase() && it.name.lowercase() == productName.lowercase()
        }

        if (existingProduct != null) {
            return validateAndAddToCart(existingProduct, "Me")
        } else {
            // Find store to get proper storeId
            val matchedStore = storesList.firstOrNull { it.name.lowercase() == storeName.lowercase() }
            val storeId = matchedStore?.id ?: "drinks_ng"
            val dummyProduct = Product(
                id = "ai_${productName.lowercase().replace(" ", "_")}",
                storeId = storeId,
                storeName = storeName,
                name = productName,
                description = "AI Smart Recommended addition for combined multi-stop rider savings.",
                price = 1200.0,
                category = "AI Specials"
            )
            return validateAndAddToCart(dummyProduct, "Me")
        }
    }

    fun getLiveCombosForZone(zone: String): List<LiveCombo> {
        val isYabaOrBariga = zone.lowercase() == "yaba" || zone.lowercase() == "bariga"
        val isLekkiOrAjah = zone.lowercase() == "lekki" || zone.lowercase() == "ajah"
        
        val listRefuel = productsList.filter { it.storeId == "chicken_republic" || it.id.startsWith("chicken_") }
        val listJollof = productsList.filter { it.storeId == "the_place" || it.id.startsWith("the_place_") }
        val listDrinks = productsList.filter { it.storeId == "drinks_ng" || it.id.startsWith("drinks_ng_") }
        val listMeds = productsList.filter { it.storeId == "medplus" || it.id.startsWith("medplus_") }
        val listPizza = productsList.filter { it.storeId == "dominos" || it.id.startsWith("dominos_") }
        
        val pRefuel = listRefuel.firstOrNull() ?: productsList[0]
        val pJollof = listJollof.firstOrNull() ?: (if (productsList.size > 1) productsList[1] else productsList[0])
        val pChapman = listDrinks.firstOrNull { it.name.contains("Chapman") } ?: listDrinks.firstOrNull() ?: productsList[0]
        val pCokePack = listDrinks.firstOrNull { it.name.contains("Coca-Cola") } ?: listDrinks.firstOrNull() ?: productsList[0]
        val pPanadol = listMeds.firstOrNull() ?: productsList[0]
        val pPizza = listPizza.firstOrNull() ?: productsList[0]
        
        val combos = mutableListOf<LiveCombo>()
        
        if (isYabaOrBariga) {
            combos.add(
                LiveCombo(
                    id = "yaba_perfect_1",
                    title = "Tech Bro All-Nighter",
                    description = "${pRefuel.name} matched with ultra cold ${pChapman.name}.",
                    price = 3100.0,
                    originalPrice = 4300.0,
                    savings = 1200.0,
                    products = listOf(pRefuel, pChapman),
                    tag = "Tech Bro Fuel ⚡",
                    category = "perfect_match"
                )
            )
            combos.add(
                LiveCombo(
                    id = "yaba_perfect_2",
                    title = "Unilag Fast Lunch",
                    description = "${pJollof.name} paired with quick crispy appetizers and drinks.",
                    price = 3300.0,
                    originalPrice = 4600.0,
                    savings = 1300.0,
                    products = listOf(pJollof, pRefuel),
                    tag = "Student Budget 🎓",
                    category = "perfect_match"
                )
            )
            combos.add(
                LiveCombo(
                    id = "yaba_community_1",
                    title = "Yaba Shawarma + Smoothie Pack",
                    description = "Chili smoked chicken wraps paired with active protein energy mixers.",
                    price = 4500.0,
                    originalPrice = 5800.0,
                    savings = 1300.0,
                    products = listOf(pJollof, pChapman),
                    tag = "Ordered by 142 students last 2 hours 🔥",
                    category = "hot_trending"
                )
            )
            combos.add(
                LiveCombo(
                    id = "yaba_community_2",
                    title = "Friday Tech-Hub Overdrive",
                    description = "Consolidated giant double-stop fast carbs & hydration sips.",
                    price = 8500.0,
                    originalPrice = 11200.0,
                    savings = 2700.0,
                    products = listOf(pPizza, pChapman),
                    tag = "Trending Hot Order Yaba 🔥",
                    category = "hot_trending"
                )
            )
            combos.add(
                LiveCombo(
                    id = "yaba_night_1",
                    title = "Study Night Turbo Pack",
                    description = "${pJollof.name} (The Place) + ${pChapman.name} (Drinks.ng) + ${pPanadol.name} (Medplus) for exam prep.",
                    price = 4100.0,
                    originalPrice = 5750.0,
                    savings = 1650.0,
                    products = listOf(pJollof, pChapman, pPanadol),
                    tag = "Study Night 📚",
                    category = "build_your_night"
                )
            )
            combos.add(
                LiveCombo(
                    id = "yaba_night_2",
                    title = "Hostel Movie Night Chill",
                    description = "Hot pepperoni pizza paired with multiple chilled coke sips.",
                    price = 7800.0,
                    originalPrice = 9800.0,
                    savings = 2000.0,
                    products = listOf(pPizza, pCokePack),
                    tag = "Movie Night 🎬",
                    category = "build_your_night"
                )
            )
        } else if (isLekkiOrAjah) {
            combos.add(
                LiveCombo(
                    id = "lekki_perfect_1",
                    title = "Admiralty Cinema Cravings",
                    description = "Mega pizza feast topped with sweet standard sodas for home layout shows.",
                    price = 7900.0,
                    originalPrice = 10400.0,
                    savings = 2500.0,
                    products = listOf(pPizza, pCokePack),
                    tag = "Luxury Dining 👑",
                    category = "perfect_match"
                )
            )
            combos.add(
                LiveCombo(
                    id = "lekki_perfect_2",
                    title = "Waterfront Wellness Boost",
                    description = "${pPanadol.name} (Medplus) alongside pure vitamin booster tablets.",
                    price = 4200.0,
                    originalPrice = 5500.0,
                    savings = 1300.0,
                    products = listOf(pPanadol, pCokePack),
                    tag = "Waterfront Fitness 🏃‍♂️",
                    category = "perfect_match"
                )
            )
            combos.add(
                LiveCombo(
                    id = "lekki_community_1",
                    title = "Yacht Sunset Pre-Drinks",
                    description = "Consolidated mocktails and party cups delivered under single-rider dispatch speeds.",
                    price = 12500.0,
                    originalPrice = 15800.0,
                    savings = 3300.0,
                    products = listOf(pPizza, pCokePack),
                    tag = "Ordered by 84 groups last 3h 🔥",
                    category = "hot_trending"
                )
            )
            combos.add(
                LiveCombo(
                    id = "lekki_night_1",
                    title = "Date Night Candlelight Escape",
                    description = "${pJollof.name} (The Place) paired with cold premium mocktails.",
                    price = 4500.0,
                    originalPrice = 6100.0,
                    savings = 1600.0,
                    products = listOf(pJollof, pChapman),
                    tag = "Date Night 🕯️",
                    category = "build_your_night"
                )
            )
            combos.add(
                LiveCombo(
                    id = "lekki_night_2",
                    title = "Movie Night Luxury Bundle",
                    description = "Pizza + Popcorn + elite sodas combined to watch blockbusters.",
                    price = 8500.0,
                    originalPrice = 10800.0,
                    savings = 2300.0,
                    products = listOf(pPizza, pCokePack),
                    tag = "Movie Night 🎬",
                    category = "build_your_night"
                )
            )
        } else {
            combos.add(
                LiveCombo(
                    id = "fallback_perfect_1",
                    title = "Standard Happy Hour",
                    description = "${pRefuel.name} with chilled coke cases to enjoy premium fast meals.",
                    price = 3300.0,
                    originalPrice = 4300.0,
                    savings = 1000.0,
                    products = listOf(pRefuel, pChapman),
                    tag = "Standard Hub Deal 🤝",
                    category = "perfect_match"
                )
            )
            combos.add(
                LiveCombo(
                    id = "fallback_community_1",
                    title = "Workers Lunch Consolidator",
                    description = "${pJollof.name} with refreshing sodas to beat the Lagos heat.",
                    price = 4200.0,
                    originalPrice = 5800.0,
                    savings = 1600.0,
                    products = listOf(pJollof, pCokePack),
                    tag = "Trending Office Deal 💼",
                    category = "hot_trending"
                )
            )
            combos.add(
                LiveCombo(
                    id = "fallback_night_1",
                    title = "Midweek Relax Experience",
                    description = "${pPizza.name} and chilled sips to unwind from working stress.",
                    price = 7400.0,
                    originalPrice = 9600.0,
                    savings = 2200.0,
                    products = listOf(pPizza, pChapman),
                    tag = "Relax Night 🍷",
                    category = "build_your_night"
                )
            )
        }
        return combos
    }

    fun addLiveComboToCart(combo: LiveCombo) {
        var hasAddedAny = false
        combo.products.forEach { p ->
            val err = validateAndAddToCart(p)
            if (err == null) {
                hasAddedAny = true
            }
        }
        if (hasAddedAny) {
            triggerPushNotification("Live Combo '${combo.title}' added to cart! Saved ₦${combo.savings.toInt()} on unified transit! 🏷️")
        }
    }
}

data class LiveCombo(
    val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val originalPrice: Double,
    val savings: Double,
    val products: List<com.example.data.Product>,
    val tag: String,
    val category: String
)
