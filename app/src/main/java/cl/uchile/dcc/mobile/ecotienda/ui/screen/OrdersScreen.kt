package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.EnergySavingsLeaf
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.ui.component.formatGreenPoints
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.ui.theme.CustomBrandTitleStyle
import cl.uchile.dcc.mobile.ecotienda.utils.formatAsCurrency

@Composable
fun OrdersScreen(
    modifier: Modifier = Modifier,
    orders: List<ConfirmedOrder>,
    onBack: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color(0xFFDCE0D0),
                border = BorderStroke(1.dp, Color(0xFF424E3B)),
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.CenterStart),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color(0xFF1C3224),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = "Mis compras",
                style = CustomBrandTitleStyle.copy(
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    color = Color(0xFF1C3224),
                ),
                modifier = Modifier.align(Alignment.Center),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OrdersListContent(orders = orders)
    }
}

@Composable
fun OrdersListContent(
    orders: List<ConfirmedOrder>,
    modifier: Modifier = Modifier,
) {
    if (orders.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = "Todavía no hay compras",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Cuando completes un pedido en tu carrito, va a aparecer aquí.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        orders.forEach { order ->
            OrderHistoryCard(order = order)
        }
    }
}

@Composable
private fun OrderHistoryCard(order: ConfirmedOrder) {
    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(
                shape = cardShape,
                shadow = Shadow(
                    radius = 10.dp,
                    spread = 0.dp,
                    color = Color.Black.copy(alpha = 0.06f),
                    offset = DpOffset(x = 0.dp, y = 3.dp),
                ),
            ),
        shape = cardShape,
        color = Color.White,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = order.orderNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1C3224),
                    )
                    Text(
                        text = order.createdAt,
                        fontSize = 12.sp,
                        color = Color(0xFF6B675D),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFE2ECE4),
                ) {
                    Text(
                        text = order.status,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1C3224),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            HorizontalDivider(color = Color(0xFFE5E1D8))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${item.quantity}× ${item.productName}",
                            fontSize = 14.sp,
                            color = Color(0xFF1C2818),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.subtotal.formatAsCurrency(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1C2818),
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFE5E1D8))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalShipping,
                    contentDescription = null,
                    tint = Color(0xFF1C3224),
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = order.shippingLabel,
                    fontSize = 13.sp,
                    color = Color(0xFF4A463B),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Place,
                    contentDescription = null,
                    tint = Color(0xFF1C3224),
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = order.deliveryAddress,
                    fontSize = 13.sp,
                    color = Color(0xFF4A463B),
                )
            }
            if (order.greenPointsUsed > 0 || order.greenPointsEarned > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EnergySavingsLeaf,
                        contentDescription = null,
                        tint = Color(0xFF1C3224),
                        modifier = Modifier.size(16.dp),
                    )
                    val summary = buildString {
                        if (order.greenPointsUsed > 0) {
                            append("Usaste ${formatGreenPoints(order.greenPointsUsed)} pts")
                        }
                        if (order.greenPointsUsed > 0 && order.greenPointsEarned > 0) {
                            append(" · ")
                        }
                        if (order.greenPointsEarned > 0) {
                            append("Acumulas +${formatGreenPoints(order.greenPointsEarned)} pts")
                        }
                    }
                    Text(
                        text = summary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1C3224),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = order.paymentDetail,
                    fontSize = 13.sp,
                    color = Color(0xFF6B675D),
                )
                Text(
                    text = "Total ${order.total.formatAsCurrency()}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C2818),
                )
            }
        }
    }
}
