package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.GeminiUiState
import com.example.ui.OrderAtOnceViewModel

enum class NavigationTab(val label: String, val icon: ImageVector) {
    HOME("Order", Icons.Default.Restaurant),
    CART("Multi-Cart", Icons.Default.ShoppingCart),
    TRACKING("Live Route", Icons.Default.DirectionsBike),
    GROUP("Group Lounge", Icons.Default.Group)
}

@Composable
fun SkeletonItem(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.Gray.copy(alpha = alpha))
    )
}

@Composable
fun HomeSkeletonView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero bento widget loading skeleton row
        SkeletonItem(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            shape = RoundedCornerShape(20.dp)
        )
        
        // Compact search field skeleton
        SkeletonItem(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(24.dp)
        )
        
        // Bento layout blocks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonItem(
                modifier = Modifier
                    .weight(1.3f)
                    .height(130.dp),
                shape = RoundedCornerShape(20.dp)
            )
            SkeletonItem(
                modifier = Modifier
                    .weight(0.7f)
                    .height(130.dp),
                shape = RoundedCornerShape(24.dp)
            )
        }
        
        // Row of categories
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) {
                SkeletonItem(
                    modifier = Modifier
                        .weight(1f)
                        .height(70.dp),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
        
        // List banner skeleton cards
        repeat(2) {
            SkeletonItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: OrderAtOnceViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(NavigationTab.HOME) }
    
    // View States from ViewModel
    val selectedStore by viewModel.selectedStore.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val activeOrder by viewModel.activeOrder.collectAsStateWithLifecycle()
    val isGroupMode by viewModel.isGroupOrderMode.collectAsStateWithLifecycle()

    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isLightweight by viewModel.isLightweightMode.collectAsStateWithLifecycle()
    val isOffline by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val deliveryAddress by viewModel.deliveryAddress.collectAsStateWithLifecycle()
    val walletBalance by viewModel.walletBalance.collectAsStateWithLifecycle()
    val activeNotification by viewModel.activeNotification.collectAsStateWithLifecycle()
    val isSkeletonLoading by viewModel.isSkeletonLoading.collectAsStateWithLifecycle()

    var showAddressDialog by remember { mutableStateOf(false) }
    var tempQuery by remember { mutableStateOf("") }
    var showZoneClearCartDialog by remember { mutableStateOf(false) }
    var pendingZoneChange by remember { mutableStateOf("") }
    val zoneWarningMessage by viewModel.zoneWarning.collectAsStateWithLifecycle()
    var showSocialShareCombo by remember { mutableStateOf<com.example.ui.LiveCombo?>(null) }
    var showSocialShareCountdown by remember { mutableStateOf(false) }

    // Edge-to-edge support with material 3 Scaffold handling insets
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column(
                            modifier = Modifier.clickable { showAddressDialog = true }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Location",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = deliveryAddress,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Location",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = "Consolidated Express Rider • ₦${walletBalance.toInt()} Wallet",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    },
                    actions = {
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isOffline) Color(0xFFEF4444).copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isOffline) "OFFLINE DATA" else "LIVE SYNCHED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOffline) Color(0xFFEF4444) else MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )

                // Compact Row of toggles for dark theme, graphics power, and online status simulation
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0))
                            .clickable { viewModel.toggleDarkMode() }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isDark) "💡 Go Light" else "🌙 Go Dark",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0F172A)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isLightweight) Color(0xFFFF7F27) else Color(0xFFE2E8F0))
                            .clickable { viewModel.toggleLightweightMode() }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isLightweight) "⚡ Lite Mode active" else "🎨 Motion (Full)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLightweight) Color.White else Color(0xFF0F172A)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isOffline) Color(0xFFEF4444) else Color(0xFFE2E8F0))
                            .clickable { viewModel.toggleOffline() }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isOffline) "🟢 Go Online" else "🔴 Simulate Offline",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOffline) Color.White else Color(0xFF0F172A)
                        )
                    }
                }
                
                // Bento-Style Zone Selector Bar
                val selectedZone by viewModel.selectedZone.collectAsStateWithLifecycle()
                val smartBorders by viewModel.smartBordersEnabled.collectAsStateWithLifecycle()
                val isDetecting by viewModel.isAutoDetectingArea.collectAsStateWithLifecycle()
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Zone Lock",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Active Delivery Zone: ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                            )
                            Text(
                                text = selectedZone,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        // Auto-Detect GPS Button with stunning ping animation
                        androidx.compose.material3.TextButton(
                            onClick = { viewModel.autoDetectZone() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(24.dp)
                        ) {
                            if (isDetecting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(10.dp),
                                    strokeWidth = 1.5.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Detecting GPS...", fontSize = 9.sp)
                            } else {
                                Text("📍 Auto Detect GPS", fontSize = 9.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    
                    // Horizontal scroll of manual Lagos zone tags
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        items(viewModel.zonesList) { zone ->
                            val isSelected = zone == selectedZone
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        val success = viewModel.selectZoneAndCheckCart(zone)
                                        if (!success) {
                                            pendingZoneChange = zone
                                            showZoneClearCartDialog = true
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = zone,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    // Smart Border toggle details
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Row(
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Unilag/Border Optimizations",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            val borders = viewModel.borderingZonesMap[selectedZone] ?: listOf(selectedZone)
                            Text(
                                text = "(${borders.joinToString(", ")})",
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        
                        Switch(
                            checked = smartBorders,
                            onCheckedChange = { viewModel.toggleSmartBorders() },
                            modifier = Modifier.scale(0.55f).height(16.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    val badgeCount = if (tab == NavigationTab.CART) {
                        cartItems.sumOf { it.quantity }
                    } else if (tab == NavigationTab.TRACKING && activeOrder != null) {
                        1
                    } else 0

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (badgeCount > 0) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.secondary,
                                            contentColor = Color.White
                                        ) {
                                            Text(text = badgeCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        // Render Address Change Dialog if requested
        if (showAddressDialog) {
            AlertDialog(
                onDismissRequest = { showAddressDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Pin Location",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Change Delivery Address", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Note: Combined multi-stop delivery fees and routing recalculate instantly using Nigerian Lagos traffic indices.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        
                        OutlinedTextField(
                            value = tempQuery,
                            onValueChange = { tempQuery = it },
                            placeholder = { Text("Search Nigerian landmark or street ID...", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("address_dialog_search"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(16.dp)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                            )
                        )
                        
                        Text("Suggested Delivery Locations:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        val points = listOf(
                            "Ikeja City Mall, Ikeja GRA (+₦150 fee, +5 mins)",
                            "Maryland Mall, Lagos Mainland (+₦200 fee, +4 mins)",
                            "Banana Island Gate 2, Ikoyi (+₦500 fee, +12 mins)",
                            "Wuse II Central Hub, Abuja (+₦400 fee, +10 mins)",
                            "Victoria Island Palace (+₦300 fee, +6 mins)"
                        )
                        
                        Column(
                            modifier = Modifier.height(115.dp).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            points.forEach { addr ->
                                val pointName = addr.split(" (")[0]
                                val isSelected = tempQuery == pointName
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                        )
                                        .border(1.dp, if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { tempQuery = pointName }
                                        .padding(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("📍", fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = addr, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                        
                        Button(
                            onClick = { 
                                tempQuery = "Eko Hotel Compound, VI, Lagos"
                                viewModel.triggerPushNotification("Current GPS Location matched successfully! (Eko Hotel Complex) 🎯")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Detect Current Location GPS 🌐", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Smart Warning System alert
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEF3C7))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Smart Warning: Changing your address will instantly broadcast to rider's navigation. Location changes after dispatch may increase delivery time or charges.",
                                fontSize = 10.sp,
                                color = Color(0xFF92400E),
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val finalAddr = if (tempQuery.trim().isEmpty()) "Maryland Mall, Lagos" else tempQuery
                            val extraFee = if (finalAddr.contains("Banana")) 500.0 else if (finalAddr.contains("Lekki")) 350.0 else 200.0
                            viewModel.changeDeliveryAddress(finalAddr, extraFee)
                            showAddressDialog = false
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Apply & Reroute", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddressDialog = false }) {
                        Text("Cancel", fontSize = 11.sp)
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Zone delivery dialogues
        if (showZoneClearCartDialog) {
            AlertDialog(
                onDismissRequest = { showZoneClearCartDialog = false },
                title = { Text("Reset Cart & Start New Order?", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary) },
                text = {
                    Text(
                        "You currently have active items from stores in another delivery district in your cart. Switching to $pendingZoneChange will reset your current multi-store cart to keep delivery fast and optimized for a single rider.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.selectZoneAndCheckCart(pendingZoneChange, forceClearCart = true)
                            showZoneClearCartDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Start New Order", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showZoneClearCartDialog = false }) {
                        Text("Cancel", fontSize = 11.sp)
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }

        if (zoneWarningMessage != null) {
            AlertDialog(
                onDismissRequest = { viewModel.showZoneWarning(null) },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Notification Guard",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Zone Restriction", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.error)
                    }
                },
                text = {
                    Text(
                        zoneWarningMessage!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val warning = zoneWarningMessage!!
                            val targetZone = viewModel.zonesList.firstOrNull { warning.contains(it, ignoreCase = true) }
                            if (targetZone != null) {
                                viewModel.selectZoneAndCheckCart(targetZone, forceClearCart = true)
                            } else {
                                viewModel.clearCart()
                            }
                            viewModel.showZoneWarning(null)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Clear & Order From This Zone", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.showZoneWarning(null) }) {
                        Text("Dismiss", fontSize = 11.sp)
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }

        if (showSocialShareCombo != null) {
            val combo = showSocialShareCombo!!
            var isCopied by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { showSocialShareCombo = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share to Socials 🤳", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "WhatsApp & Instagram Story Card Preview:",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.85f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFF7F27))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("ORDER AT ONCE 🛵", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Tonight's Combined Vibe! 🔥",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(combo.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(combo.description, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFF025c36))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Saved ₦${combo.savings.toInt()}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row {
                                    Text("⚡ One Rider. Multi-Store ⚡", fontSize = 11.sp, color = Color(0xFFFF7F27), fontWeight = FontWeight.Bold)
                                }
                                Text("Delivering to: ${viewModel.selectedZone.value}", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (isCopied) {
                            Text("✅ Copied share link & ready for Instagram/WhatsApp story upload!", fontSize = 11.sp, color = Color(0xFF025c36), fontWeight = FontWeight.Bold)
                        } else {
                            Text("Ready to share with friends on WhatsApp & Lagos hostels!", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            isCopied = true
                            viewModel.triggerPushNotification("Story asset generated & invite link copied to clipboard! 🤳")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isCopied) "Copied!" else "Copy Invite & Share Story", fontSize = 11.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSocialShareCombo = null }) {
                        Text("Close", fontSize = 11.sp)
                    }
                }
            )
        }

        if (showSocialShareCountdown) {
            var isCountdownCopied by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { showSocialShareCountdown = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Combined ETA 🛵", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Lagos WhatsApp Status Tracker Graphic:",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.85f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFF7F27), Color(0xFFE91E63))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "RIDER IS TRANSITING 🚀",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "My Combined Feast is near! 🍕🍗🥤",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("ETA: Just 14 Minutes!", fontWeight = FontWeight.Black, color = Color(0xFF0F172A), fontSize = 16.sp)
                                        Text("Combining Domino's + Chicken Republic", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Logistics saved: ₦2,400 with One Rider!", fontSize = 11.sp, color = Color(0xFF025c36), fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("⚡ ORDER AT ONCE • Yaba Campus Elite ⚡", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (isCountdownCopied) {
                            Text("✅ Link Copied! Friends can watch rider live map route tracking!", fontSize = 11.sp, color = Color(0xFF025c36), fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            isCountdownCopied = true
                            viewModel.triggerPushNotification("Live countdown tracking URL generated and copied! 🛵")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isCountdownCopied) "Copied!" else "Copy Countdown Link", fontSize = 11.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSocialShareCountdown = false }) {
                        Text("Close", fontSize = 11.sp)
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Sliding Push Notification Banner at Top
            AnimatedVisibility(
                visible = activeNotification != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(10f)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                activeNotification?.let { msg ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        elevation = CardDefaults.cardElevation(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.2.dp, Color(0xFFFF7F27).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF7F27)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "Notification Alerts",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                     )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ORDER AT ONCE PUSH",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF7F27)
                                    )
                                    Text(
                                        text = msg,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.dismissNotification() },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close push",
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Network Status Warning Alert Bar
                AnimatedVisibility(visible = isOffline) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFEF2F2))
                            .border(1.dp, Color(0xFFFCA5A5))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⚠️", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Offline Mode: Showing recently cached stores and menu data", fontSize = 10.sp, color = Color(0xFF991B1B), fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Retry",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF991B1B),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFFEE2E2))
                                    .clickable { viewModel.toggleOffline() }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Main Content Screen selector with Skeleton option
                if (isSkeletonLoading && !isLightweight) {
                    HomeSkeletonView()
                } else {
                    // Main layouts
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            slideInHorizontally { width -> width / 3 } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> -width / 3 } + fadeOut()
                        },
                        label = "TabContent",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                when (tab) {
                    NavigationTab.HOME -> {
                        if (selectedStore != null) {
                            StoreDetailView(
                                store = selectedStore!!,
                                viewModel = viewModel,
                                onBackPressed = { viewModel.selectStore(null) }
                            )
                        } else {
                            HomeView(
                                viewModel = viewModel,
                                onStoreSelected = { viewModel.selectStore(it) },
                                onCardTabClicked = { currentTab = NavigationTab.CART },
                                onGroupTabClicked = {
                                    viewModel.startGroupOrder()
                                    currentTab = NavigationTab.GROUP
                                },
                                onShareCombo = { showSocialShareCombo = it }
                            )
                        }
                    }
                    NavigationTab.CART -> {
                        CombinedCartView(
                            viewModel = viewModel,
                            onGoShopping = { currentTab = NavigationTab.HOME },
                            onOrderPlaced = { currentTab = NavigationTab.TRACKING }
                        )
                    }
                    NavigationTab.TRACKING -> {
                        TrackingView(
                            viewModel = viewModel,
                            onGoHome = { currentTab = NavigationTab.HOME },
                            onShareCountdown = { showSocialShareCountdown = true }
                        )
                    }
                    NavigationTab.GROUP -> {
                        GroupOrderLoungeView(
                            viewModel = viewModel,
                            onGoShopping = { currentTab = NavigationTab.HOME }
                        )
                    }
                }
            }
          }
        }
      }
    }
}

// ==================== HOME VIEW ====================

@Composable
fun HomeView(
    viewModel: OrderAtOnceViewModel,
    onStoreSelected: (Store) -> Unit,
    onCardTabClicked: () -> Unit,
    onGroupTabClicked: () -> Unit,
    onShareCombo: (com.example.ui.LiveCombo) -> Unit
) {
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val selectedZone by viewModel.selectedZone.collectAsStateWithLifecycle()
    val smartBordersEnabled by viewModel.smartBordersEnabled.collectAsStateWithLifecycle()
    
    val keyboardController = LocalSoftwareKeyboardController.current

    val filteredStores = viewModel.storesList.filter { store ->
        val categoryMatch = selectedCategory == null || store.category == selectedCategory
        val searchMatch = searchQuery.isEmpty() || store.name.contains(searchQuery, ignoreCase = true) || store.description.contains(searchQuery, ignoreCase = true)
        
        val allowedZones = if (smartBordersEnabled) {
            viewModel.borderingZonesMap[selectedZone] ?: listOf(selectedZone)
        } else {
            listOf(selectedZone)
        }
        val zoneMatch = store.deliveryZone in allowedZones
        
        categoryMatch && searchMatch && zoneMatch
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Hero Section & Search
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Primary Multi-Store Callout Bento Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color(0xFF0B3B2C))
                        .drawBehind {
                            // Abstract delivery trace wavy lines from Design HTML
                            val traceColor = Color.White.copy(alpha = 0.12f)
                            val w = size.width
                            val h = size.height
                            
                            val path1 = Path().apply {
                                moveTo(0f, h * 0.8f)
                                quadraticTo(w * 0.3f, h * 0.7f, w * 0.5f, h * 0.8f)
                                quadraticTo(w * 0.7f, h * 0.9f, w, h * 0.7f)
                            }
                            drawPath(
                                path = path1,
                                color = traceColor,
                                style = Stroke(width = 8f)
                            )
                            
                            val path2 = Path().apply {
                                moveTo(0f, h * 0.6f)
                                quadraticTo(w * 0.3f, h * 0.5f, w * 0.5f, h * 0.6f)
                                quadraticTo(w * 0.7f, h * 0.7f, w, h * 0.5f)
                            }
                            drawPath(
                                path = path2,
                                color = traceColor,
                                style = Stroke(width = 8f)
                            )
                        }
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "One Rider.\nMulti-Store.",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 36.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Combine orders from everywhere.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onGroupTabClicked,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7F27)),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("Start Combo", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .clickable { viewModel.loadSmartSuggestions() }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("How it works", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search Jollof, Groceries, Drugs, Gadgets...", fontSize = 14.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = { Icon(Icons.Default.Search, "Search", tint = Color(0xFF94A3B8)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Delete, "Clear", tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_search_field"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE2E8F0),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Side-by-Side Bento row (Smart Suggestions left vs Savings Card right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Smart Suggestions / Combo of the day card
                    Card(
                        modifier = Modifier
                            .weight(1.3f)
                            .height(130.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFFEEE5))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "TRENDING COMBO",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFF7F27)
                                )
                            }
                            
                            Column {
                                Text(
                                    text = "Domino's + The Place",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Pizza & Small Chops combo",
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            
                            // Overlapping avatars representation
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF7F27))
                                        .border(1.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🍕", fontSize = 11.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-6).dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0B3B2C))
                                        .border(1.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🍗", fontSize = 11.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-12).dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0B3B2C)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+1", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }

                    // Savings Card Bento Box
                    val combinedSavings = viewModel.getCombinedDeliverySavings()
                    Card(
                        modifier = Modifier
                            .weight(0.7f)
                            .height(130.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = if (combinedSavings > 0) Color(0xFF025c36) else Color(0xFFFF7F27))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (combinedSavings > 0) "₦${combinedSavings.toInt()}" else "₦2,500+",
                                fontSize = if (combinedSavings > 0) 21.sp else 26.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                lineHeight = 26.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (combinedSavings > 0) "CONSOLIDATED SAVINGS! 🎉" else "COMBINED EXPERIENCES SAVINGS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                                lineHeight = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Active combined cart banner
        if (cartItems.isNotEmpty()) {
            item {
                Card(
                    onClick = onCardTabClicked,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("basket_highlight_banner")
                ) {
                    val distinctStores = viewModel.getDistinctStoresInCart()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Cart",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Combined Multi-Cart",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Items from ${distinctStores.joinToString { it.name }} • ₦${viewModel.getCartSubtotal()}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = onCardTabClicked,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("View", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Categories selector
        item {
            Column(modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)) {
                Text(
                    text = "Pick store categories",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { viewModel.selectCategory(null) },
                            label = { Text("All Stores") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(StoreCategory.values()) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat.displayName) },
                            leadingIcon = {
                                val iconVec = when (cat) {
                                    StoreCategory.RESTAURANTS -> Icons.Default.Restaurant
                                    StoreCategory.FAST_FOOD -> Icons.Default.Fastfood
                                    StoreCategory.SUPERMARKETS -> Icons.Default.LocalGroceryStore
                                    StoreCategory.PHARMACIES -> Icons.Default.LocalPharmacy
                                    StoreCategory.ELECTRONICS -> Icons.Default.Devices
                                    StoreCategory.DRINKS_SNACKS -> Icons.Default.LocalBar
                                    StoreCategory.LOCAL_STORES -> Icons.Default.Storefront
                                }
                                Icon(iconVec, cat.displayName, modifier = Modifier.size(14.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // One Rider marketing Promo card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                        RoundedCornerShape(16.dp)
                    )
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { onGroupTabClicked() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("SAVE ₦1,500+", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Group Order Lounge",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Add friends to split Jollof from 'The Place' and drinks from 'Drinks.ng' with one delivery rider. Chop, body go select!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "Group",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        // Hyperlocal Area Personality Banner (Feature 7)
        item {
            val zoneDesc = when (selectedZone.lowercase()) {
                "yaba" -> "⚡ SABO TECH-BRO HUB • Dynamic student food deals & fast security-verified dispatch around Herbert Macaulay & Unilag dorms."
                "bariga" -> "⚡ SOMOLU-BARIGA BELT • Rich local kitchen favorites & sweet discounts. Safe rider routes active!"
                "lekki" -> "✨ ADMIRALTY WATERFRONT • Elite lifestyle premium pairings, upscale pastry boxes & high-power electronics."
                "ikeja" -> "💼 COMPUTER VILLAGE HUB • Office platters, gadget essentials & power bank double-stop configurations."
                "ajah" -> "🌊 AJAH WATERFRONT SIDE • Pocket-safe combo savings, family bundle deliveries & fresh fish joints."
                "surulere" -> "🎭 BODE THOMAS CENTRAL • Famous small chops, traditional swallow platters & chilled drinks."
                else -> "📍 NEIGHBORHOOD SPEED BELT • Unified logistics optimized for local partner stores in $selectedZone."
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Tagline",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = zoneDesc,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Live Combo Engine (Feature 1) & Build Your Night (Feature 5) & Hot Orders (Feature 2)
        val liveCombos = viewModel.getLiveCombosForZone(selectedZone)
        if (liveCombos.isNotEmpty()) {
            // Live Perfect Matches Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚡ Signature Live Combos (One Click)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Unified Rider Savings",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Horizontally scrolled Live Combo lists
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(liveCombos.filter { it.category == "perfect_match" }) { combo ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .width(280.dp)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFFF1F2))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(combo.tag, color = Color(0xFFF43F5E), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { onShareCombo(combo) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(combo.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(combo.description, fontSize = 10.sp, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("₦${combo.price.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                                        Text("₦${combo.originalPrice.toInt()}", fontSize = 10.sp, color = Color.Gray, textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                    }
                                    Button(
                                        onClick = { viewModel.addLiveComboToCart(combo) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Consolidate Combo", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // HOT Area Community Trending Orders (Feature 2)
            item {
                Text(
                    text = "🔥 In-Demand Community Hot Orders",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(liveCombos.filter { it.category == "hot_trending" }) { combo ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF025c36).copy(alpha = 0.05f)),
                            modifier = Modifier
                                .width(280.dp)
                                .border(1.dp, Color(0xFF025c36).copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF025c36))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(combo.tag, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { onShareCombo(combo) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share Story", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(combo.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF025c36))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(combo.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("₦${combo.price.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                                        Text("Saved ₦${combo.savings.toInt()}!", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF025c36))
                                    }
                                    Button(
                                        onClick = { viewModel.addLiveComboToCart(combo) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF025c36)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Order Group Combo", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // BUILD YOUR NIGHT Lifestyle Packages (Feature 5)
            item {
                Text(
                    text = "🌃 Build Your Night Experience Packages",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(liveCombos.filter { it.category == "build_your_night" }) { combo ->
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
                            modifier = Modifier
                                .width(280.dp)
                                .border(1.dp, Color(0xFF4338CA).copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF4338CA))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(combo.tag, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { onShareCombo(combo) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(combo.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color.White)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(combo.description, fontSize = 10.sp, color = Color.White.copy(alpha = 0.75f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("₦${combo.price.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                                        Text("Saved ₦${combo.savings.toInt()}!", fontSize = 11.sp, color = Color(0xFF4ADE80), fontWeight = FontWeight.SemiBold)
                                    }
                                    Button(
                                        onClick = { viewModel.addLiveComboToCart(combo) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4338CA)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Instantiate Vibe ✨", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI Habit Assistant & One-Tap Reorder (Feature 9)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "AI Habit", tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI HABIT REORDER ASSISTANT", color = Color(0xFFFFD700), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Your Friday Night Default? 🍕🥤", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Domino's Mega Pizza paired with cold Drinks.ng sodas. Delivery synchronized bypass route.", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val combo = liveCombos.firstOrNull()
                            if (combo != null) {
                                viewModel.addLiveComboToCart(combo)
                            } else {
                                viewModel.triggerPushNotification("Friday Habit re-instantiated! Combo loaded inside cart 🚀")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7F27)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("One-Tap", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Premium Combo Marketplace Header
        if (searchQuery.isEmpty() && selectedCategory == null) {
            val allowedZones = if (smartBordersEnabled) {
                viewModel.borderingZonesMap[selectedZone] ?: listOf(selectedZone)
            } else {
                listOf(selectedZone)
            }
            val validCombos = viewModel.combosList.filter { combo ->
                combo.stores.all { storeName ->
                    val matchedStore = viewModel.storesList.firstOrNull { it.name.lowercase() == storeName.lowercase() }
                    matchedStore != null && matchedStore.deliveryZone in allowedZones
                }
            }

            if (validCombos.isNotEmpty()) {
                item {
                    Text(
                        text = "Trending Combined Combos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
                    )
                }

                items(validCombos) { combo ->
                    ComboMarketplaceItem(combo = combo, viewModel = viewModel, onTabCart = onCardTabClicked)
                }
            }
        }

        // Stores Title
        item {
            Text(
                text = if (selectedCategory != null) "${selectedCategory?.displayName} Nearby" else "All Partner Stores Nearby",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            )
        }

        // Empty state
        if (filteredStores.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = "Empty",
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No partner stores found",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Try adjusting your search filters or check your spelling.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Stores Items
        items(filteredStores) { store ->
            StoreCardItem(store = store, onClick = { onStoreSelected(store) })
        }
    }
}

// Store item renderer
@Composable
fun StoreCardItem(store: Store, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(
                1.dp,
                Color(0xFFE2E8F0),
                RoundedCornerShape(24.dp)
            )
            .testTag("store_card_${store.id}")
    ) {
        Column {
            // Mock banner color representation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(parseHexColor(store.primaryColor).copy(alpha = 0.12f))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0B3B2C))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = store.category.displayName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, "rating", tint = Color(0xFFFF7F27), modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(text = store.rating.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = store.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = store.description,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, "Time", tint = Color(0xFF0B3B2C), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${store.waitTimeMin} mins prep", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF475569))
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(Icons.Default.DirectionsBike, "Distance", tint = Color(0xFF0B3B2C), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${store.distanceKm} km away (${store.neighborhood})", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF475569))
                    }
                    
                    Text(
                        text = "₦${store.baseDeliveryFee.toInt()} Delivery",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF7F27)
                    )
                }
            }
        }
    }
}

// Special Multi-Store prepackaged Combo item
@Composable
fun ComboMarketplaceItem(
    combo: com.example.data.MarketplaceCombo,
    viewModel: OrderAtOnceViewModel,
    onTabCart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(
                1.dp,
                Color(0xFFE2E8F0),
                RoundedCornerShape(24.dp)
            )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFEEE5))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(combo.tag, color = Color(0xFFFF7F27), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Combined Delivery 🤝",
                    fontSize = 11.sp,
                    color = Color(0xFF0B3B2C),
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = combo.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
            Text(text = combo.description, fontSize = 11.sp, color = Color(0xFF64748B))
            
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "₦${combo.price.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFF0B3B2C))
                    Text(
                        text = "From ${combo.stores.joinToString(" & ")}",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Button(
                    onClick = {
                        // Dynamically add both products represented in combo!
                        val firstMatch = combo.stores.getOrNull(0)?.let { storeName ->
                            viewModel.productsList.firstOrNull { it.storeName.lowercase() == storeName.lowercase() }
                        }
                        val secondMatch = combo.stores.getOrNull(1)?.let { storeName ->
                            viewModel.productsList.firstOrNull { it.storeName.lowercase() == storeName.lowercase() }
                        }
                        val err1 = if (firstMatch != null) viewModel.validateAndAddToCart(firstMatch) else null
                        if (err1 != null) {
                            viewModel.showZoneWarning(err1)
                        } else {
                            val err2 = if (secondMatch != null) viewModel.validateAndAddToCart(secondMatch) else null
                            if (err2 != null) {
                                viewModel.showZoneWarning(err2)
                            } else {
                                onTabCart()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B3B2C)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, "Add", modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Combo", fontSize = 12.sp, color = Color.White)
                }
            }
        }
    }
}


// ==================== STORE DETAIL VIEW ====================

@Composable
fun StoreDetailView(
    store: Store,
    viewModel: OrderAtOnceViewModel,
    onBackPressed: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val storeItems = viewModel.productsList.filter { it.storeId == store.id }
    val groupedItems = storeItems.groupBy { it.category }

    Column(modifier = Modifier.fillMaxSize()) {
        // Simple detail top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackPressed) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = store.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = store.tagLine, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        }

        // Promotional overlay block explaining combined shipping
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DirectionsBike,
                    contentDescription = "Bike icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Order from here + any other store together for only ₦250 extra delivery stop!",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            groupedItems.forEach { (cat, items) ->
                item {
                    Text(
                        text = cat,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                items(items) { product ->
                    val quantityInCart = cartItems.filter { it.product.id == product.id && it.addedBy == "Me" }.sumOf { it.quantity }
                    
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                RoundedCornerShape(12.dp)
                            )
                            .testTag("product_item_${product.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = product.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    if (product.popular) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("MUST CHOP", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                                Text(
                                    text = product.description,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "₦${product.price.toInt()}",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 13.sp
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))

                            // Interactive counter
                            if (quantityInCart > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                        .padding(horizontal = 2.dp, vertical = 2.dp)
                                ) {
                                    IconButton(
                                        onClick = { viewModel.removeFromCart(product) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, "Remove", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = quantityInCart.toString(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            val err = viewModel.validateAndAddToCart(product)
                                            if (err != null) viewModel.showZoneWarning(err)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, "Add", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            } else {
                                Button(
                                    onClick = {
                                        val err = viewModel.validateAndAddToCart(product)
                                        if (err != null) viewModel.showZoneWarning(err)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("add_to_cart_btn_${product.id}")
                                ) {
                                    Text("Add", fontSize = 12.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==================== COMBINED CART VIEW ====================

@Composable
fun CombinedCartView(
    viewModel: OrderAtOnceViewModel,
    onGoShopping: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val distinctStores = viewModel.getDistinctStoresInCart()
    val schedTime by viewModel.scheduledDeliveryTime.collectAsStateWithLifecycle()

    if (cartItems.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Empty Basket",
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Your Multi-Store Cart is Empty",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Add Smokey Jollof from 'The Place' and drinks from 'Drinks.ng' at the exact same checkout! No double delivery fees.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onGoShopping,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Start Multi-Ordering Now", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Multi-Store Savings Callout
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DirectionsBike,
                        "Savings",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        val estimatedSeparateCost = distinctStores.sumOf { it.baseDeliveryFee }
                        val actualCost = viewModel.getDeliveryFee()
                        val savedPercent = ((estimatedSeparateCost - actualCost) / estimatedSeparateCost * 100).toInt()
                        
                        Text(
                            text = "Multi-Store Optimization Active!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "1 rider delivers everything. Saved you ${(savedPercent)}% (₦${(estimatedSeparateCost - actualCost).toInt()}) on delivery!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        // Cart items grouped by store name
        distinctStores.forEach { store ->
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "From: ${store.name}",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("${store.waitTimeMin}m prep", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            val itemsFromStore = cartItems.filter { it.product.storeId == store.id }
            items(itemsFromStore) { cartItem ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = cartItem.product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            if (cartItem.addedBy != "Me") {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFE6B01).copy(alpha = 0.15f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("Added by ${cartItem.addedBy}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFE6B01))
                                }
                            }
                            Text(
                                text = "₦${cartItem.product.price.toInt()} each",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }

                        // Counter
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.removeFromCart(cartItem.product, cartItem.addedBy) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Remove, "Remove", modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = cartItem.quantity.toString(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { viewModel.addToCart(cartItem.product, cartItem.addedBy) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Add, "Add", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // Segment for AI Smart Recommendations powered by Gemini!
        item {
            GeminiSuggestionsPanel(viewModel = viewModel)
        }

        // Scheduled Delivery Segment
        item {
            Text(
                text = "Scheduled Delivery Options",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
            )

            val scheduledPresets = listOf(
                null to "Deliver Instant (Now)",
                "1:00 PM" to "Work Lunch (1:00 PM)",
                "4:30 PM" to "Snacks Break (4:30 PM)",
                "7:00 PM" to "Dinner Time (7:00 PM)"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(scheduledPresets) { (time, label) ->
                    val isSelected = schedTime == time
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                if (isSelected) Color.Transparent else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { viewModel.scheduleDeliveryFor(time) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // Split check breakdown
        item {
            val isGroupMode by viewModel.isGroupOrderMode.collectAsStateWithLifecycle()
            
            if (isGroupMode) {
                Text(
                    text = "Group Order Split Breakdown",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 22.dp, bottom = 6.dp)
                )

                val splits = viewModel.getBillSplitBreakdown()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        splits.forEach { (name, amt) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text("₦${amt.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Bill Summary Box
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Order Details Summary",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cart Subtotal", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Text("₦${viewModel.getCartSubtotal().toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Optimized Delivery Fee", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Text("₦${viewModel.getDeliveryFee().toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("System Service Charge", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Text("₦${viewModel.getServiceCharge().toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Grand Total to Pay", fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Text("₦${viewModel.getTotalCost().toInt()}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        // Checkout button
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.placeOrder()
                    onOrderPlaced()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, "Order", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (schedTime != null) "Proceed to Schedule (₦${viewModel.getTotalCost().toInt()})" else "Place Combined Order (₦${viewModel.getTotalCost().toInt()})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

// ==================== GEMINI SUGGESTIONS PANEL ====================

@Composable
fun GeminiSuggestionsPanel(viewModel: OrderAtOnceViewModel) {
    val geminiState by viewModel.geminiState.collectAsStateWithLifecycle()

    Spacer(modifier = Modifier.height(16.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header showing AI power
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💡", fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "AI Smart Combo Advice", fontWeight = FontWeight.Black, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(text = "Powered by Gemini • Nearby shops optimizer", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }

            when (geminiState) {
                is GeminiUiState.Loading -> {
                    // Quick cute loading indicator
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Analyzing cart matching logistics rules...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    }
                }
                is GeminiUiState.Success -> {
                    val suggestions = (geminiState as GeminiUiState.Success).suggestions
                    suggestions.forEach { sug ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                .border(
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f)),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(sug.storeName, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(sug.productName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(sug.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                                    }
                                    
                                    Button(
                                        onClick = {
                                            val err = viewModel.addSuggestedProductToCart(sug.storeName, sug.productName)
                                            if (err != null) viewModel.showZoneWarning(err)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("+ Add ₦${sug.additionalCost.toInt()}", fontSize = 10.sp, color = Color.White)
                                    }
                                }
                                
                                Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                
                                // Local Slang Callout Pidgin!
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("💬", fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = sug.localSlangReason,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    // Trigger manual analysis or idle state
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Text("Add items to see AI savings combinations from stores nearby!", fontSize = 11.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { viewModel.loadSmartSuggestions() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Get Smart Suggestions ⚡", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}


// ==================== TRACKING VIEW (timeline & CANVAS route!) ====================

@Composable
fun TrackingView(
    viewModel: OrderAtOnceViewModel,
    onGoHome: () -> Unit,
    onShareCountdown: () -> Unit
) {
    val activeOrder by viewModel.activeOrder.collectAsStateWithLifecycle()

    if (activeOrder == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsBike,
                contentDescription = "Empty Delivery",
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No Active Delivery Tracking",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "You don't have any pending combined rider orders. Head to checkout to see live synchronization in real-time!",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onGoHome,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Let's Add Something tasty", color = Color.White)
            }
        }
        return
    }

    val order = activeOrder!!
    val rider = order.rider ?: Rider("Efe", "LA-02", 4.8, "080")
    val distinctStores = viewModel.getDistinctStoresInCartForOrder(order)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Live Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1 Rider • Delivery Sync Live Tracker",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val statusTag = when (order.currentStep) {
                                OrderStepStatus.PREPARING -> "Stores Packing..."
                                OrderStepStatus.RIDER_ARRIVED -> "Rider Collecting..."
                                OrderStepStatus.PICKUP_COMPLETED -> "On the highway! 🛵"
                                OrderStepStatus.DELIVERED -> "Arrived! 😋"
                            }
                            Text(text = statusTag, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                            
                            if (order.currentStep != OrderStepStatus.DELIVERED) {
                                Text(
                                    text = "ETA: ${order.estimatedMinutesRemaining} mins remaining",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = rider.avatarEmoji, fontSize = 24.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    LinearProgressIndicator(
                        progress = { order.progressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }
            }
        }

        // Rider Profile Info Card
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⚡", fontSize = 16.sp)
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Rider: ${rider.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = "${rider.vehicleNumber} • Star Rating ⭐ ${rider.rating}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondary)
                            .clickable { /* Simulate Call */ }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Call Rider", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }

        // --- MAP CANVAS FOR REAL-TIME ROUTE OPTIMIZATION VISUALIZER ---
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Live Dispatch Optimization Map",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            val riderPosPercent = when (order.currentStep) {
                OrderStepStatus.PREPARING -> 0.05f
                OrderStepStatus.RIDER_ARRIVED -> 0.35f
                OrderStepStatus.PICKUP_COMPLETED -> 0.70f
                OrderStepStatus.DELIVERED -> 0.99f
            }

            // Let's create an awesome animated float representing coordinate offset
            val infiniteTransition = rememberInfiniteTransition(label = "Radar")
            val pulseRadius by infiniteTransition.animateFloat(
                initialValue = 4f,
                targetValue = 24f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "RadarPulse"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            ) {
                // Background Draw
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Drawing some street blocks
                    val pathRoad = Path().apply {
                        moveTo(0f, height * 0.4f)
                        lineTo(width * 0.25f, height * 0.4f)
                        lineTo(width * 0.25f, height * 0.15f)
                        lineTo(width * 0.6f, height * 0.15f)
                        lineTo(width * 0.6f, height * 0.8f)
                        lineTo(width * 0.9f, height * 0.8f)
                    }

                    // Drawing beautiful roads
                    drawPath(
                        path = pathRoad,
                        color = Color.LightGray.copy(alpha = 0.3f),
                        style = Stroke(width = 32f)
                    )
                    drawPath(
                        path = pathRoad,
                        color = Color.White.copy(alpha = 0.5f),
                        style = Stroke(width = 8f)
                    )

                    // Store A marker
                    drawCircle(Color(0xFFFE6B01), radius = 10f, center = Offset(width * 0.25f, height * 0.4f))
                    // Store B marker
                    drawCircle(Color(0xFFFE6B01), radius = 10f, center = Offset(width * 0.6f, height * 0.15f))
                    // User target marker
                    drawCircle(Color(0xFF0A5C36), radius = 12f, center = Offset(width * 0.9f, height * 0.8f))

                    // Rider calculated animated pos
                    val currentRiderOffset = when {
                        riderPosPercent < 0.35f -> {
                            val factor = riderPosPercent / 0.35f
                            Offset(
                                width * 0.05f + (width * 0.20f * factor),
                                height * 0.4f
                            )
                        }
                        riderPosPercent < 0.70f -> {
                            val factor = (riderPosPercent - 0.35f) / 0.35f
                            Offset(
                                width * 0.25f + (width * 0.35f * factor),
                                height * 0.4f - (height * 0.25f * factor)
                            )
                        }
                        else -> {
                            val factor = (riderPosPercent - 0.70f) / 0.30f
                            Offset(
                                width * 0.60f + (width * 0.30f * factor),
                                height * 0.15f + (height * 0.65f * factor)
                            )
                        }
                    }

                    // Pulse Radar ring
                    drawCircle(
                        color = Color(0xFFFE6B01).copy(alpha = 1f - (pulseRadius / 24f)),
                        radius = pulseRadius,
                        center = currentRiderOffset,
                        style = Stroke(width = 2f)
                    )

                    // Rider Core
                    drawCircle(Color(0xFFFE6B01), radius = 8f, center = currentRiderOffset)
                }

                // Place overlay text indicators to describe optimization route
                Column(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("ROUTE OPTIMIZED BY AI", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Neighborhood text labels overlays
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Chicken Republic",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.offset(x = 20.dp, y = 50.dp)
                    )
                    Text(
                        text = "Domino's Pizza",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.offset(x = 180.dp, y = 10.dp)
                    )
                    Text(
                        text = "You 🏠",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.offset(x = 280.dp, y = 130.dp)
                    )
                }
            }
        }

        // Live Order Timeline segment
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Live Synchronization Sequence",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Map list of synchronized stops
        item {
            val stop1State = OrderStepStatus.PREPARING
            val stop2State = OrderStepStatus.RIDER_ARRIVED
            val stop3State = OrderStepStatus.PICKUP_COMPLETED

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                // Steps
                TimelineStep(
                    title = "Orders confirmed & Parallel prep started",
                    description = "Chowdeck logistics timing the kitchen queues at ${distinctStores.joinToString { it.name }} in Lekki.",
                    isCurrent = order.currentStep == stop1State,
                    isDone = order.currentStep > stop1State
                )
                
                TimelineStep(
                    title = "Rider arrived at merchants",
                    description = "${rider.name} is picking up order parcels simultaneously.",
                    isCurrent = order.currentStep == stop2State,
                    isDone = order.currentStep > stop2State
                )
                
                TimelineStep(
                    title = "Unified Transit checkout completed",
                    description = "Everything on board! One rider, one synchronized delivery route heading to Lagos GRA.",
                    isCurrent = order.currentStep == stop3State,
                    isDone = order.currentStep > stop3State
                )
                
                TimelineStep(
                    title = "Delivered at your doorstep",
                    description = "Enjoy your warm meals and goods together as one packaged bundle. Splitting enabled naturally!",
                    isCurrent = order.currentStep == OrderStepStatus.DELIVERED,
                    isDone = order.currentStep == OrderStepStatus.DELIVERED
                )
            }
        }

        // Sensory Delivery Feeling Monitor & Social ETA Share (Feature 4, 10 & 8)
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔊 PHYSICAL SENSORY MONITOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LIVE FEED", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val feelingFeed = when (order.currentStep) {
                        OrderStepStatus.PREPARING -> "🍳 Kitchen aroma rising! Domino's oven heating up + Chicken Republic spices swirling. Handled with thermal multi-partition bags."
                        OrderStepStatus.RIDER_ARRIVED -> "🛍️ Sound of paper bags rustling! Rider Efe is organizing the hot Jollof on the left side, cold drinks in the sealed right box."
                        OrderStepStatus.PICKUP_COMPLETED -> "🏍️ Brrrt! Hear the bike engine roaring along Herbert Macaulay Way. Speed: 42km/h. Distance: 1.2km away. Smell index: extremely fresh."
                        OrderStepStatus.DELIVERED -> "🚪 Doorbell ring! Fresh food is officially in your hand. Taste index: perfect. Body go select!"
                    }
                    
                    Text(
                        text = feelingFeed,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 15.sp
                    )
                    
                    if (order.currentStep != OrderStepStatus.DELIVERED) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Let friends know you are hosting!", fontSize = 10.sp, color = Color.Gray)
                            Button(
                                onClick = onShareCountdown,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Share ETA on WhatsApp 🤳", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Cancel order button (for mock support)
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.cancelActiveTracking() }
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Simulate Order Finished / Cancel Tracking",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun TimelineStep(
    title: String,
    description: String,
    isCurrent: Boolean,
    isDone: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(28.dp)) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDone) MaterialTheme.colorScheme.primary 
                        else if (isCurrent) MaterialTheme.colorScheme.secondary 
                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
                    )
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(50.dp)
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isCurrent) MaterialTheme.colorScheme.secondary else if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
    }
}


// ==================== GROUP ORDER LOUNGE ====================

@Composable
fun GroupOrderLoungeView(
    viewModel: OrderAtOnceViewModel,
    onGoShopping: () -> Unit
) {
    val isGroupMode by viewModel.isGroupOrderMode.collectAsStateWithLifecycle()
    val contributors by viewModel.groupContributors.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val roomName by viewModel.groupRoomName.collectAsStateWithLifecycle()
    val roomCode by viewModel.groupRoomCode.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text("👥", fontSize = 36.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Order At Once Group Lounge",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Add friends into one basket. Why pay 3 delivery shipping fees when 1 rider can deliver everything together?",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        if (!isGroupMode) {
            item {
                var chosenTheme by remember { mutableStateOf("Hostel Hangout 🍕") }
                var customName by remember { mutableStateOf("Unilag Block B Lounge") }
                val themes = listOf("Hostel Hangout 🍕", "Office Brainstorming 🧠", "Friday Party Bash 🎂", "Casual Chill 🛋️")
                
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Instant Group Party Mode Launcher", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Text("Create a shared delivery room and save massive logistics cost. Friends can join securely on any browser tab!", fontSize = 11.sp, textAlign = TextAlign.Center, color = Color.Gray)
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Room Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Choose Vibe Layout Theme:", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(themes) { th ->
                                FilterChip(
                                    selected = chosenTheme == th,
                                    onClick = { chosenTheme = th },
                                    label = { Text(th, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { viewModel.createGroupPartyRoom(customName, chosenTheme) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("⚡ Launch Group Party Room ✨", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@LazyColumn
        }

        if (isGroupMode && roomCode != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ACTIVE PARTY ROOM • ${roomName?.uppercase()}", color = Color(0xFFFFD700), fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(roomCode!!, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("WhatsApp share text clipboard-ready. Friends add items securely under one rider fee!", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        var isCopiedText by remember { mutableStateOf(false) }
                        Button(
                            onClick = {
                                isCopiedText = true
                                viewModel.triggerPushNotification("WhatsApp Invite Copied! Send to friends to split delivery costs 🚀")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7F27)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isCopiedText) "Invite Link Copied! 🤳" else "Copy WhatsApp Invite & Code 📱", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // Active contributors list
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Active Basket Participants (${contributors.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    contributors.forEach { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(c.avatarColor)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = (c.name.firstOrNull() ?: '?').toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = c.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            
                            val itemsCount = c.items.sumOf { it.quantity }
                            Text(
                                text = if (itemsCount > 0) "$itemsCount items added" else "Deciding...",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Simulate additions section (extremely fun!)
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Simulate Friend Cart Selections",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 4.dp),
                textAlign = TextAlign.Left
            )
            Text(
                text = "Simulate what happens when Tunde, Chidi, or Amaka adds items into the optimized combined queue:",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FriendSimulatorButton(
                    friendName = "Tunde",
                    product = viewModel.productsList.firstOrNull { it.id == "tp_smokey_jollof" } ?: viewModel.productsList[0],
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
                FriendSimulatorButton(
                    friendName = "Chidi",
                    product = viewModel.productsList.firstOrNull { it.id == "cr_refuel_spicy" } ?: viewModel.productsList[0],
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
                FriendSimulatorButton(
                    friendName = "Amaka",
                    product = viewModel.productsList.firstOrNull { it.id == "med_panadol" } ?: viewModel.productsList[0],
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Budget split breakdown feature
        if (cartItems.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Automatic Budget Split breakdown",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val splits = viewModel.getBillSplitBreakdown()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        splits.forEach { (name, amt) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "$name pays:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(text = "₦${amt.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Go shopping btn
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onGoShopping,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Browse More Partner Menus", color = Color.White)
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun FriendSimulatorButton(
    friendName: String,
    product: Product,
    viewModel: OrderAtOnceViewModel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .clickable { viewModel.addGroupFriendItem(friendName, product) }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Add for $friendName", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = product.name, fontSize = 9.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Parses hex color strings safely into Compose Color objects.
 */
fun parseHexColor(hexStr: String, fallback: Color = Color(0xFF0A5C36)): Color {
    return try {
        val clean = hexStr.replace("0x", "").replace("#", "").trim()
        val longVal = clean.toLong(16)
        if (clean.length <= 6) {
            Color(longVal or 0xFF000000)
        } else {
            Color(longVal)
        }
    } catch (e: Exception) {
        fallback
    }
}
