package cl.uchile.dcc.mobile.ecotienda.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import cl.uchile.dcc.mobile.ecotienda.data.database.BuenOrigenDatabase
import cl.uchile.dcc.mobile.ecotienda.data.database.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

object PreferencesKeys {
    val THEME_MOD = stringPreferencesKey("TemaActual")
    val PRODUCTS = stringPreferencesKey("Productos")
    val USERNAME = stringPreferencesKey("NombreUsuario")

    // Claves de sesión
    val IS_LOGGED_IN = booleanPreferencesKey("IsLoggedIn")
    val IS_GUEST = booleanPreferencesKey("IsGuest")
    val USER_EMAIL = stringPreferencesKey("UserEmail")

    // Claves de acceso
    val ACCESS_TOKEN = stringPreferencesKey("AccessToken")
    val CUSTOMER_ID = stringPreferencesKey("CustomerId")
}

class BuenOrigenDataRepository(
    private val config: DataStore<Preferences>,
    private val value: SharedPreferences,
    private val context: Context
) {
    private val userDao = BuenOrigenDatabase.getInstance(context).userDAO

    val theme: Flow<String> = config.data
        .map { preferences ->
        preferences[PreferencesKeys.THEME_MOD] ?: "Auto"
    }

    suspend fun setTheme(theme: String) {
        config.edit { preferences ->
            preferences[PreferencesKeys.THEME_MOD] = theme
        }
    }

    val products: Flow<String> = config.data
        .map { preferences ->
            preferences[PreferencesKeys.PRODUCTS] ?: ""
        }

    suspend fun setProducts(products: String) {
        config.edit { preferences ->
            preferences[PreferencesKeys.PRODUCTS] = products
        }
    }

    val name: Flow<String> = config.data
        .map { preferences ->
            preferences[PreferencesKeys.USERNAME] ?: "Invitado"
        }

    suspend fun setName(name: String) {
        config.edit { preferences ->
            preferences[PreferencesKeys.USERNAME] = name
        }
    }

    suspend fun registerUser(user: User): Boolean {
        return userDao.addUser(user) != -1L
    }

    suspend fun loginUser(email: String, pass: String): User? {
        return userDao.loginUser(email, pass)
    }

    // Token de acceso
    suspend fun accessToken(): String? {
        return config.data.first()[PreferencesKeys.ACCESS_TOKEN]
    }

    // ID del cliente
    suspend fun customerId(): Long? {
        return config.data.first()[PreferencesKeys.CUSTOMER_ID]?.toLongOrNull()
    }

    // Loggeo, usuario y contraseña
    val isLoggedIn: Flow<Boolean> = config.data
        .map { preferences -> preferences[PreferencesKeys.IS_LOGGED_IN] ?: false }

    val isGuest: Flow<Boolean> = config.data
        .map { preferences -> preferences[PreferencesKeys.IS_GUEST] ?: false }

    val userEmail: Flow<String?> = config.data
        .map { preferences -> preferences[PreferencesKeys.USER_EMAIL] }

    // Guardamos el estado de la sesión al iniciar sesión o continuar como invitado
    suspend fun saveSession(isLoggedIn: Boolean,
                            isGuest: Boolean,
                            email: String?,
                            name: String,
                            accessToken: String? = null,
                            customerId: Long? = null
    ) {
        config.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = isLoggedIn
            preferences[PreferencesKeys.IS_GUEST] = isGuest
            if (email != null) {
                preferences[PreferencesKeys.USER_EMAIL] = email
            } else {
                preferences.remove(PreferencesKeys.USER_EMAIL)
            }
            preferences[PreferencesKeys.USERNAME] = name
            if (accessToken != null) {
                preferences[PreferencesKeys.ACCESS_TOKEN] = accessToken
            }
            if (customerId != null) {
                preferences[PreferencesKeys.CUSTOMER_ID] = customerId.toString()
            }
        }
    }

    // Limpia el estado de la sesión al cerrar sesión
    suspend fun clearSession() {
        config.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = false
            preferences[PreferencesKeys.IS_GUEST] = false
            preferences.remove(PreferencesKeys.USER_EMAIL)
            preferences[PreferencesKeys.USERNAME] = "Invitado"
            preferences.remove(PreferencesKeys.ACCESS_TOKEN)
            preferences.remove(PreferencesKeys.CUSTOMER_ID)
        }
    }
}
