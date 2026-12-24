package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EnergySavingsLeaf
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.data.database.Cart
import cl.uchile.dcc.mobile.ecotienda.data.database.CartItem
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.ui.component.FootprintCards
import cl.uchile.dcc.mobile.ecotienda.ui.component.GreenPointsBottomSheet
import cl.uchile.dcc.mobile.ecotienda.ui.component.RemoteImage
import cl.uchile.dcc.mobile.ecotienda.ui.component.ShippingForm
import cl.uchile.dcc.mobile.ecotienda.ui.component.formatGreenPoints
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.PAYMENT_PAYPAL
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.PAYMENT_WEBPAY
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.PAYMENT_WEBPAY_DETAIL
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ShippingFormState
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.defaultShippingOptions
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.shippingOptionById
import cl.uchile.dcc.mobile.ecotienda.ui.theme.CustomBrandTitleStyle
import cl.uchile.dcc.mobile.ecotienda.utils.formatAsCurrency
import cl.uchile.dcc.mobile.ecotienda.viewmodel.AuthViewModel
import cl.uchile.dcc.mobile.ecotienda.viewmodel.CartViewModel
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Handshake
import com.adamglin.phosphoricons.regular.Leaf
import com.adamglin.phosphoricons.regular.Recycle

private val ForestGreen = Color(0xFF1C3224)
private val TerracottaPrimary = Color(0xFFB35733)
private val OlivePillFill = Color(0xFFDCE0D0)
private val OlivePillBorder = Color(0xFF4A5741)
private val SageSoftBg = Color(0xFFECEFE6)
private val CardBorderColor = Color(0xFFB5B2A8)
private val TextDark = Color(0xFF1C2818)
private val TextMuted = Color(0xFF6B675D)
private val DiscountGreen = Color(0xFF2E6F40)

// Cart: pantalla única scrollable de carrito + envío + pago + puntos verdes + confirmación.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Cart(
    modifier: Modifier,
    cart: Cart,
    onBack: () -> Unit,
    onContinueShopping: () -> Unit = onBack,
    onTrackOrder: () -> Unit = {},
    onProductClick: (Product) -> Unit = {},
    productsById: Map<String, Product> = emptyMap(),
    productCategories: Map<String, String> = emptyMap(),
    quantityCaps: Map<String, Int> = emptyMap(),
    co2Kg: Double = 0.0,
    greenPoints: Int = 0,
    authViewModel: AuthViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
) {
    val authUi by authViewModel.state.collectAsState()
    val checkoutState by cartViewModel.checkoutState.collectAsState()
    val scrollState = rememberScrollState()

    var showPointsSheet by remember { mutableStateOf(false) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var showAddressDialog by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf(checkoutState.shippingForm) }
    val pointsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val selectedShipping = shippingOptionById(checkoutState.selectedShippingId)
    val shippingCost = if (cart.total > 0) selectedShipping.cost else 0

    // Totales considerando listPrice vs price para reflejar "Descuento de la tienda"
    val listTotal = cart.items.sumOf { item ->
        val product = productsById[item.productId]
        val listPrice = if (product != null && product.listPrice > item.price) {
            product.listPrice
        } else {
            item.price
        }
        listPrice * item.quantity
    }
    val storeDiscount = (listTotal - cart.total).coerceAtLeast(0)
    val couponDiscount = checkoutState.discountAmount.coerceIn(0, cart.total)
    val subtotalAfterCoupon = (cart.total - couponDiscount).coerceAtLeast(0)
    val maxRedeemable = minOf(
        checkoutState.availableGreenPoints,
        checkoutState.maxRedeemablePoints,
        subtotalAfterCoupon,
    ).coerceAtLeast(0)
    val appliedPoints = checkoutState.appliedGreenPoints.coerceIn(0, maxRedeemable)
    val totalBeforePoints = (subtotalAfterCoupon + shippingCost).coerceAtLeast(0)
    val finalTotal = (totalBeforePoints - appliedPoints).coerceAtLeast(0)

    val hasSession = authUi.isLoggedIn || authUi.isGuest

    BackHandler(enabled = checkoutState.orderPlaced) {
        cartViewModel.dismissConfirmedOrder()
        onContinueShopping()
    }

    LaunchedEffect(Unit) {
        if (!hasSession) {
            authViewModel.requestLoginSheet()
        }
    }

    if (checkoutState.orderPlaced && checkoutState.lastOrder != null) {
        PurchaseCompletedContent(
            modifier = modifier,
            order = checkoutState.lastOrder!!,
            onGoHome = {
                cartViewModel.dismissConfirmedOrder()
                onContinueShopping()
            },
            onTrackOrder = {
                cartViewModel.dismissConfirmedOrder()
                onTrackOrder()
            },
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 28.dp),
    ) {
        // Header: botón volver circular + título centrado "Tu Carrito (N)"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = OlivePillFill,
                border = BorderStroke(1.dp, OlivePillBorder),
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.CenterStart),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = ForestGreen,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = if (cart.items.isEmpty()) "Tu Carrito" else "Tu Carrito (${cart.itemCount})",
                style = CustomBrandTitleStyle.copy(
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    color = ForestGreen,
                ),
                modifier = Modifier.align(Alignment.Center),
            )
        }

        if (cart.items.isEmpty()) {
            EmptyCartMessage(onContinueShopping = onContinueShopping)
            return@Column
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tarjetas de productos en el carrito
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            cart.items.forEach { item ->
                val product = productsById[item.productId]
                val categoryLabel = cartGroupTitle(
                    productCategories[item.productId] ?: product?.category.orEmpty()
                ).uppercase()
                CartItemDetailCard(
                    item = item,
                    categoryTitle = categoryLabel,
                    product = product,
                    maxQuantity = quantityCaps[item.productId] ?: 3,
                    onQuantityChange = { qty -> cartViewModel.setQuantity(item.productId, qty) },
                    onDecrement = { cartViewModel.decrementQuantity(item.productId) },
                    onRemove = { cartViewModel.removeFromCart(item.productId) },
                    onEdit = {
                        if (product != null) onProductClick(product)
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Huella Verde Total
        SectionHeading(
            icon = Icons.Outlined.EnergySavingsLeaf,
            title = "Huella Verde Total",
        )
        Spacer(modifier = Modifier.height(12.dp))
        FootprintCards(co2Kg = co2Kg, greenPoints = greenPoints)

        Spacer(modifier = Modifier.height(24.dp))

        // Cupón de descuento
        SectionHeading(
            icon = Icons.Outlined.ConfirmationNumber,
            title = "Cupón de descuento",
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = checkoutState.couponCode,
                onValueChange = cartViewModel::updateCouponCode,
                placeholder = {
                    Text(
                        text = "Ingresa código de cupón",
                        fontSize = 14.sp,
                        color = TextMuted,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = Color(0xFF42483E),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = ForestGreen,
                ),
                modifier = Modifier.weight(1f),
            )
            Surface(
                onClick = { cartViewModel.applyCoupon(cart.total) },
                shape = RoundedCornerShape(28.dp),
                color = OlivePillFill,
                border = BorderStroke(1.dp, OlivePillBorder),
                modifier = Modifier
                    .height(52.dp)
                    .dropShadow(
                        shape = RoundedCornerShape(28.dp),
                        shadow = Shadow(
                            radius = 6.dp,
                            spread = 0.dp,
                            color = Color.Black.copy(alpha = 0.12f),
                            offset = DpOffset(x = 0.dp, y = 2.dp),
                        ),
                    ),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Aplicar",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ForestGreen,
                    )
                }
            }
        }
        if (checkoutState.couponFeedback.isNotBlank()) {
            Text(
                text = checkoutState.couponFeedback,
                fontSize = 13.sp,
                color = if (checkoutState.discountAmount > 0) DiscountGreen else MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Dirección de entrega
        SectionHeading(
            icon = Icons.Outlined.Place,
            title = "Dirección de entrega",
        )
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorderColor),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = checkoutState.shippingForm.summaryLine(),
                    fontSize = 14.sp,
                    color = TextDark,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = Color(0xFFDCD9D0))
                Text(
                    text = "Cambiar dirección",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editingAddress = checkoutState.shippingForm
                            showAddressDialog = true
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = SageSoftBg,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalShipping,
                    contentDescription = null,
                    tint = TextDark,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "El costo de envío se calculará con esta dirección.",
                    fontSize = 13.sp,
                    color = TextDark,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Método de envío
        SectionHeading(
            icon = Icons.Outlined.LocalShipping,
            title = "Método de envío",
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            defaultShippingOptions.forEach { option ->
                val isSelected = checkoutState.selectedShippingId == option.id
                Surface(
                    onClick = { cartViewModel.selectShippingOption(option.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) ForestGreen else CardBorderColor,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { cartViewModel.selectShippingOption(option.id) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = TerracottaPrimary,
                                unselectedColor = TextMuted,
                            ),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDark,
                            )
                            Text(
                                text = option.dateLabel,
                                fontSize = 13.sp,
                                color = TextMuted,
                            )
                        }
                        Text(
                            text = option.cost.formatAsCurrency(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Método de pago
        SectionHeading(
            icon = Icons.Outlined.CreditCard,
            title = "Método de pago",
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PaymentMethodCard(
                selected = checkoutState.paymentMethod == PAYMENT_WEBPAY,
                onClick = { cartViewModel.selectPaymentMethod(PAYMENT_WEBPAY) },
                trailingText = "Débito····1307",
                content = {
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "web",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF4A154B),
                            )
                            Text(
                                text = "pay",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE15600),
                            )
                            Text(
                                text = " plus",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD62828),
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                        Text(
                            text = "transbank",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF7D2448),
                        )
                    }
                },
            )
            PaymentMethodCard(
                selected = checkoutState.paymentMethod == PAYMENT_PAYPAL,
                onClick = { cartViewModel.selectPaymentMethod(PAYMENT_PAYPAL) },
                trailingText = null,
                content = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "P",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFF003087),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PayPal",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFF0070BA),
                        )
                    }
                },
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Separador "¿Quieres combinar con tus puntos?"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFD4D0C7),
            )
            Text(
                text = "¿Quieres combinar con tus puntos?",
                fontSize = 12.sp,
                color = TextMuted,
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFD4D0C7),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tarjeta de Puntos verdes (abre el BottomSheet)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(
                width = if (appliedPoints > 0) 1.5.dp else 1.dp,
                color = if (appliedPoints > 0) ForestGreen else CardBorderColor,
            ),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPointsSheet = true }
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = appliedPoints > 0,
                        onClick = { showPointsSheet = true },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = TerracottaPrimary,
                            unselectedColor = TerracottaPrimary,
                        ),
                    )
                    Image(
                        painter = painterResource(id = R.drawable.logo_solo),
                        contentDescription = "Puntos verdes",
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Puntos verdes",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark,
                        )
                        Text(
                            text = "Usa tus puntos como descuento en tu compra.",
                            fontSize = 13.sp,
                            color = TextMuted,
                            lineHeight = 17.sp,
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Canjear puntos",
                        tint = TextDark,
                        modifier = Modifier.size(22.dp),
                    )
                }

                if (appliedPoints > 0) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = SageSoftBg,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${formatGreenPoints(appliedPoints)} puntos aplicados",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = ForestGreen,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "Quitar",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { cartViewModel.removeGreenPoints() }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                } else {
                    HorizontalDivider(
                        color = Color(0xFFDCD9D0),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPolicyDialog = true }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = TextDark,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Conoce nuestra política",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Resumen de la orden
        SectionHeading(
            icon = Icons.Outlined.ShoppingBag,
            title = "Resumen de la orden",
        )
        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CartSummaryLine(
                label = "Total producto(s)",
                value = listTotal.formatAsCurrency(),
            )
            if (storeDiscount > 0) {
                CartSummaryLine(
                    label = "Descuento de la tienda",
                    value = "-${storeDiscount.formatAsCurrency()}",
                    valueColor = DiscountGreen,
                )
            }
            if (couponDiscount > 0) {
                CartSummaryLine(
                    label = "Cupón de descuento",
                    value = "-${couponDiscount.formatAsCurrency()}",
                    valueColor = DiscountGreen,
                )
            }
            CartSummaryLine(
                label = "Subtotal",
                value = subtotalAfterCoupon.formatAsCurrency(),
            )
            CartSummaryLine(
                label = "Envío",
                value = shippingCost.formatAsCurrency(),
            )
            if (appliedPoints > 0) {
                CartSummaryLine(
                    label = "Puntos Verdes",
                    value = "-${appliedPoints.formatAsCurrency()}",
                    labelColor = DiscountGreen,
                    valueColor = DiscountGreen,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark,
                )
                Text(
                    text = finalTotal.formatAsCurrency(),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Botón "Pagar y finalizar"
        Button(
            onClick = {
                cartViewModel.confirmPurchase(
                    productTotal = listTotal,
                    storeDiscount = storeDiscount,
                    greenPointsEarned = greenPoints,
                )
            },
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TerracottaPrimary,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .dropShadow(
                    shape = RoundedCornerShape(30.dp),
                    shadow = Shadow(
                        radius = 8.dp,
                        spread = 0.dp,
                        color = Color.Black.copy(alpha = 0.14f),
                        offset = DpOffset(x = 0.dp, y = 3.dp),
                    ),
                ),
        ) {
            Text(
                text = "Pagar y finalizar",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    // BottomSheet de Puntos Verdes (igual patrón que FilterBottomSheet)
    if (showPointsSheet) {
        GreenPointsBottomSheet(
            sheetState = pointsSheetState,
            availablePoints = checkoutState.availableGreenPoints,
            maxRedeemablePoints = maxRedeemable,
            currentAppliedPoints = appliedPoints,
            orderTotalBeforePoints = totalBeforePoints,
            onDismiss = { showPointsSheet = false },
            onApplyPoints = { points ->
                cartViewModel.applyGreenPoints(points, maxRedeemable)
                showPointsSheet = false
            },
            onOpenPolicy = {
                showPointsSheet = false
                showPolicyDialog = true
            },
        )
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Política de Puntos Verdes",
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                )
            },
            text = {
                Text(
                    text = "Cada 1 punto verde equivale a $1 de descuento en tus compras. " +
                        "Puedes canjear hasta 1.000 puntos por pedido y los puntos que " +
                        "acumulas se acreditan una vez entregado tu pedido.",
                    color = TextDark,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = { showPolicyDialog = false }) {
                    Text("Entendido", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (showAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddressDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            title = {
                Text(
                    text = "Cambiar dirección",
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ShippingForm(
                        state = editingAddress,
                        onUpdate = { editingAddress = it },
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressDialog = false }) {
                    Text("Cancelar", color = TextMuted)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        cartViewModel.updateShippingForm { editingAddress }
                        showAddressDialog = false
                    },
                ) {
                    Text("Guardar", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun CartItemDetailCard(
    item: CartItem,
    categoryTitle: String,
    product: Product?,
    maxQuantity: Int,
    onQuantityChange: (Int) -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onEdit: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val listPrice = if (product != null && product.listPrice > item.price) product.listPrice else 0
    val discountPct = when {
        product != null && product.discountPercentage > 0 -> product.discountPercentage
        listPrice > item.price -> ((listPrice - item.price) * 100) / listPrice
        else -> 0
    }
    val attributes = remember(product) { cartItemAttributes(product) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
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
        color = Color.White,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = categoryTitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextMuted,
                letterSpacing = 0.5.sp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFEAE7DF)),
                    contentAlignment = Alignment.Center,
                ) {
                    RemoteImage(
                        imageUrl = item.imageUrl,
                        contentDescription = item.productName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.productName,
                        style = CustomBrandTitleStyle.copy(
                            fontSize = 19.sp,
                            lineHeight = 22.sp,
                            color = TextDark,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.productProducer.isNotBlank()) {
                        Text(
                            text = item.productProducer,
                            fontSize = 13.sp,
                            color = TextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = item.price.formatAsCurrency(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                    )
                    if (listPrice > item.price || discountPct > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (listPrice > item.price) {
                                Text(
                                    text = listPrice.formatAsCurrency(),
                                    fontSize = 13.sp,
                                    color = TextMuted,
                                    textDecoration = TextDecoration.LineThrough,
                                )
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                            if (discountPct > 0) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SageSoftBg,
                                ) {
                                    Text(
                                        text = "-$discountPct%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Chips de atributos ecológicos
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                attributes.forEachIndexed { index, label ->
                    val isSecondary = index == 1
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSecondary) Color(0xFFDDE2DB) else Color.White,
                        border = BorderStroke(1.dp, if (isSecondary) Color(0xFFA7B2A3) else CardBorderColor),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = cartAttributeIcon(label),
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = ForestGreen,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Fila de controles: stepper [ - | qty | + ] + editar + eliminar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(0.5.dp, Color(0xFFD0CCC2)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .border(0.5.dp, Color(0xFFC5C1B8), RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onDecrement),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = "Disminuir cantidad",
                                tint = TextDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = item.quantity.toString(),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(38.dp),
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .border(0.5.dp, Color(0xFFC5C1B8), RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (item.quantity < maxQuantity) onQuantityChange(item.quantity + 1)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Aumentar cantidad",
                                tint = TextDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(
                        onClick = onEdit,
                        shape = CircleShape,
                        color = OlivePillFill,
                        border = BorderStroke(1.dp, OlivePillBorder),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Ver producto",
                                tint = ForestGreen,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Surface(
                        onClick = onRemove,
                        shape = CircleShape,
                        color = OlivePillFill,
                        border = BorderStroke(1.dp, OlivePillBorder),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Eliminar",
                                tint = ForestGreen,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodCard(
    selected: Boolean,
    onClick: () -> Unit,
    trailingText: String?,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ForestGreen else CardBorderColor,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = TerracottaPrimary,
                    unselectedColor = TextMuted,
                ),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    fontSize = 14.sp,
                    color = TextDark,
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(
    icon: ImageVector,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextDark,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
        )
    }
}

@Composable
private fun CartSummaryLine(
    label: String,
    value: String,
    labelColor: Color = TextDark,
    valueColor: Color = TextDark,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            color = labelColor,
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
        )
    }
}

// Pantalla de compra completada ("¡Todo listo!")
@Composable
private fun PurchaseCompletedContent(
    modifier: Modifier = Modifier,
    order: ConfirmedOrder,
    onGoHome: () -> Unit,
    onTrackOrder: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 28.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "¡Todo listo!",
            style = CustomBrandTitleStyle.copy(
                fontSize = 34.sp,
                lineHeight = 38.sp,
                color = TextDark,
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "El producto ya es tuyo",
            fontSize = 19.sp,
            color = TextDark,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(34.dp))

        Box(
            modifier = Modifier
                .size(136.dp)
                .clip(CircleShape)
                .background(ForestGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Compra confirmada",
                tint = Color.White,
                modifier = Modifier.size(68.dp),
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        Text(
            text = "Número de pedido: ${order.orderNumber}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorderColor),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CreditCard,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Método de pago",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark,
                    )
                }
                Text(
                    text = order.paymentDetail.ifBlank { PAYMENT_WEBPAY_DETAIL },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark,
                )

                HorizontalDivider(color = Color(0xFFDCD9D0))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Dirección de entrega",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark,
                    )
                }
                Text(
                    text = order.deliveryAddress,
                    fontSize = 15.sp,
                    color = TextDark,
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onGoHome,
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TerracottaPrimary,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .dropShadow(
                    shape = RoundedCornerShape(30.dp),
                    shadow = Shadow(
                        radius = 8.dp,
                        spread = 0.dp,
                        color = Color.Black.copy(alpha = 0.14f),
                        offset = DpOffset(x = 0.dp, y = 3.dp),
                    ),
                ),
        ) {
            Text(
                text = "Volver a Buen Origen",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            onClick = onTrackOrder,
            shape = RoundedCornerShape(30.dp),
            color = OlivePillFill,
            border = BorderStroke(1.dp, OlivePillBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .dropShadow(
                    shape = RoundedCornerShape(30.dp),
                    shadow = Shadow(
                        radius = 6.dp,
                        spread = 0.dp,
                        color = Color.Black.copy(alpha = 0.1f),
                        offset = DpOffset(x = 0.dp, y = 2.dp),
                    ),
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "Rastrear tu pedido",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                )
            }
        }
    }
}

@Composable
private fun EmptyCartMessage(onContinueShopping: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.ShoppingBag,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(52.dp),
        )
        Text(
            text = "Tu carrito está vacío",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Cuando agregues productos, vas a verlos aquí.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onContinueShopping,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TerracottaPrimary,
                contentColor = Color.White,
            ),
            modifier = Modifier.height(48.dp),
        ) {
            Text("Explorar productos", fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun cartGroupTitle(category: String): String = when (category.trim()) {
    "Moda Natural", "Ropa", "Ropa y Accesorios" -> "Ropa y Accesorios"
    "Cuidado del Hogar", "Limpieza del Hogar" -> "Limpieza del Hogar"
    "" -> "Otros"
    else -> category
}

private fun cartItemAttributes(product: Product?): List<String> {
    if (product == null) return listOf("Orgánico", "Comercio Justo")
    val category = product.category.lowercase()
    val text = "${product.productName} ${product.description}".lowercase()
    val labels = mutableListOf<String>()
    if (text.contains("recicl") || category.contains("ropa")) {
        labels += "Reciclado"
    } else {
        labels += "Orgánico"
    }
    if (category.contains("ropa") || category.contains("huerto") || category.contains("artesan")) {
        labels += "Comercio Justo"
    } else {
        labels += "Envase Reciclable"
    }
    return labels.distinct().take(2)
}

private fun cartAttributeIcon(label: String): ImageVector = when (label) {
    "Comercio Justo" -> PhosphorIcons.Regular.Handshake
    "Envase Reciclable", "Reciclado" -> PhosphorIcons.Regular.Recycle
    else -> PhosphorIcons.Regular.Leaf
}
