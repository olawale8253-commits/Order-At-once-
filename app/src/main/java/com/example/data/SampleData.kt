package com.example.data

object SampleData {
    val stores = listOf(
        Store(
            id = "chicken_republic",
            name = "Chicken Republic Yaba",
            category = StoreCategory.FAST_FOOD,
            description = "Crispy spicy chicken & Nigeria's legendary Refuel meal combos.",
            rating = 4.6,
            waitTimeMin = 15,
            baseDeliveryFee = 600.0,
            primaryColor = "FFF44336",
            distanceKm = 1.2,
            neighborhood = "Sabo, Yaba",
            tagLine = "Chicken Republic Refuel",
            deliveryZone = "Yaba"
        ),
        Store(
            id = "the_place",
            name = "The Place Restaurant Yaba",
            category = StoreCategory.RESTAURANTS,
            description = "Rich local Nigerian meals, Smokey Jollof Rice, Swallow, and Gizzard.",
            rating = 4.5,
            waitTimeMin = 20,
            baseDeliveryFee = 700.0,
            primaryColor = "FFFF9800",
            distanceKm = 1.8,
            neighborhood = "Tejuosho, Yaba",
            tagLine = "Always your place",
            deliveryZone = "Yaba"
        ),
        Store(
            id = "dominos",
            name = "Domino's Pizza Lekki",
            category = StoreCategory.FAST_FOOD,
            description = "Hot cheesy pizzas, chicken wings & premium frozen desserts.",
            rating = 4.7,
            waitTimeMin = 25,
            baseDeliveryFee = 800.0,
            primaryColor = "FF2196F3",
            distanceKm = 2.4,
            neighborhood = "Lekki Phase 1",
            tagLine = "Everything's better with pepperoni",
            deliveryZone = "Lekki"
        ),
        Store(
            id = "hubmart",
            name = "Hubmart Supermarket Lekki",
            category = StoreCategory.SUPERMARKETS,
            description = "Groceries, fresh fruits, bread, personal care, and household materials.",
            rating = 4.4,
            waitTimeMin = 30,
            baseDeliveryFee = 1000.0,
            primaryColor = "FF4CAF50",
            distanceKm = 2.0,
            neighborhood = "Admiralty Way, Lekki",
            tagLine = "The shopping authority",
            deliveryZone = "Lekki"
        ),
        Store(
            id = "medplus",
            name = "Medplus Pharmacy Lekki",
            category = StoreCategory.PHARMACIES,
            description = "Prescription medicines, energy boosters, vitamins & vanity collections.",
            rating = 4.8,
            waitTimeMin = 10,
            baseDeliveryFee = 500.0,
            primaryColor = "FF00BCD4",
            distanceKm = 0.8,
            neighborhood = "Lekki Phase 1",
            tagLine = "Health & Beauty",
            deliveryZone = "Lekki"
        ),
        Store(
            id = "drinks_ng",
            name = "Drinks.ng Outlet Surulere",
            category = StoreCategory.DRINKS_SNACKS,
            description = "Chilled sodas, premium wines, local beers, ice packs & dry gin.",
            rating = 4.5,
            waitTimeMin = 12,
            baseDeliveryFee = 600.0,
            primaryColor = "FF795548",
            distanceKm = 1.5,
            neighborhood = "Bode Thomas, Surulere",
            tagLine = "Get the party started",
            deliveryZone = "Surulere"
        ),
        Store(
            id = "slot",
            name = "SLOT Gadgets Ikeja",
            category = StoreCategory.ELECTRONICS,
            description = "Smartphones, power banks, swift chargers, and visual acoustics.",
            rating = 4.3,
            waitTimeMin = 40,
            baseDeliveryFee = 1200.0,
            primaryColor = "FFE91E63",
            distanceKm = 3.2,
            neighborhood = "Computer Village, Ikeja",
            tagLine = "SLOT is power!",
            deliveryZone = "Ikeja"
        ),
        // Additional stores to populate zones for fantastic multi-store ordering choice:
        Store(
            id = "chicken_republic_ikeja",
            name = "Chicken Republic Ikeja",
            category = StoreCategory.FAST_FOOD,
            description = "Crispy spicy chicken & legendary refuel meals.",
            rating = 4.5,
            waitTimeMin = 15,
            baseDeliveryFee = 600.0,
            primaryColor = "FFF44336",
            distanceKm = 1.0,
            neighborhood = "Ikeja GRA",
            tagLine = "Chicken Republic Refuel",
            deliveryZone = "Ikeja"
        ),
        Store(
            id = "the_place_ikeja",
            name = "The Place Restaurant Ikeja",
            category = StoreCategory.RESTAURANTS,
            description = "Local swallow, smokey rice, and peppered proteins.",
            rating = 4.4,
            waitTimeMin = 22,
            baseDeliveryFee = 700.0,
            primaryColor = "FFFF9800",
            distanceKm = 1.6,
            neighborhood = "Allen Avenue, Ikeja",
            tagLine = "Always your place",
            deliveryZone = "Ikeja"
        ),
        Store(
            id = "medplus_ikeja",
            name = "Medplus Pharmacy Ikeja",
            category = StoreCategory.PHARMACIES,
            description = "Prescription drugs and health boosters.",
            rating = 4.7,
            waitTimeMin = 12,
            baseDeliveryFee = 500.0,
            primaryColor = "FF00BCD4",
            distanceKm = 0.9,
            neighborhood = "Ikeja GRA",
            tagLine = "Health & Beauty",
            deliveryZone = "Ikeja"
        ),
        Store(
            id = "dominos_bariga",
            name = "Domino's Pizza Bariga",
            category = StoreCategory.FAST_FOOD,
            description = "Hot cheesy pizza and baked sides near Unilag.",
            rating = 4.4,
            waitTimeMin = 24,
            baseDeliveryFee = 750.0,
            primaryColor = "FF2196F3",
            distanceKm = 1.5,
            neighborhood = "Unilag Road, Bariga",
            tagLine = "Hot and fresh pizza!",
            deliveryZone = "Bariga"
        ),
        Store(
            id = "chicken_republic_bariga",
            name = "Chicken Republic Bariga",
            category = StoreCategory.FAST_FOOD,
            description = "Crispy chicken meals on a budget.",
            rating = 4.3,
            waitTimeMin = 18,
            baseDeliveryFee = 550.0,
            primaryColor = "FFF44336",
            distanceKm = 1.1,
            neighborhood = "Ladi-Lak, Bariga",
            tagLine = "Spicy deals always",
            deliveryZone = "Bariga"
        ),
        Store(
            id = "the_place_ajah",
            name = "The Place Restaurant Ajah",
            category = StoreCategory.RESTAURANTS,
            description = "Delicious local and continental dishes.",
            rating = 4.5,
            waitTimeMin = 25,
            baseDeliveryFee = 800.0,
            primaryColor = "FFFF9800",
            distanceKm = 2.0,
            neighborhood = "Badore, Ajah",
            tagLine = "Always your place",
            deliveryZone = "Ajah"
        ),
        Store(
            id = "medplus_ajah",
            name = "Medplus Pharmacy Ajah",
            category = StoreCategory.PHARMACIES,
            description = "Trusted family pharmacy and wellness products.",
            rating = 4.6,
            waitTimeMin = 15,
            baseDeliveryFee = 600.0,
            primaryColor = "FF00BCD4",
            distanceKm = 1.2,
            neighborhood = "Ajah Roundabout",
            tagLine = "Wellness in Ajah",
            deliveryZone = "Ajah"
        ),
        Store(
            id = "drinks_ng_yaba",
            name = "Drinks.ng Yaba",
            category = StoreCategory.DRINKS_SNACKS,
            description = "Chilled sodas, wine, beer and ice cubes.",
            rating = 4.6,
            waitTimeMin = 10,
            baseDeliveryFee = 650.0,
            primaryColor = "FF795548",
            distanceKm = 1.4,
            neighborhood = "Sabo, Yaba",
            tagLine = "Get the party started",
            deliveryZone = "Yaba"
        )
    )

    private val baseProducts = listOf(
        // Chicken Republic (Fast Food)
        Product(
            id = "cr_refuel_spicy",
            storeId = "chicken_republic",
            storeName = "Chicken Republic",
            name = "Spicy Refuel Meal",
            description = "Spicy Jollof Rice with 1 piece of Signature Crispy Chicken and Cole Slaw.",
            price = 2400.0,
            category = "Popular Meals",
            popular = true
        ),
        Product(
            id = "cr_citizen_meal",
            storeId = "chicken_republic",
            storeName = "Chicken Republic",
            name = "Citizen Meal (Rice & Chicken)",
            description = "Refuel Jollof or Fried Rice with 2 pieces of Spicy Fried Chicken and a cold drink.",
            price = 3800.0,
            category = "Premium Meals",
            popular = true
        ),
        Product(
            id = "cr_yam_fries",
            storeId = "chicken_republic",
            storeName = "Chicken Republic",
            name = "Yam Fries with Pepper Sauce",
            description = "Crispy fried golden yam slices served with signature spicy hot pepper sauce.",
            price = 1200.0,
            category = "Snacks"
        ),

        // The Place Restaurant
        Product(
            id = "tp_smokey_jollof",
            storeId = "the_place",
            storeName = "The Place Restaurant",
            name = "Special Smokey Jollof Rice",
            description = "Rich authentic party-style smokey jollof rice served with fried plantain (dodo).",
            price = 2500.0,
            category = "Nigerian Specials",
            popular = true
        ),
        Product(
            id = "tp_egusi_swallow",
            storeId = "the_place",
            storeName = "The Place Restaurant",
            name = "Egusi Soup with Pounded Yam",
            description = "Thick, layered egusi soup cooked with local stock fish, served with soft pounded yam.",
            price = 3500.0,
            category = "Nigerian Specials",
            popular = true
        ),
        Product(
            id = "tp_fried_rice_gizzard",
            storeId = "the_place",
            storeName = "The Place Restaurant",
            name = "Fried Rice with Peppered Gizzard",
            description = "Stir-fry seasoned rice loaded with fresh vegetables and chunky spicy gizzard skewers.",
            price = 3200.0,
            category = "Rice Combos"
        ),

        // Domino's Pizza
        Product(
            id = "dom_pep_pizza",
            storeId = "dominos",
            storeName = "Domino's Pizza",
            name = "Mega Pepperoni Feast Pizza",
            description = "Classic tomato base sauce topped with premium pepperoni slices and shredded mozzarella cheese.",
            price = 6500.0,
            category = "Pizzas",
            popular = true
        ),
        Product(
            id = "dom_chicken_suya_pizza",
            storeId = "dominos",
            storeName = "Domino's Pizza",
            name = "Spicy Suya Style Pizza",
            description = "Exclusive sweet suya pepper infused chicken chunks, red onions, and hot pepper sprinkles.",
            price = 6800.0,
            category = "Pizzas",
            popular = true
        ),
        Product(
            id = "dom_garlic_bread",
            storeId = "dominos",
            storeName = "Domino's Pizza",
            name = "Stuffed Cheesy Garlic Bread",
            description = "Warm fresh baked baguette stuffed with special garlic butter-mozzarella mixture.",
            price = 1800.0,
            category = "Sides"
        ),

        // Hubmart Supermarket
        Product(
            id = "hub_cornflakes",
            storeId = "hubmart",
            storeName = "Hubmart Supermarket",
            name = "Kellogg's Corn Flakes (500g)",
            description = "Crunchy high-quality toasted golden corn flakes breakfast cereal pack.",
            price = 3400.0,
            category = "Breakfast Essentials"
        ),
        Product(
            id = "hub_dano_milk",
            storeId = "hubmart",
            storeName = "Hubmart Supermarket",
            name = "Dano Full Cream Milk Powder (400g)",
            description = "Rich, creamy instant full cream milk powder sachet with vital vitamins.",
            price = 2800.0,
            category = "Breakfast Essentials",
            popular = true
        ),
        Product(
            id = "hub_golden_morn",
            storeId = "hubmart",
            storeName = "Hubmart Supermarket",
            name = "Nestle Golden Morn Cereal",
            description = "Nutritious whole maize cereal fortified with Vitamin A and Iron.",
            price = 1500.0,
            category = "Breakfast Essentials"
        ),

        // Medplus Pharmacy
        Product(
            id = "med_panadol",
            storeId = "medplus",
            storeName = "Medplus Pharmacy",
            name = "Panadol Extra Pain Relief (Pack)",
            description = "Fast-acting relief for headache, body aches, joint pains, and fever symptoms.",
            price = 950.0,
            category = "Pain Killers",
            popular = true
        ),
        Product(
            id = "med_vit_c",
            storeId = "medplus",
            storeName = "Medplus Pharmacy",
            name = "Vitamin C Effervescent 1000mg",
            description = "Boosts natural immunity with high-potency immune defense orange-flavored tablets.",
            price = 3800.0,
            category = "Immunity & Vitamins"
        ),
        Product(
            id = "med_hydration_salts",
            storeId = "medplus",
            storeName = "Medplus Pharmacy",
            name = "Oral Rehydration Salt (ORS)",
            description = "Replaces body essential salts lost from dehydration or intense exercise routes.",
            price = 800.0,
            category = "First Aid"
        ),

        // Drinks.ng
        Product(
            id = "drk_coke",
            storeId = "drinks_ng",
            storeName = "Drinks.ng Outlet",
            name = "Chilled Coca-Cola Pet (50cl x 6)",
            description = "Pack of 6 ultra-chilled classic carbonated cola soft drinks.",
            price = 1500.0,
            category = "Soft Drinks",
            popular = true
        ),
        Product(
            id = "drk_chapman",
            storeId = "drinks_ng",
            storeName = "Drinks.ng Outlet",
            name = "Golden Chilled Chapman Drink",
            description = "Premium traditional mocktail recipe infused with sweet fruity undertones.",
            price = 900.0,
            category = "Cocktails",
            popular = true
        ),
        Product(
            id = "drk_water",
            storeId = "drinks_ng",
            storeName = "Drinks.ng Outlet",
            name = "Eva Premium Water (75cl x 12)",
            description = "Carton of pure mountain spring drinking water, deeply purified.",
            price = 2200.0,
            category = "Water"
        ),

        // SLOT Electronics
        Product(
            id = "slot_powerbank",
            storeId = "slot",
            storeName = "SLOT Gadgets",
            name = "Oraimo 20,000mAh Power Bank",
            description = "High-speed charging power bank with dual outputs and massive capacity.",
            price = 15000.0,
            category = "Charging Gadgets",
            popular = true
        ),
        Product(
            id = "slot_airpods",
            storeId = "slot",
            storeName = "SLOT Gadgets",
            name = "Oraimo Wireless Bluetooth Pods",
            description = "Deep bass immersive sound with long-lasting playtime battery performance.",
            price = 18500.0,
            category = "Sound Systems"
        )
    )

    val products: List<Product> = baseProducts + run {
        val extra = mutableListOf<Product>()
        stores.forEach { store ->
            if (store.id != "chicken_republic" && store.id != "the_place" && store.id != "dominos" && store.id != "hubmart" && store.id != "medplus" && store.id != "drinks_ng" && store.id != "slot") {
                val baseId = when {
                    store.id.contains("chicken_republic") -> "chicken_republic"
                    store.id.contains("the_place") -> "the_place"
                    store.id.contains("dominos") -> "dominos"
                    store.id.contains("hubmart") -> "hubmart"
                    store.id.contains("medplus") -> "medplus"
                    store.id.contains("drinks_ng") -> "drinks_ng"
                    store.id.contains("slot") -> "slot"
                    else -> "chicken_republic"
                }
                baseProducts.filter { it.storeId == baseId }.forEach { bp ->
                    extra.add(bp.copy(
                        id = "${store.id}_${bp.id}",
                        storeId = store.id,
                        storeName = store.name
                    ))
                }
            }
        }
        extra
    }

    // Combo Marketplace
    val combos = listOf(
        MarketplaceCombo(
            id = "suya_and_chapman",
            title = "Naija Night Dream Combo",
            description = "Consolidated Pizza paired with Ice-Cold Chapmans under single-rider zones.",
            price = 8200.0,
            stores = listOf("Domino's Pizza Lekki", "Drinks.ng Outlet Surulere"),
            tag = "Party Hit"
        ),
        MarketplaceCombo(
            id = "sick_bay_bundle",
            title = "Flu Recovery Basket",
            description = "Panadol and Vitamin C alongside water from trusted pharmacists.",
            price = 5400.0,
            stores = listOf("Medplus Pharmacy Lekki", "Drinks.ng Outlet Surulere"),
            tag = "Emergency Rescue"
        ),
        MarketplaceCombo(
            id = "jollof_party_pack",
            title = "Lagos Hangout Refuel Box",
            description = "Smokey Rice combined with Oraimo charging gadgets.",
            price = 21000.0,
            stores = listOf("The Place Restaurant Yaba", "SLOT Gadgets Ikeja"),
            tag = "Hangout Ready"
        )
    )
}

data class MarketplaceCombo(
    val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val stores: List<String>,
    val tag: String
)
