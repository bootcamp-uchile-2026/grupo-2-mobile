package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.ProductReviewDto
import cl.uchile.dcc.mobile.ecotienda.ui.component.FootprintCards
import cl.uchile.dcc.mobile.ecotienda.ui.component.RemoteImage
import cl.uchile.dcc.mobile.ecotienda.ui.theme.PriceLargeStyle
import cl.uchile.dcc.mobile.ecotienda.ui.theme.PriceMediumStyle
import cl.uchile.dcc.mobile.ecotienda.ui.theme.PriceSmallStyle
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.success500
import cl.uchile.dcc.mobile.ecotienda.utils.formatAsCurrency
import java.util.Locale

private fun formatReviewDate(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    val datePart = raw.substringBefore("T")
    val parts = datePart.split("-")
    if (parts.size != 3) return datePart
    val monthNames = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
    )
    val month = parts[1].toIntOrNull()?.minus(1)?.let { index ->
        monthNames.getOrNull(index)
    } ?: parts[1]
    return "${parts[2]} de $month, ${parts[0]}"
}

@Composable
fun ProductPage(
    product: Product,
    onAddToCart: (Product, Int) -> Unit,
    onBack: () -> Unit,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenCart: () -> Unit = {},
    alreadyInCart: Boolean = false,
    reviews: List<ProductReviewDto> = emptyList(),
    reviewsLoading: Boolean = false,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var sizeLabel by remember(product.id) { mutableStateOf("M") }
    var selectedTab by remember(product.id) { mutableIntStateOf(0) }

    val maxUnits = minOf(3, product.stock).coerceAtLeast(0)
    val canBuy = product.available && maxUnits > 0
    val safeQuantity = quantity.coerceIn(1, maxUnits.coerceAtLeast(1))
    val isClothing = product.category.contains("ropa", ignoreCase = true) ||
            product.category.equals("Moda Natural", ignoreCase = true)
    val listPrice = product.listPrice
    val hasOffer = listPrice > product.price && product.price > 0
    val savings = if (hasOffer) (listPrice - product.price) * safeQuantity else 0
    val tabs = listOf("Sustentabilidad", "Materiales", "Elaboración", "Reseñas")
    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(MaterialTheme.colorScheme.background)
                .zIndex(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            CircleIconButton(
                onClick = onBack,
                iconRes = R.drawable.caret_left,
                contentDescription = "Volver",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                borderColor = MaterialTheme.colorScheme.secondary,
                buttonSize = 48.dp,
                showShadow = true,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Text(
                text = "Detalles",
                modifier = Modifier.align(Alignment.Center),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleIconButton(
                    onClick = onTakePhoto,
                    icon = Icons.Filled.PhotoCamera,
                    contentDescription = "Sacar foto de la etiqueta",
                    buttonSize = 40.dp,
                )
                CircleIconButton(
                    onClick = onOpenCart,
                    icon = Icons.Outlined.ShoppingCart,
                    iconRes = R.drawable.cart,
                    contentDescription = "Carrito",
                    containerColor = MaterialTheme.colorScheme.primary,
                    iconTint = MaterialTheme.colorScheme.onPrimary,
                    buttonSize = 48.dp,
                    showShadow = true,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                RemoteImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.productName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .size(if (index == 0) 38.dp else 7.dp, 7.dp)
                            .clip(CircleShape)
                            .background(if (index == 0) Color(0xFF4B5A3F) else Color(0xFFD8D8D2)),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = product.category.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = product.productName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoBadge("♻  Reciclado", Color(0xFF839FA6))
                    InfoBadge("♧  Comercio Justo", Color(0xFFE0D2C4))
                }

                if (isClothing) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Talla", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("S", "M", "L", "XL").forEach { size ->
                                SizeChip(label = size, selected = sizeLabel == size, onClick = { sizeLabel = size })
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cantidad", style = MaterialTheme.typography.bodyMedium)
                    ReferenceQuantityStepper(
                        quantity = if (canBuy) safeQuantity else 0,
                        onMinus = { if (safeQuantity > 1) quantity = safeQuantity - 1 },
                        onPlus = { if (safeQuantity < maxUnits) quantity = safeQuantity + 1 },
                    )
                }

                Text(
                    text = "Tu Huella Verde",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FootprintCards(
                    co2Kg = product.co2Avoided * safeQuantity,
                    greenPoints = product.greenPoints * safeQuantity,
                    compact = true,
                )

                ReferencePriceSummary(
                    price = product.price * safeQuantity,
                    listPrice = listPrice * safeQuantity,
                    savings = savings,
                    hasOffer = hasOffer,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { if (!alreadyInCart) onAddToCart(product, safeQuantity) },
                        enabled = canBuy && !alreadyInCart,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.cart_add),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = if (alreadyInCart) "Agregado" else "Añadir al carrito",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                    CircleIconButton(
                        onClick = onToggleFavorite,
                        iconRes = if (isFavorite) R.drawable.heart_filled else R.drawable.heart,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = if (isFavorite) success500 else forest500,
                        borderColor = MaterialTheme.colorScheme.secondary,
                        buttonSize = 52.dp,
                        showShadow = true,
                    )
                }

                Text(
                    text = "Descripción",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { index, title ->
                        val selected = selectedTab == index
                        Column(
                            modifier = Modifier.weight(1f).clickable { selectedTab = index },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = title,
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            )
                            Box(
                                modifier = Modifier.fillMaxWidth().height(3.dp)
                                    .background(if (selected) Color(0xFFAF8B67) else Color(0xFFE1DDD3)),
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> SustainabilitySection()
                    1 -> Text(
                        text = "El detalle de materiales llega con la ficha del producto.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    2 -> Text(
                        text = product.description.ifBlank { "Todavía no hay una descripción de la elaboración." },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    else -> RatingSection(reviews, reviewsLoading)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ProductPageLegacy(
    product: Product,
    onAddToCart: (Product, Int) -> Unit,
    onBack: () -> Unit,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenCart: () -> Unit = {},
    alreadyInCart: Boolean = false,
) {
    val scrollState = rememberScrollState()
    var favorite by remember { mutableStateOf(false) }
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var sizeLabel by remember(product.id) { mutableStateOf("M") }
    var selectedTab by remember(product.id) { mutableIntStateOf(0) }
    val maxUnits = minOf(3, product.stock).coerceAtLeast(0)
    val canBuy = product.available && maxUnits > 0
    val safeQuantity = quantity.coerceIn(1, maxUnits.coerceAtLeast(1))
    val isClothing = product.category.contains("ropa", ignoreCase = true) ||
        product.category.equals("Moda Natural", ignoreCase = true)
    val listPrice = product.listPrice
    val hasOffer = product.price in 1..<listPrice
    val discount = when {
        product.discountPercentage > 0 -> product.discountPercentage
        hasOffer -> ((listPrice - product.price) * 100) / listPrice
        else -> 0
    }
    val savings = if (hasOffer) (listPrice - product.price) * safeQuantity else 0
    val tabs = listOf("Elaboración", "Materiales", "Reseñas")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                onClick = onBack,
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
            )
            Text(
                text = "Detalles",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            CircleIconButton(
                onClick = onTakePhoto,
                icon = Icons.Filled.PhotoCamera,
                contentDescription = "Sacar foto de la etiqueta",
            )
            CircleIconButton(
                onClick = onOpenCart,
                icon = Icons.Outlined.ShoppingCart,
                contentDescription = "Carrito",
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Fondo liso: la ilustración del diseño todavía no está en el proyecto.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                RemoteImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.productName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            if (product.category.isNotBlank()) {
                Text(
                    text = product.category.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = product.productName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (discount > 0) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "$discount%",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            if (canBuy) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isClothing) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Talla", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("S", "M", "L", "XL").forEach { size ->
                                    SizeChip(
                                        label = size,
                                        selected = sizeLabel == size,
                                        onClick = { sizeLabel = size },
                                    )
                                }
                            }
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Cantidad", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        QuantityStepper(
                            quantity = safeQuantity,
                            onMinus = { if (safeQuantity > 1) quantity = safeQuantity - 1 },
                            onPlus = { if (safeQuantity < maxUnits) quantity = safeQuantity + 1 },
                        )
                    }
                }
            } else {
                Text(
                    text = "Sin stock",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Text(
                text = "Tu Huella Verde",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            FootprintCards(
                co2Kg = product.co2Avoided * safeQuantity,
                greenPoints = product.greenPoints * safeQuantity,
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (hasOffer) {
                    Text(
                        text = "Precio especial",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = listPrice.formatAsCurrency(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough,
                    )
                }
                Text(
                    text = (product.price * if (canBuy) safeQuantity else 1).formatAsCurrency(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (savings > 0) {
                    Text(
                        text = "Ahorras ${savings.formatAsCurrency()} en esta compra",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { if (!alreadyInCart) onAddToCart(product, safeQuantity) },
                    enabled = canBuy && !alreadyInCart,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        disabledContainerColor = if (alreadyInCart) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                        },
                        disabledContentColor = if (alreadyInCart) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.4f)
                        },
                        ),
                ) {
                    Text(if (alreadyInCart) "Agregado al carrito" else "Añadir al carrito", fontWeight = FontWeight.SemiBold)
                }
                CircleIconButton(
                    onClick = { favorite = !favorite },
                    iconRes = if (favorite) R.drawable.heart_filled else R.drawable.heart,
                    contentDescription = "Favorito",
                )
            }

            Text(
                text = "Descripción",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.background
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedTab = index },
                        border = if (selected) {
                            null
                        } else {
                            androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                            )
                        },
                    ) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            fontSize = 14.sp,
                        )
                    }
                }
            }
            when (selectedTab) {
                0 -> Text(
                    text = product.description.ifBlank { "Todavía no hay una descripción de la elaboración." },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp,
                )
                1 -> Text(
                    text = "El detalle de materiales llega con la ficha del producto." ,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp,
                )
                else -> RatingSection(reviews = emptyList(), isLoading = false)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InfoBadge(text: String, borderColor: Color) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun ReferenceQuantityStepper(
    quantity: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .border(1.dp, Color(0xFF9C9A92), RoundedCornerShape(12.dp))
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Remove, contentDescription = "Disminuir", tint = Color(0xFF1C3224))
        }
        Text(
            text = quantity.toString(),
            modifier = Modifier.padding(horizontal = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Box(
            modifier = Modifier
                .size(50.dp)
                .border(1.dp, Color(0xFF9C9A92), RoundedCornerShape(12.dp))
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Aumentar", tint = Color(0xFF1C3224))
        }
    }
}

@Composable
private fun ReferencePriceSummary(
    price: Int,
    listPrice: Int,
    savings: Int,
    hasOffer: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column {
            if (hasOffer) {
                Text(
                    "Precio Especial",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = listPrice.formatAsCurrency(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough,
                    style = PriceSmallStyle,
                )
            }
            Text(
                text = price.formatAsCurrency(),
                style = PriceLargeStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (savings > 0) {
                Text(
                    text = "Ahorras ${savings.formatAsCurrency()} en esta compra",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "Subtotal",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = price.formatAsCurrency(),
                style = PriceMediumStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun SustainabilitySection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SustainabilityItem(
            icon = "♻",
            title = "Reciclado",
            body = "Elaborado total o parcialmente con materiales que ya tuvieron un uso anterior y que se recuperaron para darles una nueva vida.",
        )
        SustainabilityItem(
            icon = "⚖",
            title = "Comercio Justo",
            body = "Promueve relaciones comerciales más equitativas, condiciones de trabajo dignas y remuneración justa.",
        )
        Text(
            text = "Una elección más consciente",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Una prenda que busca generar un impacto positivo a través de sus materiales y elaboración.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun SustainabilityItem(icon: String, title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(26.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        icon,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun SizeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            )
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun QuantityStepper(
    quantity: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "Disminuir cantidad",
            modifier = Modifier
                .size(28.dp)
                .clickable(onClick = onMinus)
                .padding(4.dp),
            tint = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = quantity.toString(),
            modifier = Modifier.padding(horizontal = 10.dp),
            fontWeight = FontWeight.SemiBold,
        )
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Aumentar cantidad",
            modifier = Modifier
                .size(28.dp)
                .clickable(onClick = onPlus)
                .padding(4.dp),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CircleIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color? = null,
    buttonSize: Dp = 40.dp,
    showShadow: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(buttonSize)
            .then(
                if (showShadow) {
                    Modifier.dropShadow(
                        shape = CircleShape,
                        shadow = Shadow(
                            radius = 5.dp,
                            color = Color.Black.copy(alpha = 0.2f),
                            offset = DpOffset(0.dp, 3.dp),
                        ),
                    )
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(containerColor)
            .then(
                borderColor?.let { Modifier.border(1.dp, it, CircleShape) } ?: Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Icon(
                imageVector = icon!!,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun RatingSection(
    reviews: List<ProductReviewDto>,
    isLoading: Boolean,
) {
    if (isLoading) {
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(28.dp),
            color = Color(0xFFB66A45),
        )
        return
    }

    if (reviews.isEmpty()) {
        Text(
            text = "Todavía no hay reseñas para este producto.",
            color = Color(0xFF66645F),
            lineHeight = 22.sp,
        )
        return
    }

    val average = reviews.map { it.rating }.average().takeIf { !it.isNaN() } ?: 0.0
    val distribution = (5 downTo 1).associateWith { star ->
        reviews.count { it.rating == star }.toFloat() / reviews.size
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = String.format(Locale.US, "%.1f", average),
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                ),
                color = Color(0xFF1C3224),
            )
            Text(
                text = "out of 5",
                color = Color(0xFF66645F),
                fontSize = 13.sp,
            )
            Row(modifier = Modifier.padding(top = 4.dp)) {
                repeat(5) { index ->
                    Icon(
                        if (index < average.toInt()) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = Color(0xFFC98A28),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(0.9f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                repeat(5) { row ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(5) { star ->
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color(0xFF2F5A46),
                                modifier = Modifier.size(if (star == row) 14.dp else 13.dp),
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1.5f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                distribution.forEach { (_, fraction) ->
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { fraction.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF5A6F54),
                        trackColor = Color(0xFFE0DFDA),
                    )
                }
            }
        }
        Text(
            text = "${reviews.size} reseñas",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
            color = Color(0xFF66645F),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Más recientes", fontWeight = FontWeight.Bold, color = Color(0xFF1C3224))
            Text("⌃", color = Color(0xFF66645F))
        }

        reviews.take(10).forEach { review ->
            ReviewItem(review)
        }
    }
}

@Composable
fun ReviewItem(review: ProductReviewDto) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Cliente #${review.customerId}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF1C3224),
            )
            Text(
                text = formatReviewDate(review.createdAt),
                fontSize = 12.sp,
                color = Color(0xFF66645F),
            )
        }
        Text(
            text = review.comment?.ifBlank { "Sin comentario." } ?: "Sin comentario.",
            color = Color(0xFF66645F),
            lineHeight = 20.sp,
        )
        Row {
            repeat(5) { index ->
                Icon(
                    imageVector = if (index < review.rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = null,
                    tint = if (index < review.rating) Color(0xFF2F5A46) else Color(0xFF2F5A46),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
