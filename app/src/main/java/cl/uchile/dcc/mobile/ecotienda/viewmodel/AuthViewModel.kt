package cl.uchile.dcc.mobile.ecotienda.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import cl.uchile.dcc.mobile.ecotienda.data.database.BuenOrigenDatabase
import cl.uchile.dcc.mobile.ecotienda.data.database.User
import cl.uchile.dcc.mobile.ecotienda.data.repository.BuenOrigenDataRepository
import cl.uchile.dcc.mobile.ecotienda.data.repository.LoginOutcome
import cl.uchile.dcc.mobile.ecotienda.data.repository.UserRepository
import cl.uchile.dcc.mobile.ecotienda.data.repository.userPreferencesDataStore
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.AuthUIState
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.LoginFormState
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.LoginScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class StoredSessionSnapshot(
    val isLoggedIn: Boolean,
    val isGuest: Boolean,
    val userEmail: String?,
    val userRole: String?,
    val customerId: Long?,
)

class AuthViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val app = application as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp
    private val configRepo = app?.container?.buenOrigenRepository ?: BuenOrigenDataRepository(
        application.userPreferencesDataStore,
        application.getSharedPreferences("ecotienda", Context.MODE_PRIVATE),
        application
    )

    private val userRepository = app?.container?.userRepository ?: UserRepository(
        BuenOrigenDatabase.getInstance(application).userDAO
    )

    private val savedEmail: String = savedStateHandle["user_email"] ?: ""
    private val savedIsLoggedIn: Boolean = savedStateHandle["is_logged_in"] ?: false
    private val savedIsGuest: Boolean = savedStateHandle["is_guest"] ?: false

    // Se declara antes del init: DataStore puede emitir en el mismo hilo al coleccionar.
    private val _state = MutableStateFlow(
        AuthUIState(
            isLoggedIn = savedIsLoggedIn,
            isGuest = savedIsGuest,
            userEmail = if (savedIsLoggedIn) savedEmail else null,
            form = LoginFormState(email = savedEmail)
        )
    )
    val state: StateFlow<AuthUIState> = _state.asStateFlow()

    init {
        // Al iniciar el ViewModel, leemos la sesión guardada en DataStore
        viewModelScope.launch {
            combine(
                configRepo.isLoggedIn,
                configRepo.isGuest,
                configRepo.userEmail,
                configRepo.userRole,
                configRepo.customerIdFlow,
            ) { isLoggedIn, isGuest, userEmail, userRole, customerId ->
                StoredSessionSnapshot(isLoggedIn, isGuest, userEmail, userRole, customerId)
            }.collect { session ->
                _state.update { current ->
                    current.copy(
                        isLoggedIn = session.isLoggedIn,
                        isGuest = session.isGuest,
                        userEmail = session.userEmail,
                        userRole = session.userRole,
                        customerId = session.customerId,
                        sessionReady = true,
                        form = if (!session.userEmail.isNullOrBlank()) {
                            current.form.copy(email = session.userEmail)
                        } else {
                            current.form
                        },
                    )
                }
            }
        }
    }

    // Signup o crear usuario
    fun signUp(
        name: String,
        email: String,
        password: String,
        onResult: (String?) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()

        val error = when {
            cleanName.isBlank() -> "Ingresa tu nombre"
            !cleanEmail.contains("@") -> "Email inválido"
            password.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
            else -> null
        }

        if (error != null) {
            onResult(error)
            return
        }

        viewModelScope.launch {
            val user = User(
                email = cleanEmail,
                password = password,
                name = cleanName
            )

            if (!userRepository.registerUser(user)) {
                onResult("Ese email ya está registrado")
                return@launch
            }

            configRepo.saveSession(
                isLoggedIn = true,
                isGuest = false,
                email = user.email,
                name = user.name,
                accessToken = null,
                customerId = null,
                role = null,
            )
            savedStateHandle["user_email"] = user.email
            savedStateHandle["is_logged_in"] = true
            savedStateHandle["is_guest"] = false

            _state.update {
                it.copy(
                    isLoggedIn = true,
                    isGuest = false,
                    userEmail = user.email,
                    userRole = null,
                    customerId = null,
                    form = it.form.copy(email = user.email)
                )
            }
            onResult(null)
        }
    }

    // formato de texto para email
    fun updateEmail(email: String) {
        savedStateHandle["user_email"] = email
        _state.update {
            it.copy(
                form = it.form.copy(
                    email = email,
                    emailError = when {
                        email.isBlank() -> "El email no puede estar vacío"
                        !email.contains("@") -> "Email inválido"
                        else -> null
                    }
                )
            )
        }
    }

    // formato de texto para contraseña
    fun updatePassword(password: String) {
        _state.update {
            it.copy(
                form = it.form.copy(
                    password = password,
                    passwordError = when {
                        password.isBlank() -> "La contraseña no puede estar vacía"
                        password.length < 8 -> "Mínimo 8 caracteres"
                        else -> null
                    }
                )
            )
        }
    }

    // Coroutine de repository
    val userName: StateFlow<String> = configRepo.name
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "Invitado"
        )

    fun requestLoginSheet() {
        _state.update { it.copy(showLoginSheet = true) }
    }

    fun dismissLoginSheet() {
        _state.update { it.copy(showLoginSheet = false) }
    }

    // Sesión de invitado
    fun continueAsGuest() {
        savedStateHandle.remove<String>("user_email")
        savedStateHandle["is_logged_in"] = false
        savedStateHandle["is_guest"] = true
        viewModelScope.launch {
            configRepo.saveSession(
                isLoggedIn = false,
                isGuest = true,
                email = null,
                name = "Invitado",
                accessToken = null,
                customerId = null,
                role = null,
            )
            _state.update {
                it.copy(
                    login = LoginScreenState.Idle,
                    isGuest = true,
                    isLoggedIn = false,
                    userEmail = null,
                    userRole = null,
                    customerId = null,
                    showLoginSheet = false,
                )
            }
        }
    }

    fun login() {
        val form = _state.value.form
        val emailError = when {
            form.email.isBlank() -> "El email no puede estar vacío"
            !form.email.contains("@") -> "Email inválido"
            else -> null
        }
        val passwordError = when {
            form.password.isBlank() -> "La contraseña no puede estar vacía"
            form.password.length < 8 -> "Mínimo 8 caracteres"
            else -> null
        }

        if (emailError != null || passwordError != null) {
            _state.update {
                it.copy(
                    form = it.form.copy(
                        emailError = emailError,
                        passwordError = passwordError
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(login = LoginScreenState.Loading) }
            when (val outcome = userRepository.loginUser(form.email.trim(), form.password)) {
                is LoginOutcome.Success -> {
                    val session = outcome.result
                    val user = session.user
                    configRepo.saveSession(
                        isLoggedIn = true,
                        isGuest = false,
                        email = user.email,
                        name = user.name,
                        accessToken = session.accessToken,
                        customerId = session.customerId,
                        role = session.role,
                    )
                    savedStateHandle["user_email"] = user.email
                    savedStateHandle["is_logged_in"] = true
                    savedStateHandle["is_guest"] = false

                    _state.update {
                        it.copy(
                            login = LoginScreenState.Success(user.email),
                            isLoggedIn = true,
                            isGuest = false,
                            userEmail = user.email,
                            userRole = session.role,
                            customerId = session.customerId,
                            showLoginSheet = false,
                        )
                    }
                }
                LoginOutcome.InvalidCredentials -> {
                    val message = "Email o contraseña incorrectos"
                    _state.update {
                        it.copy(
                            login = LoginScreenState.Error(message),
                            form = it.form.copy(passwordError = message)
                        )
                    }
                }
                LoginOutcome.NetworkError -> {
                    val message = "No se pudo conectar con el servidor. Revisa tu conexión e intenta nuevamente."
                    _state.update {
                        it.copy(
                            login = LoginScreenState.Error(message),
                            form = it.form.copy(passwordError = message)
                        )
                    }
                }
                is LoginOutcome.UnexpectedError -> {
                    _state.update {
                        it.copy(
                            login = LoginScreenState.Error(outcome.message),
                            form = it.form.copy(passwordError = outcome.message)
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        savedStateHandle.remove<String>("user_email")
        savedStateHandle["is_logged_in"] = false
        savedStateHandle["is_guest"] = false
        _state.update {
            AuthUIState(showLoginSheet = false)
        }
        viewModelScope.launch {
            configRepo.clearSession()
        }
    }

    // Eliminar snackbarhostate de nombre una vez logeado o invitado
    fun markWelcomeShown() {
        _state.update { it.copy(welcomeMessageShown = true) }
    }
}
