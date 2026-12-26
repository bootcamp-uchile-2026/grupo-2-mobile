package cl.uchile.dcc.mobile.ecotienda.ui.screen

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.ui.component.RemoteImage
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral700
import cl.uchile.dcc.mobile.ecotienda.ui.theme.outlineVariantLight
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage100
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage200
import cl.uchile.dcc.mobile.ecotienda.ui.theme.success600
import cl.uchile.dcc.mobile.ecotienda.ui.theme.terracotta500
import cl.uchile.dcc.mobile.ecotienda.utils.formatAsCurrency
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.InstagramLogo
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.launch

private data class OrderSeller(
    val id: String,
    val name: String,
    val imageUrl: String,
)

@Composable
fun ReceiptScreen(
    order: ConfirmedOrder,
    producers: List<Producer>,
    onBack: () -> Unit,
    onReorder: () -> Unit,
    onSendMessage: () -> Unit,
    onVisitProducer: (String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var itemsOpen by rememberSaveable(order.orderNumber) { mutableStateOf(true) }
    var totalOpen by rememberSaveable(order.orderNumber) { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val step = purchaseStep(order.status)
    val sellers = orderSellers(order, producers)
    val articles = order.items.sumOf { it.quantity }.coerceAtLeast(order.items.size)
    val articlesTotal = if (order.productTotal > 0) order.productTotal else order.items.sumOf { it.subtotal }
    val storeDiscount = order.storeDiscount
    val couponDiscount = order.couponDiscount
    val points = order.greenPointsUsed
    val subtotal = (articlesTotal - storeDiscount - couponDiscount - points).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PurchaseScreenHeader(title = "Recibo", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Número de pedido: ${order.orderNumber}",
                    color = neutral700,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copiar número de pedido",
                    tint = forest500.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            scope.launch {
                                clipboard.setClipEntry(
                                    ClipEntry(ClipData.newPlainText("pedido", order.orderNumber)),
                                )
                            }
                            onNotify("Número de pedido copiado")
                        },
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            OrderProgress(step = step)
            if (step < 0) {
                Text(
                    text = "Este pedido fue cancelado.",
                    color = neutral700,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onReorder,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = terracotta500,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text(
                        text = "Volver a comprar",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                    )
                }
                Button(
                    onClick = onSendMessage,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = sage200,
                        contentColor = forest500,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text(
                        text = "Enviar mensaje",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { itemsOpen = !itemsOpen }
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Artículos del pedido",
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = forest500,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = articles.toString(),
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = forest500,
                    )
                    Icon(
                        imageVector = if (itemsOpen) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (itemsOpen) "Ocultar artículos" else "Ver artículos",
                        tint = forest500,
                    )
                }
            }

            if (itemsOpen) {
                Spacer(modifier = Modifier.height(8.dp))
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RemoteImage(
                            imageUrl = item.imageUrl,
                            contentDescription = item.productName,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE6E2D8)),
                            contentScale = ContentScale.Crop,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.productName.ifBlank { "Producto" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF2A2A2A),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = (if (item.price > 0) item.price else item.subtotal).formatAsCurrency(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF2A2A2A),
                            )
                        }
                        Text(
                            text = "Cantidad: ${item.quantity}",
                            color = neutral700,
                            fontSize = 13.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(sage100)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudUpload,
                        contentDescription = null,
                        tint = forest500,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Hemos enviado a tu correo electrónico una copia de tu boleta.",
                        color = forest500,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = outlineVariantLight)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { totalOpen = !totalOpen }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total del recibo",
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = forest500,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.total.formatAsCurrency(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = forest500,
                    )
                    Icon(
                        imageVector = if (totalOpen) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (totalOpen) "Ocultar total" else "Ver total",
                        tint = forest500,
                    )
                }
            }

            if (totalOpen) {
                Text(
                    text = "Forma de pago",
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = forest500,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = paymentDisplay(order),
                    fontSize = 15.sp,
                    color = Color(0xFF2A2A2A),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = paidOnLabel(order.createdAt),
                    fontSize = 13.sp,
                    color = neutral500,
                )
                Spacer(modifier = Modifier.height(14.dp))
                ReceiptLine("Total de los artículos", articlesTotal.formatAsCurrency())
                if (storeDiscount > 0) {
                    ReceiptLine(
                        label = "Descuento de la tienda",
                        value = "-${storeDiscount.formatAsCurrency()}",
                        valueColor = success600,
                    )
                }
                if (couponDiscount > 0) {
                    ReceiptLine(
                        label = "Cupón",
                        value = "-${couponDiscount.formatAsCurrency()}",
                        valueColor = success600,
                    )
                }
                if (points > 0) {
                    ReceiptLine(
                        label = "Puntos verdes",
                        value = "-${points.formatAsCurrency()}",
                        valueColor = success600,
                    )
                }
                ReceiptLine("Subtotal", subtotal.formatAsCurrency())
                ReceiptLine("Envío", order.shippingCost.formatAsCurrency())
                ReceiptLine(
                    label = "Total del pedido",
                    value = order.total.formatAsCurrency(),
                    bold = true,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
            sellers.forEach { seller ->
                SellerRow(
                    seller = seller,
                    onVisit = {
                        if (seller.id.isNotBlank()) onVisitProducer(seller.id)
                        else onNotify("No encontramos la tienda de este pedido.")
                    },
                    onInstagram = { onNotify("Esta tienda no tiene Instagram publicado.") },
                )
            }
        }
    }
}

@Composable
private fun OrderProgress(step: Int) {
    val steps = listOf(
        "Confirmado" to Icons.Filled.Check,
        "Enviado" to Icons.Outlined.LocalShipping,
        "Entregado" to Icons.Outlined.Inventory2,
    )
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 46.dp)
                .padding(top = 27.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(2) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (step > index) forest500 else sage200),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, (label, icon) ->
                StepNode(
                    label = label,
                    icon = icon,
                    reached = step >= index,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StepNode(
    label: String,
    icon: ImageVector,
    reached: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (reached) forest500 else sage200),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (reached) Color.White else forest500,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = forest500,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ReceiptLine(
    label: String,
    value: String,
    valueColor: Color = forest500,
    bold: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, color = forest500, fontSize = 15.sp)
        Text(
            text = value,
            color = valueColor,
            fontSize = 15.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun SellerRow(
    seller: OrderSeller,
    onVisit: () -> Unit,
    onInstagram: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(sage200),
            contentAlignment = Alignment.Center,
        ) {
            if (seller.imageUrl.isNotBlank()) {
                RemoteImage(
                    imageUrl = seller.imageUrl,
                    contentDescription = seller.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    text = seller.name.removePrefix("@").take(1).uppercase(),
                    color = forest500,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "@${seller.name.removePrefix("@")}",
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Color(0xFF2A2A2A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.clickable(onClick = onVisit),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Store,
                    contentDescription = null,
                    tint = forest500,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Visitar tienda",
                    color = forest500,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }
        }
        Icon(
            imageVector = PhosphorIcons.Regular.InstagramLogo,
            contentDescription = "Instagram",
            tint = forest500.copy(alpha = 0.7f),
            modifier = Modifier
                .size(22.dp)
                .clickable(onClick = onInstagram),
        )
    }
}

private fun orderSellers(order: ConfirmedOrder, producers: List<Producer>): List<OrderSeller> {
    val byId = producers.associateBy { it.id }
    val seen = linkedSetOf<String>()
    val sellers = mutableListOf<OrderSeller>()
    order.items.forEach { item ->
        val producer = byId[item.producerID]
        val name = producer?.name?.takeIf { it.isNotBlank() }
            ?: item.productProducer.takeIf { it.isNotBlank() }
            ?: "Buen Origen"
        val key = producer?.id?.takeIf { it.isNotBlank() } ?: name
        if (!seen.add(key)) return@forEach
        sellers += OrderSeller(
            id = producer?.id.orEmpty(),
            name = name,
            imageUrl = producer?.imageUrl.orEmpty(),
        )
    }
    if (sellers.isEmpty()) {
        sellers += OrderSeller(id = "", name = "Buen Origen", imageUrl = "")
    }
    return sellers
}

private fun paymentDisplay(order: ConfirmedOrder): String {
    val detail = order.paymentDetail.trim()
    if (detail.isNotBlank() && !detail.equals("Pago confirmado", ignoreCase = true)) {
        return detail
    }
    return when (order.paymentMethod.trim().lowercase()) {
        "paypal" -> "PayPal"
        "webpay" -> "Webpay"
        else -> order.paymentMethod.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(Locale.forLanguageTag("es-CL")) else char.toString()
        }.ifBlank { "Webpay" }
    }
}

private fun paidOnLabel(createdAt: String): String {
    val formatted = formatOrderDate(createdAt)
    return if (formatted == null) {
        if (createdAt.isBlank() || createdAt == "Recién") "Pagado recientemente" else "Pagado el $createdAt"
    } else {
        "Pagado el $formatted"
    }
}

private fun formatOrderDate(createdAt: String): String? {
    if (createdAt.isBlank() || createdAt == "Recién") return null
    val output = SimpleDateFormat("dd-MM-yyyy", Locale.forLanguageTag("es-CL"))
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd",
        "dd-MM-yyyy",
        "dd 'de' MMMM, yyyy",
    )
    patterns.forEach { pattern ->
        try {
            val parser = SimpleDateFormat(pattern, Locale.forLanguageTag("es-CL"))
            parser.isLenient = false
            val date = parser.parse(createdAt) ?: return@forEach
            return output.format(date)
        } catch (_: Exception) {
        }
    }
    return null
}
