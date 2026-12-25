package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.ui.screens.CheckoutOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MissingPartRequestOverlay
import com.example.ui.screens.OrderReceiptDialog
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PartDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VehicleSelectorSheet
import com.example.ui.state.MainViewModel
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.QitaaGhiyarTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun QitaaGhiyarApp(
    viewModel: MainViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    QitaaGhiyarTheme(darkTheme = state.isDarkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isExpanded && state.selectedPart == null && !state.checkout.isVisible && !state.showMissingRequestSheet) {
                        BottomNavBar(
                            currentTab = state.currentTab,
                            ordersBadgeCount = state.totalQuotesCount,
                            onSelectTab = viewModel::selectTab,
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isExpanded && state.selectedPart == null && !state.checkout.isVisible && !state.showMissingRequestSheet) {
                        SideNavRail(
                            currentTab = state.currentTab,
                            ordersBadgeCount = state.totalQuotesCount,
                            onSelectTab = viewModel::selectTab,
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        val selectedPart = state.selectedPart
                        if (selectedPart != null) {
                            PartDetailScreen(
                                part = selectedPart,
                                onBack = { viewModel.openPartDetails(null) },
                                onAddToCart = { part, qty -> viewModel.addToCart(part, qty) },
                                onBuyNow = { part, qty -> viewModel.startDirectCheckout(part, qty) },
                                onNotify = viewModel::emitToast,
                            )
                        } else {
                            AnimatedContent(
                                targetState = state.currentTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tab_content",
                            ) { tab ->
                                when (tab) {
                                    AppTab.HOME -> HomeScreen(
                                        selectedVehicle = state.selectedVehicle,
                                        featuredParts = state.allParts.filter { it.featured },
                                        suppliers = viewModel.repository.suppliers,
                                        cartCount = state.cartCount,
                                        isDarkTheme = state.isDarkTheme,
                                        onToggleTheme = { viewModel.toggleDarkTheme(!state.isDarkTheme) },
                                        onOpenCart = viewModel::openCartCheckout,
                                        onOpenSearch = { viewModel.selectTab(AppTab.SEARCH) },
                                        onOpenVehicleSelector = { viewModel.openVehicleSelector(true) },
                                        onSelectCategory = viewModel::openCategoryFromHome,
                                        onOpenPartDetails = viewModel::openPartDetails,
                                        onQuickAddToCart = { viewModel.addToCart(it, 1) },
                                        onOpenMissingRequest = { viewModel.openMissingRequestSheet(true) },
                                        onSelectSupplier = { viewModel.openSearchForSupplier(it.nameAr) },
                                    )

                                    AppTab.SEARCH -> SearchScreen(
                                        filters = state.filters,
                                        results = state.filteredParts,
                                        repository = viewModel.repository,
                                        onQueryChange = viewModel::updateQuery,
                                        onBrandChange = viewModel::updateBrandFilter,
                                        onModelChange = viewModel::updateModelFilter,
                                        onYearChange = viewModel::updateYearFilter,
                                        onEngineChange = viewModel::updateEngineFilter,
                                        onCategoryToggle = viewModel::updateCategoryFilter,
                                        onConditionChange = viewModel::updateConditionFilter,
                                        onClearFilters = viewModel::clearFilters,
                                        onOpenPartDetails = viewModel::openPartDetails,
                                        onQuickAddToCart = { viewModel.addToCart(it, 1) },
                                        onOpenMissingRequest = { viewModel.openMissingRequestSheet(true) },
                                    )

                                    AppTab.ORDERS -> OrdersScreen(
                                        selectedSubTab = state.ordersSubTabIndex,
                                        orders = state.orders,
                                        missingRequests = state.missingRequests,
                                        onSelectSubTab = viewModel::selectOrdersSubTab,
                                        onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                        onCancelOrder = viewModel::cancelOrder,
                                        onShowReceipt = viewModel::showReceipt,
                                        onAcceptQuote = viewModel::acceptQuoteAndCheckout,
                                        onOpenMissingRequest = { viewModel.openMissingRequestSheet(true) },
                                        onBrowseParts = { viewModel.selectTab(AppTab.SEARCH) },
                                    )

                                    AppTab.PROFILE -> ProfileScreen(
                                        isDarkTheme = state.isDarkTheme,
                                        isSellerMode = state.isSellerMode,
                                        savedVehicles = state.savedVehicles,
                                        ordersCount = state.orders.size,
                                        sellerSalesDzd = state.sellerActiveSalesDzd,
                                        sellerPendingOrders = state.sellerPendingOrdersCount,
                                        onToggleTheme = viewModel::toggleDarkTheme,
                                        onToggleSellerMode = viewModel::toggleSellerMode,
                                        onSelectSavedVehicle = { viewModel.applySelectedVehicle(it, alsoFilterSearch = true) },
                                        onAddQuickListing = viewModel::addSellerQuickListing,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-screen Checkout Overlay
            if (state.checkout.isVisible) {
                CheckoutOverlay(
                    state = state.checkout,
                    wilayas = viewModel.wilayas,
                    shippingFeeDzd = viewModel.currentShippingFee(),
                    isSandboxMode = viewModel.isSandboxPayment,
                    onDismiss = viewModel::dismissCheckout,
                    onUpdateCartQty = viewModel::updateCartQuantity,
                    onUpdateForm = viewModel::updateCheckoutForm,
                    onFillDemoCard = viewModel::fillDemoCard,
                    onSubmit = viewModel::submitCheckout,
                    onVerifyOtp = viewModel::verifyOtpAndCompleteOrder,
                )
            }

            // Missing Part Request Overlay
            if (state.showMissingRequestSheet) {
                MissingPartRequestOverlay(
                    defaultVehicle = state.selectedVehicle,
                    wilayas = viewModel.wilayas,
                    onDismiss = { viewModel.openMissingRequestSheet(false) },
                    onSubmit = viewModel::submitMissingPartRequest,
                )
            }

            // Quick Vehicle Selector Modal Sheet
            if (state.showVehicleSelector) {
                VehicleSelectorSheet(
                    currentVehicle = state.selectedVehicle,
                    repository = viewModel.repository,
                    onDismiss = { viewModel.openVehicleSelector(false) },
                    onApply = { selection, filterSearch ->
                        viewModel.applySelectedVehicle(selection, filterSearch)
                    },
                )
            }

            // Order Receipt Dialog
            val receiptOrder = state.selectedOrderForReceipt
            if (receiptOrder != null) {
                OrderReceiptDialog(
                    order = receiptOrder,
                    onDismiss = { viewModel.showReceipt(null) },
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    currentTab: AppTab,
    ordersBadgeCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        AppTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val icon = when (tab) {
                AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                AppTab.SEARCH -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
                AppTab.ORDERS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
                AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
            }

            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == AppTab.ORDERS && ordersBadgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = OrangeAccent,
                                    contentColor = Color.White,
                                ) {
                                    Text(ordersBadgeCount.toString())
                                }
                            }
                        ) {
                            Icon(icon, contentDescription = tab.labelAr)
                        }
                    } else {
                        Icon(icon, contentDescription = tab.labelAr)
                    }
                },
                label = {
                    Text(
                        text = tab.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = OrangeAccent,
                    selectedTextColor = OrangeAccent,
                    indicatorColor = OrangeAccent.copy(alpha = 0.14f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_${tab.route}"),
            )
        }
    }
}

@Composable
private fun SideNavRail(
    currentTab: AppTab,
    ordersBadgeCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        AppTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val icon = when (tab) {
                AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                AppTab.SEARCH -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
                AppTab.ORDERS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
                AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == AppTab.ORDERS && ordersBadgeCount > 0) {
                        BadgedBox(badge = { Badge { Text(ordersBadgeCount.toString()) } }) {
                            Icon(icon, contentDescription = tab.labelAr)
                        }
                    } else {
                        Icon(icon, contentDescription = tab.labelAr)
                    }
                },
                label = { Text(tab.labelAr) },
            )
        }
    }
}
