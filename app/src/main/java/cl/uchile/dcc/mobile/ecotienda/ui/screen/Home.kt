package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.fill.Star as StarFill
import com.adamglin.phosphoricons.regular.Handshake
import com.adamglin.phosphoricons.regular.Leaf
import com.adamglin.phosphoricons.regular.Recycle
import com.adamglin.phosphoricons.regular.WarningCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.data.DefaultData
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.model.ArticleSummary
import cl.uchile.dcc.mobile.ecotienda.ui.component.BlogPreviewSection
import cl.uchile.dcc.mobile.ecotienda.ui.component.HomeSearchRow
import cl.uchile.dcc.mobile.ecotienda.ui.component.ProducerEmprendedorCard
import cl.uchile.dcc.mobile.ecotienda.ui.component.ProducerFilterBottomSheet
import cl.uchile.dcc.mobile.ecotienda.ui.component.ProducerTopBar
import cl.uchile.dcc.mobile.ecotienda.ui.component.producerCategoryMeta
import cl.uchile.dcc.mobile.ecotienda.ui.component.producerCategoryOptions
import cl.uchile.dcc.mobile.ecotienda.ui.component.sustainabilityTagColors
import cl.uchile.dcc.mobile.ecotienda.ui.theme.CustomBrandTitleStyle
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest400
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage100
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage800
import cl.uchile.dcc.mobile.ecotienda.ui.theme.success500
import cl.uchile.dcc.mobile.ecotienda.utils.formatAsCurrency
import cl.uchile.dcc.mobile.ecotienda.viewmodel.AuthViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.SearchViewModel
import cl.uchile.dcc.mobile.ecotienda.ui.component.RemoteImage
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset

private data class BannerSlide(
    val title: String,
    val subtitle: String?,
    val buttonText: String,
    val imageRes: Int,
    val textOnRight: Boolean = false,
)

data class CategoryGridItem(
    val name: String,
    val backgroundColor: Color,
    val searchKeyword: String,
    val iconRes: Int,
)

// Categorías (2x4 visible sin scroll)
private val categoryGridItems = listOf(
    CategoryGridItem("Alimentos", Color(0xFFBE9041), "Alimentos", R.drawable.carrot_cat_alimentos),
    CategoryGridItem(
        "Cuidado Personal",
        Color(0xFF7A8054),
        "Cuidado Personal",
        R.drawable.liquid_bottle_cat_cuidadopersonal
    ),
    CategoryGridItem(
        "Huerto y Jardín",
        Color(0xFF23412F),
        "Huerto",
        R.drawable.plant_cat_huertoyjardin
    ),
    CategoryGridItem(
        "Limpieza del Hogar",
        Color(0xFF8C4727),
        "Limpieza",
        R.drawable.bottle_wine_cat_limpiezadelhogar
    ),
    CategoryGridItem(
        "Aromas y Bienestar",
        Color(0xFF7A8054),
        "Aromas",
        R.drawable.candle_aromasybienestar
    ),
    CategoryGridItem("Ropa y Accesorios", Color(0xFFBE9041), "Ropa", R.drawable.cloth_cat_ropayaccesorios),
    CategoryGridItem("Mascotas", Color(0xFF8C4727), "Mascotas", R.drawable.dog_cat_mascotas),
    CategoryGridItem(
        "Decoración y Artesanías",
        Color(0xFF23412F),
        "Artesanía",
        R.drawable.ear_ring_cat_decoracionyartesanias
    )
)

private val categorySubcategories = mapOf(
    "Alimentos" to listOf("Frutas y verduras", "Snacks saludables", "Conservas", "Café y té", "Miel"),
    "Cuidado Personal" to listOf("Jabones", "Shampoo", "Cremas", "Cepillos"),
    "Huerto" to listOf("Semillas", "Macetas", "Herramientas", "Sustratos"),
    "Limpieza" to listOf("Detergentes", "Lavaloza", "Paños y esponjas"),
    "Aromas" to listOf("Velas", "Aceites esenciales", "Inciensos", "Difusores"),
    "Ropa" to listOf("Poleras", "Polerones", "Pantalones", "Accesorios"),
    "Mascotas" to listOf("Alimentos mascotas", "Juguetes", "Cuidado e higiene"),
    "Artesanía" to listOf("Cerámica", "Madera", "Textiles", "Decoración"),
)

private fun categoryGridItemFor(category: String): CategoryGridItem? {
    val normalizedCategory = category.trim()
    if (
        normalizedCategory.isBlank() ||
        normalizedCategory.equals("Todas las categorías", ignoreCase = true)
    ) {
        return null
    }

    return categoryGridItems.firstOrNull { item ->
        item.name.equals(normalizedCategory, ignoreCase = true) ||
                item.searchKeyword.equals(normalizedCategory, ignoreCase = true) ||
                item.name.contains(normalizedCategory, ignoreCase = true)
    }
}

private fun categoryMatches(product: Product, item: CategoryGridItem): Boolean {
    val productCategory = product.category.lowercase()
    val keyword = item.searchKeyword.lowercase()
    return productCategory.contains(keyword) ||
            (keyword == "ropa" && productCategory.contains("moda")) ||
            (keyword == "artesanía" &&
                    (productCategory.contains("artesan") || productCategory.contains("decor"))) ||
            (keyword == "aromas" && productCategory.contains("bienestar"))
}

private fun subcategoryMatches(product: Product, subcategory: String): Boolean {
    if (subcategory == "Todo") return true

    val normalized = subcategory.trim().lowercase()
    val stem = when {
        normalized.endsWith("es") -> normalized.dropLast(2)
        normalized.endsWith("s") -> normalized.dropLast(1)
        else -> normalized
    }
    return listOf(product.productName, product.description, product.category).any { value ->
        value.lowercase().contains(normalized) || value.lowercase().contains(stem)
    }
}

@Composable
fun HomeEcoTienda(
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState,
    productos: List<Product>,
    producers: List<Producer> = DefaultData.Producer,
    onAgregarClick: (Product) -> Unit,
    onProductClick: (Product) -> Unit,
    onProducerClick: (Producer) -> Unit = {},
    onSeeMoreProductsClick: () -> Unit = {},
    articles: List<ArticleSummary> = emptyList(),
    articlesLoading: Boolean = false,
    articlesError: String? = null,
    onOpenBlog: () -> Unit = {},
    onOpenArticle: (Int) -> Unit = {},
    authViewModel: AuthViewModel = viewModel(),
    searchViewModel: SearchViewModel = viewModel(),
    cartProductIds: Set<String> = emptySet(),
    onFilterClick: () -> Unit = {},
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (Product) -> Unit = {},
    recentProductIds: List<String> = emptyList(),
    onProducerListActiveChanged: (Boolean) -> Unit = {},
) {
    val ui by authViewModel.state.collectAsState()
    val searchUiState by searchViewModel.uiState.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedCategoryName by remember { mutableStateOf<String?>(null) }
    var selectedCategorySubcategory by remember(selectedCategoryName) {
        mutableStateOf("Todo")
    }

    val tabs = listOf("Para ti", "Categorías", "Emprendedores", "Blog")

    LaunchedEffect(ui.isLoggedIn, ui.isGuest) {
        if ((ui.isLoggedIn || ui.isGuest) && !ui.welcomeMessageShown) {
            authViewModel.markWelcomeShown()
            val message = if (ui.isLoggedIn) "Bienvenido ${ui.userEmail ?: ui.form.email}"
            else "Navegando como invitado"
            snackbarHostState.showSnackbar(message = message)
        }
    }

    val filterCategoryItem = categoryGridItemFor(searchUiState.filter.category)
    val selectedCategoryItem = selectedCategoryName?.let(::categoryGridItemFor)
    val categoryBrowseItem = selectedCategoryItem ?: filterCategoryItem
    val isFilterCategoryBrowse = selectedCategoryItem == null && filterCategoryItem != null
    val isCategoryBrowse = categoryBrowseItem != null
    val isSearching = !isCategoryBrowse &&
            (searchUiState.query.isNotBlank() || searchUiState.filter.isActive)
    val isCategoriesGrid = !isSearching && !isCategoryBrowse &&
            selectedTabIndex == 1 && selectedCategoryName == null
    val isProducerList = !isSearching && !isCategoryBrowse && selectedTabIndex == 2
    val homeScroll = rememberScrollState()
    BackHandler(enabled = isCategoryBrowse || isProducerList) {
        if (isProducerList) {
            selectedTabIndex = 0
        } else if (selectedCategoryItem != null) {
            selectedCategoryName = null
            selectedTabIndex = 1
        } else {
            searchViewModel.updateFilter(
                searchUiState.filter.copy(
                    category = "Todas las categorías",
                    productType = "",
                )
            )
        }
    }

    LaunchedEffect(isProducerList) {
        onProducerListActiveChanged(isProducerList)
    }
    DisposableEffect(Unit) {
        onDispose { onProducerListActiveChanged(false) }
    }

    LaunchedEffect(selectedTabIndex, isSearching, categoryBrowseItem?.searchKeyword) {
        homeScroll.scrollTo(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isCategoriesGrid || isProducerList) Modifier
                else Modifier.verticalScroll(homeScroll)
            )
    ) {
        if (isProducerList) {
            EmprendedoresTabContent(
                producers = producers,
                products = productos,
                onBack = { selectedTabIndex = 0 },
                onProducerClick = onProducerClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        } else if (categoryBrowseItem != null) {
            val subcategories = listOf("Todo") +
                    (categorySubcategories[categoryBrowseItem.searchKeyword] ?: emptyList())
            val selectedSubcategory = if (isFilterCategoryBrowse) {
                searchUiState.filter.productType
                    .takeIf { it in subcategories }
                    ?: "Todo"
            } else {
                selectedCategorySubcategory
            }
            val categoryProducts = if (isFilterCategoryBrowse) {
                searchUiState.searchResults
            } else {
                remember(productos, categoryBrowseItem, selectedSubcategory) {
                    productos.filter { product ->
                        categoryMatches(product, categoryBrowseItem) &&
                                subcategoryMatches(product, selectedSubcategory)
                    }
                }
            }

            CategoryBrowseContent(
                category = categoryBrowseItem,
                subcategories = subcategories,
                selectedSubcategory = selectedSubcategory,
                products = categoryProducts,
                isLoading = isFilterCategoryBrowse && searchUiState.isLoading,
                onSubcategorySelected = { subcategory ->
                    if (isFilterCategoryBrowse) {
                        searchViewModel.updateFilter(
                            searchUiState.filter.copy(
                                productType = subcategory.takeUnless { it == "Todo" }.orEmpty()
                            )
                        )
                    } else {
                        selectedCategorySubcategory = subcategory
                    }
                },
                onFilterClick = onFilterClick,
                onProductClick = onProductClick,
                onAgregarClick = onAgregarClick,
                cartProductIds = cartProductIds,
                favoriteIds = favoriteIds,
                onToggleFavorite = onToggleFavorite,
            )
        } else {
            HomeSearchRow(
                query = searchUiState.query,
                onQueryChange = searchViewModel::onQueryChange,
                onSearch = { searchViewModel.onSearchSubmitted(searchUiState.query) },
                onFilterClick = onFilterClick,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (isSearching) {
                SearchResultsInline(
                    query = searchUiState.query,
                    results = searchUiState.searchResults,
                    isLoading = searchUiState.isLoading,
                    onClearSearch = { searchViewModel.clearSearch() },
                    onProductClick = onProductClick,
                    onAgregarClick = onAgregarClick,
                    cartProductIds = cartProductIds,
                    favoriteIds = favoriteIds,
                    onToggleFavorite = onToggleFavorite,
                )
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        itemsIndexed(tabs) { index, title ->
                            val isSelected = selectedTabIndex == index
                            val labelColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                },
                                animationSpec = tween(durationMillis = 200),
                                label = "tabLabel",
                            )
                            val indicatorColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Transparent
                                },
                                animationSpec = tween(durationMillis = 200),
                                label = "tabIndicator",
                            )
                            Column(
                                modifier = Modifier
                                    .width(IntrinsicSize.Max)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable {
                                        selectedTabIndex = index
                                        selectedCategoryName = null
                                    }
                                    .padding(top = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = title,
                                    color = labelColor,
                                    fontWeight = if (isSelected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Medium
                                    },
                                    fontSize = 15.sp,
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(indicatorColor)
                                )
                            }
                        }
                    }
                }

                when (selectedTabIndex) {
                    0 -> ParaTiTabContent(
                        productos = productos,
                        onProductClick = onProductClick,
                        onAgregarClick = onAgregarClick,
                        onSeeMoreProductsClick = {
                            selectedTabIndex = 1
                            selectedCategoryName = null
                        },
                        cartProductIds = cartProductIds,
                        favoriteIds = favoriteIds,
                        onToggleFavorite = onToggleFavorite,
                        recentProductIds = recentProductIds,
                    )

                    1 -> CategoriasTabContent(
                        onSelectCategory = { cat -> selectedCategoryName = cat },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )

                    2 -> Unit

                    3 -> BlogPreviewSection(
                        articles = articles,
                        isLoading = articlesLoading,
                        error = articlesError,
                        onOpenBlog = onOpenBlog,
                        onOpenArticle = onOpenArticle,
                        enableVerticalScroll = false,
                    )
                }
            }
        }
    }
}

// Resultados de búsqueda en vivo en la misma página (Imagen 4)
@Composable
private fun SearchResultsInline(
    query: String,
    results: List<Product>,
    isLoading: Boolean,
    onClearSearch: () -> Unit, // Limpieza
    onProductClick: (Product) -> Unit,
    onAgregarClick: (Product) -> Unit,
    cartProductIds: Set<String> = emptySet(),
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (Product) -> Unit = {},
) {
    Column(
        modifier = Modifier.padding(bottom = 24.dp)
    ) {
        val titleText =
            if (query.isNotBlank()) "Resultados para “$query”" else "Resultados de filtros"
        Text(
            text = titleText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        )

        // Botón que resetea la búsqueda y los filtros
        TextButton(onClick = onClearSearch) {
            Text(
                text = "Volver al inicio ✕",
                color = Color(0xFF8E412E),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }


    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else if (results.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No se encontraron productos que coincidan con tu búsqueda.",
                textAlign = TextAlign.Center,
                color = Color.Gray,
                fontSize = 15.sp
            )
        }
    } else {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val chunkedProducts = results.chunked(2)
            chunkedProducts.forEach { rowProducts ->
                // Card de productos
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    rowProducts.forEach { product ->
                        ProductCompactCard(
                            product = product,
                            onProductClick = { onProductClick(product) },
                            onAgregarClick = { onAgregarClick(product) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            inCart = cartProductIds.contains(product.id),
                            isFavorite = favoriteIds.contains(product.id),
                            onFavoriteClick = { onToggleFavorite(product) },
                        )
                    }
                    if (rowProducts.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
        }
}

// Vista de Categorías con imágenes en cuadrícula (2x4 visible sin scroll)
@Composable
private fun CategoriasTabContent(
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            categoryGridItems.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowItems.forEach { item ->
                        CategoryPhotoCard(
                            item = item,
                            onClick = { onSelectCategory(item.searchKeyword) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBrowseContent(
    category: CategoryGridItem,
    subcategories: List<String>,
    selectedSubcategory: String,
    products: List<Product>,
    isLoading: Boolean,
    onSubcategorySelected: (String) -> Unit,
    onFilterClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAgregarClick: (Product) -> Unit,
    cartProductIds: Set<String>,
    favoriteIds: Set<String>,
    onToggleFavorite: (Product) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = category.name,
                modifier = Modifier.weight(1f),
                style = CustomBrandTitleStyle.copy(
                    fontSize = if (category.name.length > 20) 26.sp else 32.sp,
                ),
                color = forest500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onFilterClick, modifier = Modifier.size(44.dp)) {
                Icon(
                    painter = painterResource(R.drawable.filter),
                    contentDescription = "Filtrar productos de ${category.name}",
                    tint = forest500,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                itemsIndexed(subcategories) { _, subcategory ->
                    val isSelected = subcategory == selectedSubcategory
                    Column(
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { onSubcategorySelected(subcategory) }
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = subcategory,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                forest500
                            },
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 15.sp,
                            maxLines = 1,
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                ),
                        )
                    }
                }
            }
        }

        when {
            isLoading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            products.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No hay productos disponibles en esta categoría.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                products.chunked(2).forEach { rowProducts ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowProducts.forEach { product ->
                            ProductCompactCard(
                                product = product,
                                onProductClick = { onProductClick(product) },
                                onAgregarClick = { onAgregarClick(product) },
                                modifier = Modifier.weight(1f),
                                inCart = cartProductIds.contains(product.id),
                                isFavorite = favoriteIds.contains(product.id),
                                onFavoriteClick = { onToggleFavorite(product) },
                            )
                        }
                        if (rowProducts.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// Tarjeta de categoría de color sólido con ícono y texto.
@Composable
private fun CategoryPhotoCard(
    item: CategoryGridItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(16.dp)

    Card(
        onClick = onClick,
        modifier = modifier
            .dropShadow(
                shape = cardShape,
                shadow = Shadow(
                    radius = 10.dp,
                    spread = 0.dp,
                    color = Color.Black.copy(alpha = 0.08f),
                    offset = DpOffset(x = 0.dp, y = 3.dp),
                ),
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = item.backgroundColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = item.iconRes),
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.White
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ParaTiTabContent(
    productos: List<Product>,
    onProductClick: (Product) -> Unit,
    onAgregarClick: (Product) -> Unit,
    onSeeMoreProductsClick: () -> Unit,
    cartProductIds: Set<String> = emptySet(),
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (Product) -> Unit = {},
    recentProductIds: List<String> = emptyList(),
) {
    val banners = remember {
        listOf(
            BannerSlide(
                title = "Envíos a todo\nChile",
                subtitle = "¡Recibe tus productos sustentables en la puerta de tu hogar!",
                buttonText = "Conocer más",
                imageRes = R.drawable.banner1,
            ),
            BannerSlide(
                title = "Todo café\n25% dcto.",
                subtitle = "Promoción válida hasta el 27 de Diciembre 2026*",
                buttonText = "Comprar ahora",
                imageRes = R.drawable.banner2,
                textOnRight = true,
            ),
            BannerSlide(
                title = "Poleras de\nalgodón\norgánico",
                subtitle = null,
                buttonText = "Comprar ahora",
                imageRes = R.drawable.banner3,
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { banners.size })

    // Selección de recomendados: si la API no provee lista de recomendados,
    // se eligen productos destacados por puntos verdes o descuentos
    val recommendedProducts = remember(productos) {
        if (productos.isEmpty()) {
            emptyList()
        } else {
            val destacados = productos.filter { it.greenPoints > 0 || it.discountPercentage > 0 }
            if (destacados.size >= 4) destacados.take(6) else productos.take(6)
        }
    }

    val recentProducts = remember(productos, recentProductIds, recommendedProducts) {
        val byId = productos.associateBy { it.id }
        val viewed = recentProductIds.mapNotNull { byId[it] }
        if (viewed.isNotEmpty()) {
            viewed.take(4)
        } else {
            val recommendedIds = recommendedProducts.map { it.id }.toSet()
            val others = productos.filter { it.id !in recommendedIds }
            val picked = if (others.size >= 4) others.takeLast(4) else others
            picked.ifEmpty { productos.takeLast(4.coerceAtMost(productos.size)) }
        }
    }

    Column(
        modifier = Modifier.padding(bottom = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Carrusel Banner Superior (permite ver parte de la siguiente tarjeta al lado)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 44.dp),
                pageSpacing = 12.dp
            ) { page ->
                val banner = banners[page]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp)),
                    ) {
                        Image(
                            painter = painterResource(banner.imageRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(if (banner.textOnRight) 0.56f else 0.58f)
                                .align(
                                    if (banner.textOnRight) Alignment.CenterEnd else Alignment.CenterStart
                                )
                                .padding(
                                    start = if (banner.textOnRight) 0.dp else 14.dp,
                                    end = if (banner.textOnRight) 14.dp else 0.dp,
                                    top = 12.dp,
                                    bottom = 12.dp,
                                ),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = banner.title,
                                style = CustomBrandTitleStyle.copy(
                                    fontSize = 24.sp,
                                    lineHeight = 27.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            banner.subtitle?.let { subtitle ->
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                    ),
                                )
                            }
                            Button(
                                onClick = { onSeeMoreProductsClick() },
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 4.dp,
                                    pressedElevation = 2.dp,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                            ) {
                                Text(
                                    text = banner.buttonText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Indicadores de puntos
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(banners.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                }
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        HomeSectionTitle(
            title = "¡Productos perfectos para ti!",
            onSeeMore = onSeeMoreProductsClick,
        )

        Spacer(modifier = Modifier.height(14.dp))

        ProductCardGrid(
            products = recommendedProducts,
            onProductClick = onProductClick,
            onAgregarClick = onAgregarClick,
            cartProductIds = cartProductIds,
            favoriteIds = favoriteIds,
            onToggleFavorite = onToggleFavorite,
        )

        if (recentProducts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(22.dp))
            HomeSectionTitle(
                title = "Lo último visto por ti...",
                onSeeMore = onSeeMoreProductsClick,
            )
            Spacer(modifier = Modifier.height(14.dp))
            ProductCardGrid(
                products = recentProducts,
                onProductClick = onProductClick,
                onAgregarClick = onAgregarClick,
                cartProductIds = cartProductIds,
                favoriteIds = favoriteIds,
                onToggleFavorite = onToggleFavorite,
            )
        }
    }
}

@Composable
private fun EmprendedoresTabContent(
    producers: List<Producer>,
    products: List<Product>,
    onBack: () -> Unit,
    onProducerClick: (Producer) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf("Todas") }
    var showFilterSheet by remember { mutableStateOf(false) }

    val producersWithMeta = remember(producers, products) {
        producers.map { producer ->
            producer to producerCategoryMeta(producer, products)
        }
    }

    val filteredProducers = remember(producersWithMeta, selectedCategory) {
        if (selectedCategory == "Todas") {
            producersWithMeta
        } else {
            producersWithMeta.filter { (_, meta) ->
                meta.label.equals(selectedCategory, ignoreCase = true)
            }
        }
    }

    Column(modifier = modifier) {
        ProducerTopBar(onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = "Nuestros Productores",
                style = MaterialTheme.typography.headlineLarge,
                color = forest500,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Conoce a las personas detrás de nuestros productos.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                onClick = { showFilterSheet = true },
                shape = CircleShape,
                color = sage100,
                border = BorderStroke(1.dp, sage800.copy(alpha = 0.7f)),
                modifier = Modifier.shadow(
                    elevation = 3.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.2f),
                    spotColor = Color.Black.copy(alpha = 0.2f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.filter),
                        contentDescription = null,
                        tint = sage800,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (selectedCategory == "Todas") "Filtrar" else selectedCategory,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium,
                        ),
                        color = sage800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (filteredProducers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No hay productores en esta categoría todavía.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    filteredProducers.forEach { (producer, meta) ->
                        ProducerEmprendedorCard(
                            producer = producer,
                            onClick = { onProducerClick(producer) },
                            categoryMeta = meta,
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ProducerFilterBottomSheet(
            selectedCategory = selectedCategory,
            categories = producerCategoryOptions,
            onSelectCategory = { selectedCategory = it },
            onDismiss = { showFilterSheet = false },
        )
    }
}

@Composable
private fun HomeSectionTitle(
    title: String,
    onSeeMore: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Ver más",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.clickable { onSeeMore() },
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
private fun ProductCardGrid(
    products: List<Product>,
    onProductClick: (Product) -> Unit,
    onAgregarClick: (Product) -> Unit,
    cartProductIds: Set<String>,
    favoriteIds: Set<String>,
    onToggleFavorite: (Product) -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        products.chunked(2).forEach { rowProducts ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                rowProducts.forEach { product ->
                    ProductCompactCard(
                        product = product,
                        onProductClick = { onProductClick(product) },
                        onAgregarClick = { onAgregarClick(product) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        inCart = cartProductIds.contains(product.id),
                        isFavorite = favoriteIds.contains(product.id),
                        onFavoriteClick = { onToggleFavorite(product) },
                    )
                }
                if (rowProducts.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun attributeIcon(label: String): ImageVector {
    val name = label.lowercase()
    return when {
        name.contains("justo") -> PhosphorIcons.Regular.Handshake
        name.contains("recicl") || name.contains("reutil") -> PhosphorIcons.Regular.Recycle
        else -> PhosphorIcons.Regular.Leaf
    }
}

@Composable
fun ProductCompactCard(
    product: Product,
    onProductClick: () -> Unit,
    onAgregarClick: () -> Unit,
    modifier: Modifier = Modifier,
    inCart: Boolean = false,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
) {
    val inStock = product.available && product.stock > 0
    val actionColor = when {
        !inStock -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.primary
    }
    val actionIcon = when {
        !inStock -> R.drawable.bell
        inCart -> R.drawable.cart_tick_fill
        else -> R.drawable.cart_add
    }
    val actionTint = when {
        !inStock -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onPrimary
    }
    val actionDescription = when {
        !inStock -> "Fuera de stock"
        inCart -> "Agregado al carrito"
        else -> "Agregar al carrito"
    }

    val cardShape = RoundedCornerShape(16.dp)

    Card(
        onClick = onProductClick, // Mejor acá que en Modifier.clickable para que el ripple respete las esquinas
        modifier = modifier
            .dropShadow(
                shape = cardShape,
                shadow = Shadow(
                    radius = 12.dp,
                    spread = 0.dp,
                    color = Color.Black.copy(alpha = 0.08f),
                    offset = DpOffset(x = 0.dp, y = 4.dp),
                ),
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = Color.White, // O MaterialTheme.colorScheme.surface si prefieres mantener el crema
        ),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        ), // Para probar: para dejarlo idéntico y sin línea, probar con border = null
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(MaterialTheme.colorScheme.onPrimary),
            ) {
                RemoteImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.productName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )


                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-4).dp)
                        .padding(2.dp)
                        .size(36.dp),
                ) {
                    Icon(
                        painter = painterResource(
                            if (isFavorite) R.drawable.heart_filled else R.drawable.heart
                        ),
                        contentDescription = if (isFavorite) {
                            "Quitar de favoritos"
                        } else {
                            "Agregar a favoritos"
                        },
                        tint = if (isFavorite) {
                            success500
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        // La sombra del icono
                        .dropShadow(
                            shape = CircleShape,
                            shadow = Shadow(
                                radius = 4.dp,
                                spread = 0.dp,
                                color = Color.Black.copy(alpha = 0.5f),
                                offset = DpOffset(x = 0.dp, y = 4.dp),
                            ),
                        )
                        .clip(CircleShape)
                        .background(actionColor)
                        .clickable(enabled = inStock && !inCart) { onAgregarClick() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(actionIcon),
                        contentDescription = actionDescription,
                        tint = actionTint,
                        modifier = Modifier.size(18.dp),

                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.productName,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(24.dp))
                val discountPercent = when {
                    product.discountPercentage > 0 -> product.discountPercentage
                    product.listPrice > product.price && product.listPrice > 0 ->
                        ((product.listPrice - product.price) * 100) / product.listPrice
                    else -> 0
                }
                val hasDiscount = discountPercent > 0 || product.listPrice > product.price
                Text(
                    text = product.price.formatAsCurrency(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (hasDiscount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (product.listPrice > product.price) {
                                Text(
                                    text = product.listPrice.formatAsCurrency(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textDecoration = TextDecoration.LineThrough,
                                        fontSize = 12.sp,
                                    ),
                                    color = forest400,
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (discountPercent > 0) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = sage100,
                                ) {
                                    Text(
                                        text = "-$discountPercent%",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        color = forest500,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(5) {
                        Icon(
                            imageVector = PhosphorIcons.Fill.StarFill,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
                val tags = product.sustainabilityTagNames().take(2)
                if (tags.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        tags.forEach { label ->
                            val colors = sustainabilityTagColors(label)
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.background,
                                border = BorderStroke(1.dp, colors.border),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = attributeIcon(label),
                                        contentDescription = null,
                                        tint = colors.content,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.content,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                if (!inStock) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Regular.WarningCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Fuera de stock",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
