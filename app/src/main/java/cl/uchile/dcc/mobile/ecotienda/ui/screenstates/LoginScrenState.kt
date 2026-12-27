package cl.uchile.dcc.mobile.ecotienda.ui.screenstates

// Formstate de ingreso app
data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null
)

sealed class LoginScreenState {
    data object Idle : LoginScreenState()
    data object Loading : LoginScreenState()
    data class Success(val userEmail: String) : LoginScreenState()
    data class Error(val message: String) : LoginScreenState()
}

data class AuthUIState(
    val form: LoginFormState = LoginFormState(),
    val login: LoginScreenState = LoginScreenState.Idle,
    val isLoggedIn: Boolean = false,
    val isGuest: Boolean = false,
    val userEmail: String? = null,
    val userRole: String? = null,
    val customerId: Long? = null,
    val welcomeMessageShown: Boolean = false,
    val showLoginSheet: Boolean = false,
    val sessionReady: Boolean = false,
) {
    /**
     * Cuentas de administrador o productor (o cuentas de API con rol distinto de cliente sin customerId).
     * Los registros locales creados con SignUp no tienen userRole, por lo que no se bloquean.
     */
    val isRestrictedRole: Boolean
        get() {
            if (!isLoggedIn) return false
            val normalizedRole = userRole?.trim()?.uppercase().orEmpty()
            return normalizedRole.contains("ADMIN") ||
                normalizedRole.contains("PRODUCER") ||
                normalizedRole.contains("PRODUCTOR") ||
                (normalizedRole.isNotEmpty() && normalizedRole != "CUSTOMER" && customerId == null)
        }
}
