package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.MarketplaceSection
import com.example.data.model.UserRole
import com.example.ui.components.AfricanPrintPatternStrip
import com.example.ui.components.CurrencySwitcher
import com.example.ui.components.GoldTapeMeasureDivider
import com.example.ui.screens.*
import com.example.ui.state.MainDestination
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AfricanOneTheme {
                AfricanOneApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AfricanOneApp(viewModel: MarketplaceViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MainDestination.HOME.route

    val cartCount = remember(state.currentUser, state.snapshot.cartItems) {
        val uid = state.currentUser?.id ?: return@remember 0
        state.snapshot.cartItems.filter { it.buyerId == uid }.sumOf { it.quantity }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    fun navigateTo(dest: MainDestination) {
        navController.navigate(dest.route) {
            launchSingleTop = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = CharcoalSurface,
                drawerContentColor = WarmCream
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("African One 101", style = MaterialTheme.typography.headlineSmall, color = HeritageGold)
                    Text("Africa to the world. Wear your heritage.", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    Spacer(Modifier.height(8.dp))
                    GoldTapeMeasureDivider(showEndpoints = false)
                }
                val menuDestinations = buildList {
                    add(MainDestination.HOME to Icons.Filled.Home)
                    add(MainDestination.SHOP to Icons.Filled.Checkroom)
                    add(MainDestination.FABRICS to Icons.Filled.Layers)
                    add(MainDestination.CUSTOM to Icons.Filled.Straighten)
                    add(MainDestination.CRAFTS to Icons.Filled.Handyman)
                    add(MainDestination.CREATORS to Icons.Filled.Groups)
                    add(MainDestination.OCCASIONS to Icons.Filled.Celebration)
                    add(MainDestination.COMPLETE_THE_LOOK to Icons.Filled.AutoAwesome)
                    add(MainDestination.SELL_WITH_US to Icons.Filled.Storefront)
                    add(MainDestination.HOME_AND_ART to Icons.Filled.Weekend)
                    if (state.currentUser?.role == UserRole.SELLER.name) {
                        add(MainDestination.SELLER_DASHBOARD to Icons.Filled.Dashboard)
                    }
                    if (state.currentUser?.role == UserRole.ADMIN.name) {
                        add(MainDestination.ADMIN_DASHBOARD to Icons.Filled.AdminPanelSettings)
                    }
                    add(MainDestination.INFO to Icons.Filled.Info)
                    add(MainDestination.WEB_PREVIEW to Icons.Filled.Language)
                }
                menuDestinations.forEach { (dest, icon) ->
                    NavigationDrawerItem(
                        icon = { Icon(icon, contentDescription = null, tint = HeritageGold) },
                        label = {
                            Text(
                                text = dest.label,
                                color = WarmCream
                            )
                        },
                        selected = currentRoute == dest.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navigateTo(dest)
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = ElevatedCard,
                            unselectedContainerColor = CharcoalSurface
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedCard,
                        contentColor = WarmCream,
                        actionColor = HeritageGold
                    )
                }
            },
            topBar = {
                Column(modifier = Modifier.background(ObsidianBlack)) {
                    AfricanPrintPatternStrip()
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = ObsidianBlack,
                            titleContentColor = WarmCream
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("drawer_menu_btn")
                            ) {
                                Icon(Icons.Filled.Menu, contentDescription = "Open menu", tint = HeritageGold)
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Straighten,
                                    contentDescription = "Tape Measure Emblem",
                                    tint = HeritageGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "African One 101",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HeritageGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            CurrencySwitcher(
                                current = state.currency,
                                onSelect = { viewModel.setCurrency(it) }
                            )
                            IconButton(
                                onClick = { navigateTo(MainDestination.CART) },
                                modifier = Modifier.testTag("top_cart_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (cartCount > 0) {
                                            Badge(containerColor = KitengeOrange, contentColor = WarmCream) {
                                                Text(cartCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.ShoppingBag, contentDescription = "Cart", tint = HeritageGold)
                                }
                            }
                        }
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = CharcoalSurface,
                    contentColor = HeritageGold
                ) {
                    val bottomItems = buildList {
                        add(MainDestination.HOME to Icons.Filled.Home)
                        add(MainDestination.SHOP to Icons.Filled.Checkroom)
                        add(MainDestination.FABRICS to Icons.Filled.Layers)
                        add(MainDestination.CUSTOM to Icons.Filled.Straighten)
                        when (state.currentUser?.role) {
                            UserRole.ADMIN.name -> add(MainDestination.ADMIN_DASHBOARD to Icons.Filled.AdminPanelSettings)
                            UserRole.SELLER.name -> add(MainDestination.SELLER_DASHBOARD to Icons.Filled.Storefront)
                            else -> add(MainDestination.BUYER_ACCOUNT to Icons.Filled.Person)
                        }
                    }
                    bottomItems.forEach { (dest, icon) ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTo(dest) },
                            icon = { Icon(icon, contentDescription = dest.label) },
                            label = { Text(dest.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ObsidianBlack,
                                selectedTextColor = HeritageGold,
                                indicatorColor = HeritageGold,
                                unselectedIconColor = MutedSand,
                                unselectedTextColor = MutedSand
                            ),
                            modifier = Modifier.testTag("bottom_nav_${dest.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!state.isLoaded) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = HeritageGold)
                    }
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = MainDestination.HOME.route
                    ) {
                        composable(MainDestination.HOME.route) {
                            HomeScreen(state, viewModel, onNavigate = { navigateTo(it) })
                        }
                        composable(MainDestination.SHOP.route) {
                            CatalogBrowseScreen(
                                title = "Shop Heritage Fashion",
                                subtitle = "Ready-made & tailored print clothing (Women, Men, Kids, Plus Size)",
                                fixedSection = MarketplaceSection.SHOP,
                                state = state,
                                viewModel = viewModel,
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                }
                            )
                        }
                        composable(MainDestination.FABRICS.route) {
                            CatalogBrowseScreen(
                                title = "Authentic Fabrics",
                                subtitle = "Kitenge, Ankara, Kente & Bark Cloth by the yard, 6-yd piece, or roll",
                                fixedSection = MarketplaceSection.FABRICS,
                                state = state,
                                viewModel = viewModel,
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                }
                            )
                        }
                        composable(MainDestination.CRAFTS.route) {
                            CatalogBrowseScreen(
                                title = "Handcrafts & Artisan Work",
                                subtitle = "Beadwork, weaving, bark cloth, leather, wood, pottery & jewellery",
                                fixedSection = MarketplaceSection.CRAFTS,
                                state = state,
                                viewModel = viewModel,
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                }
                            )
                        }
                        composable(MainDestination.OCCASIONS.route) {
                            CatalogBrowseScreen(
                                title = "Shop by Occasion",
                                subtitle = "Weddings, Kwanjula introductions, Graduation, Office, Church & Christmas",
                                fixedSection = null,
                                initialOccasion = state.selectedOccasionFilter,
                                state = state,
                                viewModel = viewModel,
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                }
                            )
                        }
                        composable(MainDestination.CUSTOM.route) {
                            CustomRequestsScreen(
                                state = state,
                                viewModel = viewModel,
                                onRequireAuth = { navigateTo(MainDestination.AUTH) }
                            )
                        }
                        composable(MainDestination.CREATORS.route) {
                            CreatorsDirectoryScreen(
                                state = state,
                                onOpenCreator = { cid ->
                                    viewModel.selectCreator(cid)
                                    navigateTo(MainDestination.CREATOR_DETAIL)
                                },
                                onApplyToSell = { navigateTo(MainDestination.SELL_WITH_US) }
                            )
                        }
                        composable(MainDestination.CREATOR_DETAIL.route) {
                            CreatorDetailScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                },
                                onRequireAuth = { navigateTo(MainDestination.AUTH) }
                            )
                        }
                        composable(MainDestination.PRODUCT_DETAIL.route) {
                            ProductDetailScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenCreator = { cid ->
                                    viewModel.selectCreator(cid)
                                    navigateTo(MainDestination.CREATOR_DETAIL)
                                },
                                onOpenCompleteLook = { navigateTo(MainDestination.COMPLETE_THE_LOOK) },
                                onRequireAuth = { navigateTo(MainDestination.AUTH) }
                            )
                        }
                        composable(MainDestination.COMPLETE_THE_LOOK.route) {
                            CompleteTheLookScreen(
                                state = state,
                                viewModel = viewModel,
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                }
                            )
                        }
                        composable(MainDestination.HOME_AND_ART.route) {
                            CatalogBrowseScreen(
                                title = "Home & Art & Interior Design",
                                subtitle = "Bark-cloth wall art, carved Muvule furniture, woven lighting & interior textiles",
                                fixedSection = MarketplaceSection.HOME_ART,
                                state = state,
                                viewModel = viewModel,
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                }
                            )
                        }
                        composable(MainDestination.SELL_WITH_US.route) {
                            SellWithUsScreen(
                                state = state,
                                viewModel = viewModel,
                                onSubmitted = { navigateTo(MainDestination.SELLER_DASHBOARD) }
                            )
                        }
                        composable(MainDestination.CART.route) {
                            CartAndCheckoutScreen(
                                state = state,
                                viewModel = viewModel,
                                onRequireAuth = { navigateTo(MainDestination.AUTH) },
                                onOrderPlaced = { navigateTo(MainDestination.BUYER_ACCOUNT) },
                                onBrowseShop = { navigateTo(MainDestination.SHOP) }
                            )
                        }
                        composable(MainDestination.BUYER_ACCOUNT.route) {
                            BuyerAccountScreen(
                                state = state,
                                viewModel = viewModel,
                                onRequireAuth = { navigateTo(MainDestination.AUTH) },
                                onOpenProduct = { pid ->
                                    viewModel.selectProduct(pid)
                                    navigateTo(MainDestination.PRODUCT_DETAIL)
                                },
                                onOpenCustom = { navigateTo(MainDestination.CUSTOM) },
                                onOpenSellerDashboard = { navigateTo(MainDestination.SELLER_DASHBOARD) },
                                onOpenAdminDashboard = { navigateTo(MainDestination.ADMIN_DASHBOARD) },
                                onApplySeller = { navigateTo(MainDestination.SELL_WITH_US) }
                            )
                        }
                        composable(MainDestination.SELLER_DASHBOARD.route) {
                            SellerDashboardScreen(
                                state = state,
                                viewModel = viewModel,
                                onApplySeller = { navigateTo(MainDestination.SELL_WITH_US) }
                            )
                        }
                        composable(MainDestination.ADMIN_DASHBOARD.route) {
                            AdminDashboardScreen(state = state, viewModel = viewModel)
                        }
                        composable(MainDestination.AUTH.route) {
                            AuthScreen(
                                state = state,
                                viewModel = viewModel,
                                onAuthenticated = { user ->
                                    when (user.role) {
                                        UserRole.ADMIN.name -> navigateTo(MainDestination.ADMIN_DASHBOARD)
                                        UserRole.SELLER.name -> navigateTo(MainDestination.SELLER_DASHBOARD)
                                        else -> navigateTo(MainDestination.HOME)
                                    }
                                },
                                onApplyAsSeller = { navigateTo(MainDestination.SELL_WITH_US) }
                            )
                        }
                        composable(MainDestination.INFO.route) {
                            InfoPagesScreen(
                                selectedPage = state.selectedInfoPage,
                                onSelectPage = { viewModel.selectInfoPage(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(MainDestination.WEB_PREVIEW.route) {
                            WebSitePreviewScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
