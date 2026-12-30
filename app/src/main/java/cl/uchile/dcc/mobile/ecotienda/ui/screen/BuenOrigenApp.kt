package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.toConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.data.repository.CartRepository
import cl.uchile.dcc.mobile.ecotienda.ui.component.BottomNavigationBar
import cl.uchile.dcc.mobile.ecotienda.ui.component.CartFeedbackNotification
import cl.uchile.dcc.mobile.ecotienda.ui.component.CartFeedbackType
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.ui.component.FilterBottomSheet
import cl.uchile.dcc.mobile.ecotienda.ui.component.NotificationIconButton
import cl.uchile.dcc.mobile.ecotienda.ui.theme.CustomBrandTitleStyle
import cl.uchile.dcc.mobile.ecotienda.viewmodel.AuthViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.BlogViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.CartAddResult
import cl.uchile.dcc.mobile.ecotienda.viewmodel.CartViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.MainScreenViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.ProducerDetailViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.ProductDetailViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.SearchViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoTiendaApp(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    mainScreenViewModel: MainScreenViewModel = viewModel(),
    producerViewModel: ProducerDetailViewModel = viewModel(),
    productViewModel: ProductDetailViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    searchViewModel: SearchViewModel = viewModel(),
    blogViewModel: BlogViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentScreen = ScreenRoutes.entries.find { it.route == currentRoute } ?: ScreenRoutes.HOME

    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0

    val selectedProducer by producerViewModel.selectedProducer.collectAsState()
    val productDetailState by productViewModel.uiState.collectAsState()
    val cartState by cartViewModel.cart.collectAsState()
    val cartCheckoutState by cartViewModel.checkoutState.collectAsState()
    val authState by authViewModel.state.collectAsState()
    val blogState by blogViewModel.uiState.collectAsState()
    val searchUiState by searchViewModel.uiState.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var isHomeProducerList by remember { mutableStateOf(false) }
    var cartFeedback by remember { mutableStateOf<CartFeedbackType?>(null) }
    var cartFeedbackJob by remember { mutableStateOf<Job?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun showCartFeedback(type: CartFeedbackType) {
        cartFeedbackJob?.cancel()
        cartFeedback = type
        cartFeedbackJob = scope.launch {
            delay(1_000)
            cartFeedback = null
        }
    }

    fun addAndNotify(product: Product, quantity: Int, openCart: Boolean = false) {
        val result = cartViewModel.addToCart(product, quantity)
        val message = when (result) {
            CartAddResult.NO_STOCK -> "Sin stock"
            CartAddResult.AT_MAX, CartAddResult.LIMITED -> "Máximo 3 unidades"
            CartAddResult.ADDED -> "Añadido: ${product.productName}"
        }
        when (result) {
            CartAddResult.ADDED, CartAddResult.LIMITED -> showCartFeedback(CartFeedbackType.SUCCESS)
            CartAddResult.NO_STOCK -> showCartFeedback(CartFeedbackType.ERROR)
            CartAddResult.AT_MAX -> {
                scope.launch { snackbarHostState.showSnackbar(message) }
            }
        }
        /* Snackbar anterior para avisos de agregado y falta de stock:
        if (!(result == CartAddResult.ADDED && openCart)) {
            scope.launch { snackbarHostState.showSnackbar(message) }
        }
        */
        if (openCart && result != CartAddResult.NO_STOCK) {
            navController.navigate(ScreenRoutes.CART.route)
        }
    }

    val appContext = LocalContext.current.applicationContext
    var catalogProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var catalogProducers by remember { mutableStateOf<List<Producer>>(emptyList()) }
    val productsById = catalogProducts.associateBy { it.id }
    val cartCo2Kg = cartState.items.sumOf { item ->
        (productsById[item.productId]?.co2Avoided ?: 0.0) * item.quantity
    }
    val cartGreenPoints = cartState.items.sumOf { item ->
        (productsById[item.productId]?.greenPoints ?: 0) * item.quantity
    }
    val cartQuantityCaps = cartState.items.associate { item ->
        val product = productsById[item.productId]
        val cap = when {
            product == null -> CartRepository.MAX_UNITS_PER_PRODUCT
            !product.available || product.stock <= 0 -> 1
            else -> minOf(CartRepository.MAX_UNITS_PER_PRODUCT, product.stock).coerceAtLeast(1)
        }
        item.productId to cap
    }

    var favoriteIds by remember { mutableStateOf(setOf<String>()) }
    var favoritesReady by remember { mutableStateOf(false) }
    var recentProductIds by remember { mutableStateOf(listOf<String>()) }
    var previousLoggedIn by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(authState.isLoggedIn) {
        favoritesReady = false
        val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)
            ?.container
        if (previousLoggedIn == true && !authState.isLoggedIn) {
            cartViewModel.clearCartState()
        }
        val cached = container?.customerRepository?.cachedFavoriteIds()
        if (cached != null) {
            favoriteIds = cached
        } else if (!authState.isLoggedIn) {
            favoriteIds = emptySet()
        }
        if (authState.isLoggedIn && container != null) {
            val backendFavs = container.customerRepository.getFavorites()
            if (backendFavs != null) {
                if (backendFavs.isNotEmpty()) {
                    val ids = backendFavs.map { it.id.toString() }.toSet()
                    favoriteIds = ids
                    container.customerRepository.saveFavoriteIds(ids)
                } else if (cached.isNullOrEmpty()) {
                    favoriteIds = emptySet()
                    container.customerRepository.saveFavoriteIds(emptySet())
                } else {
                    cached.forEach { id -> container.customerRepository.addFavorite(id) }
                }
            }
            val backendOrders = container.customerRepository.getOrders()
            if (backendOrders.isNotEmpty()) {
                val confirmedOrders = backendOrders.map { it.toConfirmedOrder() }
                cartViewModel.setBackendOrders(confirmedOrders)
            }
            val backendAddresses = container.customerRepository.getAddresses()
            if (backendAddresses.isNotEmpty()) {
                val defaultAddr = backendAddresses.firstOrNull { it.isDefault } ?: backendAddresses.first()
                cartViewModel.updateShippingForm { current ->
                    current.copy(
                        commune = defaultAddr.commune,
                        street = defaultAddr.street,
                        number = defaultAddr.streetNumber,
                        apartment = defaultAddr.apartment.orEmpty(),
                    )
                }
            }
        }
        favoritesReady = true
        previousLoggedIn = authState.isLoggedIn
    }

    LaunchedEffect(favoritesReady, authState.isLoggedIn, catalogProducts.isEmpty()) {
        if (!favoritesReady || authState.isLoggedIn || catalogProducts.isEmpty() || favoriteIds.isNotEmpty()) {
            return@LaunchedEffect
        }
        val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)
            ?.container
        if (container?.customerRepository?.cachedFavoriteIds() != null) return@LaunchedEffect
        val seeded = catalogProducts
            .filter { it.greenPoints > 0 }
            .map { it.id }
            .take(2)
            .toSet()
            .ifEmpty { catalogProducts.take(2).map { it.id }.toSet() }
        favoriteIds = seeded
        container?.customerRepository?.saveFavoriteIds(seeded)
    }

    fun openProduct(product: Product) {
        recentProductIds = (listOf(product.id) + recentProductIds.filter { it != product.id }).take(8)
        productViewModel.selectProduct(product)
        navController.navigate(ScreenRoutes.PRODUCTPAGE.route)
    }

    fun toggleFavorite(product: Product) {
        val adding = product.id !in favoriteIds
        val updated = if (adding) {
            favoriteIds + product.id
        } else {
            favoriteIds - product.id
        }
        favoriteIds = updated
        scope.launch {
            val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)?.container
            container?.customerRepository?.saveFavoriteIds(updated)
            if (container != null && authState.isLoggedIn) {
                if (adding) {
                    container.customerRepository.addFavorite(product.id)
                } else {
                    container.customerRepository.removeFavorite(product.id)
                }
            }
            snackbarHostState.showSnackbar(
                if (adding) "Agregado a favoritos: ${product.productName}"
                else "Eliminado de favoritos: ${product.productName}"
            )
        }
    }

    fun reorderOrder(order: ConfirmedOrder) {
        val enriched = order.withCatalog(productsById)
        var added = 0
        enriched.items.forEach { item ->
            val product = productsById[item.productId] ?: return@forEach
            val result = cartViewModel.addToCart(product, item.quantity)
            if (result != CartAddResult.NO_STOCK) added += 1
        }
        scope.launch {
            snackbarHostState.showSnackbar(
                if (added > 0) "Productos agregados al carrito" else "Esos productos ya no están en el catálogo",
            )
        }
    }

    fun notifyPurchase(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun visitOrderProducer(producerId: String) {
        val producer = catalogProducers.firstOrNull { it.id == producerId }
        if (producer == null) {
            notifyPurchase("No encontramos la tienda de este pedido.")
            return
        }
        producerViewModel.selectProducer(producer)
        navController.navigate(ScreenRoutes.PRODUCERPAGE.route)
    }

    // La sesión local decide el destino. El catálogo sigue cargando en paralelo.
    LaunchedEffect(authState.sessionReady) {
        if (!authState.sessionReady) return@LaunchedEffect
        val destination = if (authState.isLoggedIn || authState.isGuest) {
            ScreenRoutes.HOME.route
        } else {
            ScreenRoutes.ONBOARDING.route
        }
        if (navController.currentDestination?.route == ScreenRoutes.LOADING.route) {
            navController.navigate(destination) {
                popUpTo(ScreenRoutes.LOADING.route) { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)
            ?.container ?: return@LaunchedEffect
        catalogProducts = container.productRepository.getAllProduct { parcial ->
            catalogProducts = parcial
        }
        catalogProducers = container.producerRepository.getAllProducers()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (currentScreen.showTopBar && !(currentRoute == ScreenRoutes.HOME.route && isHomeProducerList)) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(start = 16.dp, end = 16.dp, top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_solo),
                                contentDescription = "Logo Buen Origen",
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Buen Origen",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        NotificationIconButton(
                            count = 0,
                            tint = MaterialTheme.colorScheme.secondary,
                            onClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Notificaciones: ¡Envíos gratis en tu primera compra!"
                                    )
                                }
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (!isKeyboardOpen && currentScreen.showBottomBar) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    cartCount = cartState.itemCount,
                    onNavigateTo = { route ->
                        if (route == ScreenRoutes.HOME.route) {
                            // Limpia la búsqueda y los filtros para restaurar el Home original
                            searchViewModel.clearSearch()

                            val returned = navController.popBackStack(
                                ScreenRoutes.HOME.route,
                                inclusive = false,
                            )
                            if (!returned && navController.currentDestination?.route != ScreenRoutes.HOME.route) {
                                navController.navigate(ScreenRoutes.HOME.route) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        } else if (route == ScreenRoutes.HUELLAVERDE.route) {
                            navController.navigate(route) {
                                popUpTo(ScreenRoutes.HOME.route) { inclusive = false }
                                launchSingleTop = true
                                restoreState = false
                            }
                        } else {
                            navController.navigate(route) {
                                popUpTo(ScreenRoutes.HOME.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ScreenRoutes.LOADING.route,
        ) {
            composable(ScreenRoutes.HOME.route) {
                HomeEcoTienda(
                    modifier = Modifier.padding(innerPadding),
                    snackbarHostState = snackbarHostState,
                    productos = catalogProducts,
                    producers = catalogProducers,
                    authViewModel = authViewModel,
                    searchViewModel = searchViewModel,
                    onProductClick = { product -> openProduct(product) },
                    onAgregarClick = { product ->
                        addAndNotify(product, 1)
                    },
                    onProducerClick = { producer ->
                        producerViewModel.selectProducer(producer)
                        navController.navigate(ScreenRoutes.PRODUCERPAGE.route)
                    },
                    onSeeMoreProductsClick = {
                        navController.navigate(ScreenRoutes.CATALOG.route)
                    },
                    articles = blogState.articles,
                    articlesLoading = blogState.isLoading,
                    articlesError = blogState.error,
                    onOpenBlog = {
                        navController.navigate(ScreenRoutes.BLOG.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenArticle = { articleId ->
                        blogViewModel.openArticle(articleId)
                        navController.navigate(ScreenRoutes.ARTICLE.route)
                    },
                    onFilterClick = { showFilterSheet = true },
                    cartProductIds = cartState.items.map { it.productId }.toSet(),
                    favoriteIds = favoriteIds,
                    onToggleFavorite = { product -> toggleFavorite(product) },
                    recentProductIds = recentProductIds,
                    onProducerListActiveChanged = { isHomeProducerList = it },
                )
            }
            composable(ScreenRoutes.CATALOG.route) {
                Catalog(
                    modifier = Modifier.padding(innerPadding),
                    onProductClick = { product -> openProduct(product) },
                    onAgregarClick = { product ->
                        addAndNotify(product, 1)
                    }
                )
            }
            composable(ScreenRoutes.SEARCH.route) {
                SearchScreen(
                    onBack = { navController.popBackStack()
                        searchViewModel.clearSearch()},
                    onSubmitSearch = { query ->
                        searchViewModel.onSearchSubmitted(query)
                        navController.navigate(ScreenRoutes.SEARCH_RESULTS.route)
                    },
                    searchViewModel = searchViewModel,
                    onProductClick = { product -> openProduct(product) },
                    onAddToCart = { product ->
                        addAndNotify(product, 1)
                    }
                )
            }
            composable(ScreenRoutes.SEARCH_RESULTS.route) {
                SearchResultsScreen(
                    searchViewModel = searchViewModel,
                    onBack = { navController.popBackStack()
                        searchViewModel.clearSearch()},
                    onProductClick = { product -> openProduct(product) },
                    onAddToCart = { product ->
                        addAndNotify(product, 1)
                    }
                )
            }
            composable(ScreenRoutes.ABOUT.route) {
                About(
                    modifier = Modifier.padding(innerPadding),
                    producers = catalogProducers,
                    onProducerClick = { producer ->
                        producerViewModel.selectProducer(producer)
                        navController.navigate(ScreenRoutes.PRODUCERPAGE.route)
                    },
                )
            }
            composable(ScreenRoutes.PRODUCERPAGE.route) {
                selectedProducer?.let { producer ->
                    ProducerPage(
                        producer = producer,
                        onBack = { navController.popBackStack() },
                        modifier = Modifier.padding(innerPadding),
                        products = catalogProducts,
                        onProductClick = { product -> openProduct(product) },
                        onAddToCart = { product -> addAndNotify(product, 1) },
                        onSeeCatalog = { navController.navigate(ScreenRoutes.CATALOG.route) },
                        cartProductIds = cartState.items.map { it.productId }.toSet(),
                        favoriteIds = favoriteIds,
                        onToggleFavorite = { product -> toggleFavorite(product) },
                    )
                }
            }
            composable(ScreenRoutes.PRODUCTPAGE.route) {
                productDetailState.product?.let { product ->
                    ProductPage(
                        modifier = Modifier.padding(innerPadding),
                        product = product,
                        onAddToCart = { p, q -> addAndNotify(p, q) },
                        onBack = { navController.popBackStack() },
                        onTakePhoto = { navController.navigate(ScreenRoutes.PHOTOCOMP.route) },
                        onOpenCart = { navController.navigate(ScreenRoutes.CART.route) },
                        alreadyInCart = cartState.quantityOf(product.id) > 0,
                        reviews = productDetailState.reviews,
                        reviewsLoading = productDetailState.reviewsLoading,
                        isFavorite = favoriteIds.contains(product.id),
                        onToggleFavorite = { toggleFavorite(product) },
                    )
                }
            }
            composable(ScreenRoutes.CART.route) {
                Cart(
                    modifier = Modifier.padding(innerPadding),
                    cart = cartState,
                    authViewModel = authViewModel,
                    cartViewModel = cartViewModel,
                    productsById = productsById,
                    productCategories = catalogProducts.associateBy({ it.id }, { it.category }),
                    quantityCaps = cartQuantityCaps,
                    co2Kg = cartCo2Kg,
                    greenPoints = cartGreenPoints,
                    onProductClick = { product -> openProduct(product) },
                    onOpenAddressManagement = {
                        navController.navigate(ScreenRoutes.ADDRESS_MANAGEMENT.route)
                    },
                    onBack = { navController.popBackStack() },
                    onContinueShopping = {
                        navController.navigate(ScreenRoutes.HOME.route) {
                            launchSingleTop = true
                        }
                    },
                    onTrackOrder = {
                        navController.navigate(ScreenRoutes.ORDERS.route) {
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(ScreenRoutes.ACCOUNT.route) {
                AccountGate(
                    modifier = Modifier.padding(innerPadding),
                    authViewModel = authViewModel,
                    snackbarHostState = snackbarHostState,
                    orders = cartCheckoutState.completedOrders,
                    greenPoints = cartCheckoutState.availableGreenPoints,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onEnterApp = {
                        navController.navigate(ScreenRoutes.HOME.route) {
                            popUpTo(ScreenRoutes.ACCOUNT.route) { inclusive = true }
                        }
                    },
                    onLogout = {
                        navController.navigate(ScreenRoutes.HOME.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onSignUp = { navController.navigate(ScreenRoutes.SIGNUP.route) },
                    onForgotPassword = { navController.navigate(ScreenRoutes.FORGOT_PASSWORD.route) },
                    productsById = productsById,
                    producers = catalogProducers,
                    onReorder = { reorderOrder(it) },
                    onSendMessage = { notifyPurchase("Pronto podrás enviar mensajes a la tienda.") },
                    onVisitProducer = { visitOrderProducer(it) },
                    onNotify = { notifyPurchase(it) },
                )
            }

            composable(ScreenRoutes.LOGIN.route) {
                LaunchedEffect(authState.isLoggedIn, authState.isGuest) {
                    if (authState.isLoggedIn || authState.isGuest) {
                        navController.navigate(ScreenRoutes.HOME.route) {
                            popUpTo(ScreenRoutes.LOGIN.route) { inclusive = true }
                        }
                    }
                }

                AccountGate(
                    modifier = Modifier.padding(innerPadding),
                    authViewModel = authViewModel,
                    snackbarHostState = snackbarHostState,
                    orders = cartCheckoutState.completedOrders,
                    greenPoints = cartCheckoutState.availableGreenPoints,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onEnterApp = {
                        navController.navigate(ScreenRoutes.HOME.route) {
                            popUpTo(ScreenRoutes.LOGIN.route) { inclusive = true }
                        }
                    },
                    onLogout = {},
                    onSignUp = { navController.navigate(ScreenRoutes.SIGNUP.route) },
                    onForgotPassword = { navController.navigate(ScreenRoutes.FORGOT_PASSWORD.route) },
                    productsById = productsById,
                    producers = catalogProducers,
                    onReorder = { reorderOrder(it) },
                    onSendMessage = { notifyPurchase("Pronto podrás enviar mensajes a la tienda.") },
                    onVisitProducer = { visitOrderProducer(it) },
                    onNotify = { notifyPurchase(it) },
                )
            }

            composable(ScreenRoutes.ORDERS.route) {
                PurchaseHistoryFlow(
                    modifier = Modifier.padding(innerPadding),
                    orders = cartCheckoutState.completedOrders,
                    productsById = productsById,
                    producers = catalogProducers,
                    onBack = { navController.popBackStack() },
                    onReorder = { reorderOrder(it) },
                    onSendMessage = { notifyPurchase("Pronto podrás enviar mensajes a la tienda.") },
                    onVisitProducer = { visitOrderProducer(it) },
                    onNotify = { notifyPurchase(it) },
                )
            }
            composable(ScreenRoutes.ADDRESS_MANAGEMENT.route) {
                AddressManagementScreen(
                    modifier = Modifier.padding(innerPadding),
                    cartViewModel = cartViewModel,
                    authViewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ScreenRoutes.LOADING.route) {
                LoadingScreen(
                    modifier = Modifier.padding(innerPadding),
                    viewModel = viewModel()
                )
            }
            composable(ScreenRoutes.ONBOARDING.route) {
                OnboardingScreen(
                    onFinished = {
                        navController.navigate(ScreenRoutes.LOGIN.route) {
                            popUpTo(ScreenRoutes.ONBOARDING.route) { inclusive = true }
                        }
                    },
                )
            }

            composable(ScreenRoutes.SIGNUP.route) {
                Signup(
                    authViewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onSuccess = {
                        navController.navigate(ScreenRoutes.HOME.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(ScreenRoutes.FORGOT_PASSWORD.route) {
                ForgotPassword(
                    initialEmail = authState.form.email,
                    onBack = { navController.popBackStack() },
                    onBackToLogin = {
                        val returned = navController.popBackStack(
                            ScreenRoutes.LOGIN.route,
                            inclusive = false,
                        )
                        if (!returned) {
                            navController.popBackStack()
                        }
                    },
                )
            }

            composable(ScreenRoutes.BLOG.route) {
                BlogScreen(
                    modifier = Modifier.padding(innerPadding),
                    articles = blogState.articles,
                    isLoading = blogState.isLoading,
                    error = blogState.error,
                    onOpenArticle = { articleId ->
                        blogViewModel.openArticle(articleId)
                        navController.navigate(ScreenRoutes.ARTICLE.route)
                    },
                )
            }
            composable(ScreenRoutes.ARTICLE.route) {
                ArticleScreen(
                    modifier = Modifier.padding(innerPadding),
                    detail = blogState.detail,
                    isLoading = blogState.detailLoading,
                    error = blogState.detailError,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ScreenRoutes.HUELLAVERDE.route) {
                HuellaVerde(
                    modifier = Modifier.padding(innerPadding),
                )
            }

            composable(ScreenRoutes.PHOTOCOMP.route) {
                PhotoComp(
                    modifier = Modifier.padding(innerPadding),
                    product = productDetailState.product,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showFilterSheet) {
            FilterBottomSheet(
                sheetState = sheetState,
                currentFilter = searchUiState.filter,
                searchQuery = searchUiState.query,
                onDismiss = { showFilterSheet = false },
                onApplyFilter = { newFilter ->
                    searchViewModel.updateFilter(newFilter)
                    showFilterSheet = false
                }
            )
        }
        }
        cartFeedback?.let { feedback ->
            CartFeedbackNotification(
                type = feedback,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}
