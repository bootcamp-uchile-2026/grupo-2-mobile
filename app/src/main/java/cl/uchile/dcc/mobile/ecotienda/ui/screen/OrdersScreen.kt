package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.data.database.CartItem
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.ui.component.RemoteImage
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.ui.theme.CustomBrandTitleStyle
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral800
import cl.uchile.dcc.mobile.ecotienda.ui.theme.outlineVariantLight
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage100
import cl.uchile.dcc.mobile.ecotienda.utils.formatAsCurrency

@Composable
fun PurchaseHistoryFlow(
    orders: List<ConfirmedOrder>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    productsById: Map<String, Product> = emptyMap(),
    producers: List<Producer> = emptyList(),
    onReorder: (ConfirmedOrder) -> Unit = {},
    onSendMessage: () -> Unit = {},
    onVisitProducer: (String) -> Unit = {},
    onNotify: (String) -> Unit = {},
) {
    var selectedNumber by rememberSaveable { mutableStateOf<String?>(null) }
    val enriched = orders.map { it.withCatalog(productsById) }
    val selected = enriched.firstOrNull { it.orderNumber == selectedNumber }

    BackHandler {
        if (selectedNumber != null) {
            selectedNumber = null
        } else {
            onBack()
        }
    }

    if (selected == null) {
        OrdersScreen(
            modifier = modifier,
            orders = enriched,
            onBack = onBack,
            onOpenOrder = { selectedNumber = it.orderNumber },
            onSendMessage = onSendMessage,
        )
    } else {
        ReceiptScreen(
            modifier = modifier,
            order = selected,
            producers = producers,
            onBack = { selectedNumber = null },
            onReorder = { onReorder(selected) },
            onSendMessage = onSendMessage,
            onVisitProducer = onVisitProducer,
            onNotify = onNotify,
        )
    }
}

@Composable
fun OrdersScreen(
    orders: List<ConfirmedOrder>,
    onBack: () -> Unit,
    onOpenOrder: (ConfirmedOrder) -> Unit,
    modifier: Modifier = Modifier,
    onSendMessage: () -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = orders.filter { it.matchesQuery(query) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PurchaseScreenHeader(title = "Compras", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 24.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text("Buscar...", color = neutral500)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = forest500,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = forest500,
                    unfocusedBorderColor = forest500,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = forest500,
                    focusedTextColor = forest500,
                    unfocusedTextColor = forest500,
                ),
            )

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "Todas las compras",
                style = CustomBrandTitleStyle.copy(
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    color = forest500,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))

            when {
                orders.isEmpty() -> EmptyPurchases()
                filtered.isEmpty() -> {
                    Text(
                        text = "No hay compras que coincidan con la búsqueda.",
                        color = neutral500,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 28.dp),
                    )
                }
                else -> {
                    filtered.forEach { order ->
                        PurchaseRow(
                            order = order,
                            onOpen = { onOpenOrder(order) },
                            onSendMessage = onSendMessage,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PurchaseScreenHeader(
    title: String,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = sage100,
                modifier = Modifier
                    .size(46.dp)
                    .align(Alignment.CenterStart),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = forest500,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = title,
                style = CustomBrandTitleStyle.copy(
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    color = forest500,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 56.dp),
            )
        }
        HorizontalDivider(color = outlineVariantLight)
    }
}

@Composable
private fun EmptyPurchases() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.ShoppingBag,
            contentDescription = null,
            tint = neutral500,
            modifier = Modifier.size(42.dp),
        )
        Text(
            text = "Todavía no hay compras",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = forest500,
        )
        Text(
            text = "Cuando un pedido quede registrado en tu cuenta, va a aparecer aquí.",
            color = neutral500,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PurchaseRow(
    order: ConfirmedOrder,
    onOpen: () -> Unit,
    onSendMessage: () -> Unit,
) {
    val articles = order.items.sumOf { it.quantity }.coerceAtLeast(order.items.size)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrderMosaic(items = order.items)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = purchaseStatusLabel(order.status),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF2A2A2A),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${order.total.formatAsCurrency()} · ${articleLabel(articles)}",
                    fontSize = 14.sp,
                    color = neutral800,
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Ver recibo",
                tint = forest500,
            )
        }
        Text(
            text = "Enviar Mensaje",
            color = forest500,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            modifier = Modifier
                .clickable(onClick = onSendMessage)
                .padding(bottom = 14.dp),
        )
        HorizontalDivider(color = outlineVariantLight)
    }
}

@Composable
private fun OrderMosaic(items: List<CartItem>) {
    when {
        items.isEmpty() -> OrderThumbnail(item = null, size = 108.dp)
        items.size == 1 -> OrderThumbnail(item = items.first(), size = 108.dp)
        else -> {
            val shown = items.take(4)
            val extra = items.size - shown.size
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                shown.chunked(2).forEachIndexed { rowIndex, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEachIndexed { index, item ->
                            val position = rowIndex * 2 + index
                            val overlay = if (extra > 0 && position == shown.lastIndex) "+$extra" else null
                            OrderThumbnail(item = item, size = 52.dp, overlay = overlay)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderThumbnail(
    item: CartItem?,
    size: Dp,
    overlay: String? = null,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFE6E2D8)),
    ) {
        if (item != null) {
            RemoteImage(
                imageUrl = item.imageUrl,
                contentDescription = item.productName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        if (overlay != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = overlay,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

internal fun ConfirmedOrder.withCatalog(productsById: Map<String, Product>): ConfirmedOrder {
    if (productsById.isEmpty()) return this
    val enrichedItems = items.map { item ->
        val product = productsById[item.productId] ?: return@map item
        item.copy(
            imageUrl = item.imageUrl.ifBlank { product.imageUrl },
            producerID = item.producerID.ifBlank { product.producerID },
            productProducer = item.productProducer.ifBlank { product.productProducer },
            productName = item.productName.ifBlank { product.productName },
            price = if (item.price > 0) item.price else product.price,
        )
    }
    val articlesTotal = if (productTotal > 0) productTotal else enrichedItems.sumOf { it.subtotal }
    return copy(items = enrichedItems, productTotal = articlesTotal)
}

internal fun ConfirmedOrder.matchesQuery(query: String): Boolean {
    val needle = query.trim().lowercase()
    if (needle.isEmpty()) return true
    val articles = items.sumOf { it.quantity }
    return orderNumber.lowercase().contains(needle) ||
        purchaseStatusLabel(status).lowercase().contains(needle) ||
        items.any { it.productName.lowercase().contains(needle) } ||
        items.any { it.productProducer.lowercase().contains(needle) } ||
        articleLabel(articles).lowercase().contains(needle)
}

internal fun articleLabel(count: Int): String {
    return if (count == 1) "1 artículo" else "$count artículos"
}

/**
 * La API usa PENDING, CONFIRMED, PREPARING, SHIPPED, DELIVERED y CANCELLED.
 * El paso 0 es confirmado, 1 enviado y 2 entregado. -1 es cancelado.
 */
internal fun purchaseStep(status: String): Int {
    return when (status.trim().uppercase()) {
        "SHIPPED", "ENVIADO", "EN CAMINO" -> 1
        "DELIVERED", "ENTREGADO" -> 2
        "CANCELLED", "CANCELED", "CANCELADO" -> -1
        else -> 0
    }
}

internal fun purchaseStatusLabel(status: String): String {
    return when (purchaseStep(status)) {
        -1 -> "Cancelado"
        1 -> "Enviado"
        2 -> "Entregado"
        else -> "Confirmado"
    }
}
