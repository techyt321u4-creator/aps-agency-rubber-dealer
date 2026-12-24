package com.apsagency.rubberdealer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.apsagency.rubberdealer.data.model.AgencyConstants
import com.apsagency.rubberdealer.data.model.RubberType
import com.apsagency.rubberdealer.ui.AppViewModel
import com.apsagency.rubberdealer.ui.components.ApsLogoImage
import com.apsagency.rubberdealer.ui.screens.*
import com.apsagency.rubberdealer.ui.theme.*
import kotlinx.coroutines.launch

data class NavDestinationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            APSAgencyTheme {
                APSAgencyApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun APSAgencyApp(viewModel: AppViewModel = viewModel()) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val prices by viewModel.prices.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsState()
    val adminEmail by viewModel.adminEmail.collectAsState()
    val authLoading by viewModel.authLoading.collectAsState()
    val authError by viewModel.authError.collectAsState()

    var preselectedSellGrade by remember { mutableStateOf(RubberType.RSS4.label) }

    val allDestinations = listOf(
        NavDestinationItem("home", "Home Dashboard", Icons.Default.Home),
        NavDestinationItem("prices", "Rubber Price", Icons.Default.CurrencyRupee),
        NavDestinationItem("sell", "Rubber Selling", Icons.Default.PointOfSale),
        NavDestinationItem("customers", "Customers", Icons.Default.People),
        NavDestinationItem("orders", "Orders", Icons.Default.Inventory2),
        NavDestinationItem("admin", "Admin Panel", Icons.Default.AdminPanelSettings),
        NavDestinationItem("contact", "Contact Us", Icons.Default.SupportAgent)
    )

    val bottomDestinations = listOf(
        NavDestinationItem("home", "Home", Icons.Default.Home),
        NavDestinationItem("prices", "Prices", Icons.Default.CurrencyRupee),
        NavDestinationItem("sell", "Sell", Icons.Default.PointOfSale),
        NavDestinationItem("orders", "Orders", Icons.Default.Inventory2),
        NavDestinationItem("customers", "Customers", Icons.Default.People)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"
    val currentTitle = allDestinations.firstOrNull { it.route == currentRoute }?.label ?: AgencyConstants.AGENCY_NAME

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = PureWhite,
                modifier = Modifier.width(290.dp)
            ) {
                Surface(
                    color = ForestGreen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            ApsLogoImage(modifier = Modifier.padding(5.dp))
                        }
                        Column {
                            Text(
                                text = AgencyConstants.AGENCY_NAME,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = AgencyConstants.AGENCY_TAGLINE,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                allDestinations.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                        selected = selected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navigateTo(item.route)
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MintSurface,
                            selectedIconColor = ForestGreen,
                            selectedTextColor = ForestGreen,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextPrimary
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (currentRoute == "home") {
                                ApsLogoImage(modifier = Modifier.size(28.dp))
                            }
                            Text(
                                text = if (currentRoute == "home") AgencyConstants.AGENCY_NAME else currentTitle,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Menu", tint = PureWhite)
                        }
                    },
                    actions = {
                        IconButton(onClick = { navigateTo("admin") }) {
                            Icon(
                                imageVector = if (isAdminLoggedIn) Icons.Default.VerifiedUser else Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin Panel",
                                tint = PureWhite
                            )
                        }
                        IconButton(onClick = { navigateTo("contact") }) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Contact Us",
                                tint = PureWhite
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ForestGreen,
                        titleContentColor = PureWhite
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = PureWhite,
                    tonalElevation = 4.dp
                ) {
                    bottomDestinations.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1) },
                            selected = selected,
                            onClick = { navigateTo(item.route) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ForestGreen,
                                selectedTextColor = ForestGreen,
                                indicatorColor = MintSurface,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            prices = prices,
                            orders = orders,
                            sales = sales,
                            onNavigate = { route -> navigateTo(route) }
                        )
                    }
                    composable("prices") {
                        RubberPriceScreen(
                            prices = prices,
                            isAdminLoggedIn = isAdminLoggedIn,
                            onUpdatePrice = { gradeId, newPrice, note ->
                                viewModel.updateRubberPrice(gradeId, newPrice, note)
                            },
                            onNavigateToAdmin = { navigateTo("admin") },
                            onSellWithGrade = { grade ->
                                preselectedSellGrade = grade
                                navigateTo("sell")
                            }
                        )
                    }
                    composable("sell") {
                        RubberSellingScreen(
                            prices = prices,
                            customers = customers,
                            initialGrade = preselectedSellGrade,
                            onSubmitSale = { name, phone, type, qty, pricePerKg, status ->
                                viewModel.recordSale(name, phone, type, qty, pricePerKg, status)
                            }
                        )
                    }
                    composable("customers") {
                        CustomersScreen(
                            customers = customers,
                            sales = sales,
                            onAddCustomer = { name, phone, place, status ->
                                viewModel.addCustomer(name, phone, place, status)
                            },
                            onTogglePaymentStatus = { id ->
                                viewModel.toggleCustomerPayment(id)
                            }
                        )
                    }
                    composable("orders") {
                        OrdersScreen(
                            orders = orders,
                            onCreateOrder = { name, phone, type, qty, notes ->
                                viewModel.createOrder(name, phone, type, qty, notes)
                            },
                            onMarkCompleted = { id -> viewModel.markOrderCompleted(id) },
                            onDeleteOrder = { id -> viewModel.deleteOrder(id) }
                        )
                    }
                    composable("admin") {
                        AdminScreen(
                            isAdminLoggedIn = isAdminLoggedIn,
                            adminEmail = adminEmail,
                            authLoading = authLoading,
                            authError = authError,
                            prices = prices,
                            customers = customers,
                            orders = orders,
                            sales = sales,
                            onLogin = { email, password ->
                                viewModel.loginAdmin(email, password) {}
                            },
                            onDemoLogin = { viewModel.loginDemoAdmin() },
                            onClearAuthError = { viewModel.clearAuthError() },
                            onLogout = { viewModel.logoutAdmin() },
                            onUpdatePrice = { gradeId, newPrice, note ->
                                viewModel.updateRubberPrice(gradeId, newPrice, note)
                            },
                            onSeedSampleData = { viewModel.seedSampleData() },
                            onNavigate = { route -> navigateTo(route) }
                        )
                    }
                    composable("contact") {
                        ContactScreen()
                    }
                }
            }
        }
    }
}
