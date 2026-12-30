package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EnergySavingsLeaf
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import cl.uchile.dcc.mobile.ecotienda.R
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.ui.component.ShippingForm
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ShippingFormState
import kotlinx.coroutines.launch
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.viewmodel.AuthViewModel
import java.text.NumberFormat
import java.util.Locale

private enum class ProfileSection {
    ORDERS,
    REVIEWS,
    GIFTS,
    ADDRESSES,
    MESSAGES,
    NOTIFICATIONS,
    PROFILE,
    SETTINGS,
    HELP,
}

@Composable
fun AccountScreen(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    orders: List<ConfirmedOrder> = emptyList(),
    productsById: Map<String, Product> = emptyMap(),
    producers: List<Producer> = emptyList(),
    orderCount: Int = orders.size,
    reviewCount: Int = 0,
    greenPoints: Int = 0,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onReorder: (ConfirmedOrder) -> Unit = {},
    onSendMessage: () -> Unit = {},
    onVisitProducer: (String) -> Unit = {},
    onNotify: (String) -> Unit = {},
) {
    var sectionName by rememberSaveable { mutableStateOf<String?>(null) }
    val section = sectionName?.let { name -> ProfileSection.entries.firstOrNull { it.name == name } }
    BackHandler(enabled = section != null && section != ProfileSection.ORDERS) {
        sectionName = null
    }

    when (section) {
        null -> ProfileHome(
            modifier = modifier,
            authViewModel = authViewModel,
            orderCount = orderCount,
            reviewCount = reviewCount,
            greenPoints = greenPoints,
            onOpen = { sectionName = it.name },
        )
        ProfileSection.ORDERS -> PurchaseHistoryFlow(
            modifier = modifier,
            orders = orders,
            productsById = productsById,
            producers = producers,
            onBack = { sectionName = null },
            onReorder = onReorder,
            onSendMessage = onSendMessage,
            onVisitProducer = onVisitProducer,
            onNotify = onNotify,
        )
        else -> ProfileSectionScreen(
            modifier = modifier,
            section = section,
            authViewModel = authViewModel,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onBack = { sectionName = null },
            onLogout = onLogout,
        )
    }
}

@Composable
private fun ProfileHome(
    modifier: Modifier,
    authViewModel: AuthViewModel,
    orderCount: Int,
    reviewCount: Int,
    greenPoints: Int,
    onOpen: (ProfileSection) -> Unit,
) {
    val authState by authViewModel.state.collectAsState()
    val storedName by authViewModel.userName.collectAsState()
    val fullName = displayName(storedName, authState.userEmail)
    val hello = fullName.substringBefore(" ").ifBlank { fullName }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "¡Hola $hello!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(22.dp))
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.user),
                    contentDescription = "Foto de perfil",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = fullName,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.EnergySavingsLeaf,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = "Tienes ${formatCount(greenPoints)} puntos verdes",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Outlined.ShoppingBag,
                title = "Historial de compras",
                subtitle = purchasesLabel(orderCount),
                onClick = { onOpen(ProfileSection.ORDERS) },
            )
            ProfileCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Outlined.StarOutline,
                title = "Reseñas y calificaciones",
                subtitle = reviewsLabel(reviewCount),
                onClick = { onOpen(ProfileSection.REVIEWS) },
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Outlined.CardGiftcard,
                title = "Gift cards",
                subtitle = null,
                onClick = { onOpen(ProfileSection.GIFTS) },
            )
            ProfileCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Outlined.Place,
                title = "Administrar direcciones",
                subtitle = null,
                onClick = { onOpen(ProfileSection.ADDRESSES) },
            )
        }

        Spacer(Modifier.height(22.dp))
        ProfileRow("Mensajes", Icons.Outlined.Email) { onOpen(ProfileSection.MESSAGES) }
        ProfileRow("Notificaciones y Ofertas", Icons.Outlined.Notifications) { onOpen(ProfileSection.NOTIFICATIONS) }
        ProfileRow("Perfil", R.drawable.user) { onOpen(ProfileSection.PROFILE) }
        ProfileRow("Configuración de la aplicación", Icons.Outlined.Settings) { onOpen(ProfileSection.SETTINGS) }
        ProfileRow("Ayuda", Icons.Outlined.HelpOutline) { onOpen(ProfileSection.HELP) }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ProfileCard(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(26.dp),
            )
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.secondary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun ProfileRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(start = 22.dp, end = 8.dp)
                    .size(18.dp),
            )
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = 18.dp),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun ProfileRow(
    label: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(start = 22.dp, end = 8.dp)
                    .size(18.dp),
            )
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = 18.dp),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun ProfileSectionScreen(
    modifier: Modifier,
    section: ProfileSection,
    authViewModel: AuthViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
) {
    val authState by authViewModel.state.collectAsState()
    val storedName by authViewModel.userName.collectAsState()
    val fullName = displayName(storedName, authState.userEmail)

    var addresses by remember { mutableStateOf<List<cl.uchile.dcc.mobile.ecotienda.data.network.dto.AddressDto>>(emptyList()) }
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    androidx.compose.runtime.LaunchedEffect(section) {
        if (section == ProfileSection.ADDRESSES) {
            val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)?.container
            if (container != null) {
                addresses = container.customerRepository.getAddresses()
            }
        }
    }

    val title = when (section) {
        ProfileSection.ORDERS -> "Compras"
        ProfileSection.REVIEWS -> "Reseñas"
        ProfileSection.GIFTS -> "Gift cards"
        ProfileSection.ADDRESSES -> "Direcciones"
        ProfileSection.MESSAGES -> "Mensajes"
        ProfileSection.NOTIFICATIONS -> "Notificaciones"
        ProfileSection.PROFILE -> "Perfil"
        ProfileSection.SETTINGS -> "Configuración"
        ProfileSection.HELP -> "Ayuda"
    }

    var isEditingAddress by remember { mutableStateOf(false) }
    BackHandler(enabled = section == ProfileSection.ADDRESSES && isEditingAddress) {
        isEditingAddress = false
    }
    val onHeaderBack: () -> Unit = {
        if (section == ProfileSection.ADDRESSES && isEditingAddress) {
            isEditingAddress = false
        } else {
            onBack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PurchaseScreenHeader(title = title, onBack = onHeaderBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 24.dp),
        ) {
            when (section) {
                ProfileSection.ADDRESSES -> {
                    var shippingFormState by remember { mutableStateOf(ShippingFormState()) }
                    val scope = rememberCoroutineScope()
                    var saving by remember { mutableStateOf(false) }

                    if (isEditingAddress) {
                        Text(
                            text = "Dirección de envío",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(12.dp))
                        ShippingForm(
                            state = shippingFormState,
                            onUpdate = { shippingFormState = it },
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    saving = true
                                    val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)?.container
                                    if (container != null) {
                                        val addressDto = cl.uchile.dcc.mobile.ecotienda.data.network.dto.AddressDto(
                                            street = shippingFormState.street,
                                            streetNumber = shippingFormState.number,
                                            apartment = shippingFormState.apartment.ifBlank { null },
                                            commune = shippingFormState.commune,
                                            region = "Región Metropolitana",
                                            recipientName = fullName,
                                            recipientPhone = "+56900000000",
                                            isDefault = true,
                                        )
                                        container.customerRepository.createAddress(addressDto)
                                        addresses = container.customerRepository.getAddresses()
                                    }
                                    saving = false
                                    isEditingAddress = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(26.dp),
                        ) {
                            Text(
                                text = if (saving) "Guardando..." else "Guardar dirección",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { isEditingAddress = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(26.dp),
                        ) {
                            Text("Cancelar", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (addresses.isEmpty()) {
                                ProfileEmptyState(
                                    icon = Icons.Outlined.Place,
                                    title = "Todavía no hay direcciones",
                                    subtitle = "Agrega una dirección para agilizar tus próximos pedidos.",
                                )
                                Button(
                                    onClick = {
                                        shippingFormState = ShippingFormState()
                                        isEditingAddress = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(25.dp),
                                ) {
                                    Text("Agregar dirección", style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                Text(
                                    text = "Dirección de envío",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                for (addr in addresses) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = addr.label?.takeIf { it.isNotBlank() } ?: "Dirección principal",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                                TextButton(
                                                    onClick = {
                                                        shippingFormState = ShippingFormState(
                                                            commune = addr.commune,
                                                            street = addr.street,
                                                            number = addr.streetNumber,
                                                            apartment = addr.apartment.orEmpty(),
                                                        )
                                                        isEditingAddress = true
                                                    },
                                                ) {
                                                    Text("Editar", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                            Text(
                                                text = "${addr.street} ${addr.streetNumber}${if (!addr.apartment.isNullOrBlank()) ", Depto ${addr.apartment}" else ""}, ${addr.commune}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            )
                                            if (addr.recipientName.isNotBlank()) {
                                                Text(
                                                    text = "Recibe: ${addr.recipientName} (${addr.recipientPhone})",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        shippingFormState = ShippingFormState()
                                        isEditingAddress = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(25.dp),
                                ) {
                                    Text("Agregar dirección", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
                ProfileSection.REVIEWS -> {
                    ProfileEmptyState(
                        icon = Icons.Outlined.StarOutline,
                        title = "Todavía no hay reseñas",
                        subtitle = "Después de recibir un pedido vas a poder calificar el producto.",
                    )
                }
                ProfileSection.GIFTS -> {
                    ProfileEmptyState(
                        icon = Icons.Outlined.CardGiftcard,
                        title = "Sin gift cards disponibles",
                        subtitle = "Las gift cards todavía no están disponibles en la tienda.",
                    )
                }
                ProfileSection.MESSAGES -> {
                    ProfileEmptyState(
                        icon = Icons.Outlined.Email,
                        title = "No tienes mensajes",
                        subtitle = "Cuando tengas conversaciones con tiendas, aparecerán aquí.",
                    )
                }
                ProfileSection.NOTIFICATIONS -> {
                    ProfileEmptyState(
                        icon = Icons.Outlined.Notifications,
                        title = "No tienes notificaciones",
                        subtitle = "No tienes notificaciones ni ofertas nuevas por ahora.",
                    )
                }
                ProfileSection.HELP -> {
                    ProfileEmptyState(
                        icon = Icons.Outlined.HelpOutline,
                        title = "¿Necesitas ayuda?",
                        subtitle = "Si el catálogo no carga, cierra la app y vuelve a abrirla.",
                    )
                }
                ProfileSection.PROFILE -> {
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = authState.userEmail.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(24.dp))
                    OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                        Text("Cerrar sesión", style = MaterialTheme.typography.labelLarge)
                    }
                }
                ProfileSection.SETTINGS -> {
                    Text(
                        text = "Personaliza el aspecto visual de la aplicación:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Column {
                                    Text(
                                        text = "Modo oscuro",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = if (isDarkTheme) "Activado" else "Desactivado",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { onToggleTheme() },
                            )
                        }
                    }
                }
                ProfileSection.ORDERS -> Unit
            }
        }
    }
}

@Composable
private fun ProfileEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(42.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun displayName(storedName: String, email: String?): String {
    val name = storedName.trim()
    if (name.isNotBlank() && !name.equals("Invitado", ignoreCase = true)) {
        return name.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(Locale.forLanguageTag("es-CL")) else char.toString()
        }
    }
    val fromEmail = email?.substringBefore("@")?.trim().orEmpty()
    if (fromEmail.isNotBlank()) {
        return fromEmail.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(Locale.forLanguageTag("es-CL")) else char.toString()
        }
    }
    return "Usuario"
}

private fun formatCount(value: Int): String {
    return NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(value)
}

private fun purchasesLabel(count: Int): String {
    return if (count == 1) "1 compra" else "${formatCount(count)} compras"
}

private fun reviewsLabel(count: Int): String {
    return if (count == 1) "1 reseña" else "${formatCount(count)} reseñas"
}
