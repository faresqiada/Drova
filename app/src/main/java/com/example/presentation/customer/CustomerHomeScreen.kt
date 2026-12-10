package com.example.presentation.customer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.domain.model.UserRole
import com.example.presentation.customer.cart.CartScreen
import com.example.presentation.customer.checkout.CheckoutScreen
import com.example.presentation.customer.home.CustomerHomeScreenContent
import com.example.presentation.customer.orders.CustomerOrdersScreen
import com.example.presentation.customer.orders.OrderDetailScreen
import com.example.presentation.customer.orders.OrderTrackingScreen
import com.example.presentation.customer.product.ProductDetailModal
import com.example.presentation.customer.profile.CustomerProfileScreen
import com.example.presentation.customer.restaurant.RestaurantDetailScreen
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    customerViewModel: CustomerViewModel,
    onRoleSwitch: (UserRole) -> Unit,
    onContactUs: () -> Unit,
    onFeedback: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val currentTab by customerViewModel.currentTab.collectAsState()
    val currentDestination by customerViewModel.currentDestination.collectAsState()
    val currentUser by customerViewModel.currentUser.collectAsState()
    val selectedAddress by customerViewModel.selectedAddress.collectAsState()
    val savedAddresses by customerViewModel.savedAddresses.collectAsState()
    val hasDeliveryAddress by customerViewModel.hasDeliveryAddress.collectAsState()
    val cartItemCount by customerViewModel.cartItemCount.collectAsState()
    val cartSubtotal by customerViewModel.cartSubtotalEgp.collectAsState()
    val activeOrders by customerViewModel.activeCustomerOrders.collectAsState()
    val restaurants by customerViewModel.restaurants.collectAsState()
    val allOrders by customerViewModel.allOrders.collectAsState()

    // Sub-screens state
    val activeRestaurant by customerViewModel.activeRestaurant.collectAsState()
    val productDetailItem by customerViewModel.productDetailItem.collectAsState()
    val productDetailRestaurant by customerViewModel.productDetailRestaurant.collectAsState()
    val trackingOrder by customerViewModel.currentTrackingOrder.collectAsState()
    val conflictItemPending by customerViewModel.conflictItemPending.collectAsState()

    var showAddressSelectorSheet by remember { mutableStateOf(false) }

    // Intercept back button when not on main screen
    BackHandler(enabled = currentDestination !is CustomerDestination.Main) {
        customerViewModel.navigateBack()
    }

    // Main Scaffold Layout
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("customer_root_screen"),
        topBar = {
            if (currentDestination is CustomerDestination.Main) {
                CustomerMainTopBar(
                    selectedAddressLabel = selectedAddress.labelAr,
                    selectedAddressDistrict = selectedAddress.districtAr,
                    hasAddress = hasDeliveryAddress,
                    cartItemCount = cartItemCount,
                    hasOrderUpdate = activeOrders.isNotEmpty(),
                    onAddressClick = { showAddressSelectorSheet = true },
                    onCartClick = { customerViewModel.navigateToCart() },
                    onBellClick = { customerViewModel.selectTab(CustomerTab.ORDERS) }
                )
            }
        },
        bottomBar = {
            if (currentDestination is CustomerDestination.Main) {
                CustomerBottomNavigationBar(
                    currentTab = currentTab,
                    activeOrdersCount = activeOrders.size,
                    cartItemCount = cartItemCount,
                    onTabSelected = { customerViewModel.selectTab(it) },
                    onCartSelected = { customerViewModel.navigateToCart() }
                )
            }
        },
        containerColor = GemColor.Page
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val dest = currentDestination) {
                is CustomerDestination.Main -> {
                    when (currentTab) {
                        CustomerTab.HOME -> {
                            CustomerHomeScreenContent(
                                viewModel = customerViewModel,
                                addressLabel = selectedAddress.labelAr,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        CustomerTab.ORDERS -> {
                            CustomerOrdersScreen(
                                viewModel = customerViewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        CustomerTab.PROFILE -> {
                            CustomerProfileScreen(
                                user = currentUser,
                                viewModel = customerViewModel,
                                onSwitchRole = onRoleSwitch,
                                onContactUs = onContactUs,
                                onFeedback = onFeedback,
                                onLogout = onLogout,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                }

                is CustomerDestination.RestaurantDetail -> {
                    val restaurant = activeRestaurant ?: restaurants.find { it.id == dest.restaurantId }
                    if (restaurant != null) {
                        RestaurantDetailScreen(
                            restaurant = restaurant,
                            viewModel = customerViewModel
                        )
                    }
                }

                is CustomerDestination.Cart -> {
                    CartScreen(viewModel = customerViewModel)
                }

                is CustomerDestination.Checkout -> {
                    CheckoutScreen(viewModel = customerViewModel, onSignInAgain = onLogout)
                }

                is CustomerDestination.OrderTracking -> {
                    val order = trackingOrder ?: allOrders.find { it.id == dest.orderId }
                    if (order != null) {
                        OrderTrackingScreen(
                            order = order,
                            viewModel = customerViewModel
                        )
                    }
                }

                is CustomerDestination.OrderDetail -> {
                    val order = trackingOrder ?: allOrders.find { it.id == dest.orderId }
                    if (order != null) {
                        OrderDetailScreen(
                            order = order,
                            viewModel = customerViewModel
                        )
                    }
                }
            }
        }
    }

    // Product Detail Bottom Sheet Modal
    if (productDetailItem != null && productDetailRestaurant != null) {
        ProductDetailModal(
            item = productDetailItem!!,
            restaurant = productDetailRestaurant!!,
            onDismiss = { customerViewModel.closeProductDetails() },
            onAddToCart = { qty, notes ->
                customerViewModel.addToCart(productDetailRestaurant!!, productDetailItem!!, qty, notes)
            }
        )
    }

    // Cart Conflict Dialog
    if (conflictItemPending != null) {
        val pendingRest = conflictItemPending!!.first
        AlertDialog(
            onDismissRequest = { customerViewModel.dismissCartConflict() },
            title = {
                Text(
                    text = if (isAr) "إفراغ السلة الحالية؟" else "Clear current basket?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = if (isAr)
                        "تحتوي سلتك على طلبات من مطعم آخر. يمكنك الطلب من مطعم واحد فقط في المرة الواحدة. هل تريد إفراغ السلة والبدء مع \"${pendingRest.nameAr}\"؟"
                    else
                        "Your basket has items from another restaurant. Clear it to start ordering from ${pendingRest.nameEn}?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { customerViewModel.confirmClearCartAndAddNewItem() },
                    colors = ButtonDefaults.buttonColors(containerColor = DrovaPrimary),
                    modifier = Modifier.testTag("confirm_cart_clear_btn")
                ) {
                    Text(text = if (isAr) "إفراغ والطلب من ${pendingRest.nameAr}" else "Clear & Order", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { customerViewModel.dismissCartConflict() },
                    modifier = Modifier.testTag("dismiss_cart_clear_btn")
                ) {
                    Text(text = if (isAr) "إلغاء والاحتفاظ بالسلة" else "Cancel")
                }
            }
        )
    }

    // Address Selector Sheet
    if (showAddressSelectorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddressSelectorSheet = false },
            containerColor = DrovaSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = if (isAr) "توصيل الطلب إلى" else "Deliver to",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaDeep
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                savedAddresses.forEach { addr ->
                    val isSelected = addr.id == selectedAddress.id
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) DrovaTurquoiseLight else DrovaSurface,
                        border = BorderStroke(1.dp, if (isSelected) DrovaTurquoise else DrovaBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                customerViewModel.selectAddress(addr)
                                showAddressSelectorSheet = false
                            }
                            .testTag("home_address_option_${addr.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) DrovaPrimary else DrovaTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = addr.labelAr,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DrovaTextPrimary,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = drovaLocalizeDigits("${addr.detailedAddressAr} - ${addr.districtAr}"),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaTextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                DrovaOutlinedButton(
                    text = if (isAr) "إغلاق" else "Close",
                    onClick = { showAddressSelectorSheet = false }
                )
            }
        }
    }
}

@Composable
private fun CustomerMainTopBar(
    selectedAddressLabel: String,
    selectedAddressDistrict: String,
    hasAddress: Boolean,
    cartItemCount: Int,
    hasOrderUpdate: Boolean,
    onAddressClick: () -> Unit,
    onCartClick: () -> Unit,
    onBellClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GemColor.Page)
            .statusBarsPadding()
            .padding(horizontal = GemSize.screenPad, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Address: the pin sits hard against the right edge, the label to its left.
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onAddressClick)
                .testTag("topbar_address_selector")
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = GemColor.Lime,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text("التوصيل إلى", style = GemType.small.copy(fontSize = 11.sp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        // With no address saved yet the header asks for one instead of
                        // printing the empty-state label as if it were a place.
                        text = if (!hasAddress) "حدد عنوان التوصيل"
                        else if (selectedAddressDistrict.isBlank()) selectedAddressLabel
                        else "$selectedAddressLabel، $selectedAddressDistrict",
                        style = GemType.bodyStrong.copy(fontSize = 15.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = GemColor.Text,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Box {
            IconButton(onClick = onCartClick, modifier = Modifier.testTag("topbar_cart_btn")) {
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = "السلة",
                    tint = GemColor.Text,
                    modifier = Modifier.size(23.dp)
                )
            }
            if (cartItemCount > 0) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(GemColor.Lime),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        drovaDigits("$cartItemCount"),
                        style = GemType.smallStrong.copy(color = GemColor.OnLime, fontSize = 9.sp)
                    )
                }
            }
        }

        Box {
            IconButton(onClick = onBellClick) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "التنبيهات",
                    tint = GemColor.Text,
                    modifier = Modifier.size(23.dp)
                )
            }
            if (hasOrderUpdate) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GemColor.Lime)
                )
            }
        }
    }
}

/** The bottom bar: orders counts active orders, the cart counts units in the cart. Nothing else carries a badge. */
internal fun customerNavItems(activeOrdersCount: Int, cartItemCount: Int) = listOf(
    GemNavItem("الرئيسية", Icons.Filled.Home),
    GemNavItem("طلباتي", Icons.Filled.ReceiptLong, activeOrdersCount),
    GemNavItem("السلة", Icons.Filled.ShoppingCart, cartItemCount),
    GemNavItem("حسابي", Icons.Outlined.Person)
)

@Composable
private fun CustomerBottomNavigationBar(
    currentTab: CustomerTab,
    activeOrdersCount: Int,
    cartItemCount: Int,
    onTabSelected: (CustomerTab) -> Unit,
    onCartSelected: () -> Unit
) {
    val items = customerNavItems(activeOrdersCount, cartItemCount)
    val selected = when (currentTab) {
        CustomerTab.HOME -> 0
        CustomerTab.ORDERS -> 1
        CustomerTab.PROFILE -> 3
    }
    GemBottomNav(
        items = items,
        selectedIndex = selected,
        onSelect = { index ->
            when (index) {
                0 -> onTabSelected(CustomerTab.HOME)
                1 -> onTabSelected(CustomerTab.ORDERS)
                2 -> onCartSelected()
                3 -> onTabSelected(CustomerTab.PROFILE)
            }
        }
    )
}
