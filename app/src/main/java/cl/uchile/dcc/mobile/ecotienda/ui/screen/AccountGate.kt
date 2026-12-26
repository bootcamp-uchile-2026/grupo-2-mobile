package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.material3.SnackbarHostState
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.viewmodel.AuthViewModel

// AccountGate esta la pantalla que realiza el cambio entre login/account dependiendo de estado de autenticacion
// Navegación: Home -> Incluye logi o Home -> Perfil

@Composable
fun AccountGate(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    snackbarHostState: SnackbarHostState,
    onEnterApp: () -> Unit,
    onLogout: () -> Unit,
    onSignUp: () -> Unit,
    orders: List<ConfirmedOrder> = emptyList(),
    productsById: Map<String, Product> = emptyMap(),
    producers: List<Producer> = emptyList(),
    greenPoints: Int = 0,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onReorder: (ConfirmedOrder) -> Unit = {},
    onSendMessage: () -> Unit = {},
    onVisitProducer: (String) -> Unit = {},
    onNotify: (String) -> Unit = {},
) {
    val authState by authViewModel.state.collectAsState()
    val hasSession = authState.isLoggedIn || authState.isGuest

    val isRestrictedRole = authState.isLoggedIn && !authState.isGuest && (
        authState.userRole?.let { 
            it.contains("ADMIN", ignoreCase = true) || 
            it.contains("PRODUCER", ignoreCase = true) || 
            it.contains("PRODUCTOR", ignoreCase = true) 
        } == true || authState.customerId == null
    )

    // Selección de pantallas
    if (isRestrictedRole) {
        RestrictedAccountNotice(
            modifier = modifier,
            email = authState.userEmail,
            role = authState.userRole,
            onSwitchAccount = {
                authViewModel.logout()
                onLogout()
            },
            onContinueAsGuest = {
                authViewModel.continueAsGuest()
            }
        )
    } else if (hasSession) {
        AccountScreen(
            modifier = modifier,
            authViewModel = authViewModel,
            orders = orders,
            productsById = productsById,
            producers = producers,
            orderCount = orders.size,
            greenPoints = greenPoints,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onReorder = onReorder,
            onSendMessage = onSendMessage,
            onVisitProducer = onVisitProducer,
            onNotify = onNotify,
            onLogout = {
                authViewModel.logout()
                onLogout()
            }
        )
    } else {
        Login(
            modifier = modifier,
            snackbarHostState = snackbarHostState,
            authViewModel = authViewModel,
            onBack = {},
            onSuccess = onEnterApp,
            onSignUp = onSignUp
        )
    }
}
