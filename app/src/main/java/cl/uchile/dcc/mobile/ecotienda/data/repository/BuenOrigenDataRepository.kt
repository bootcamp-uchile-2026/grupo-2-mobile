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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder

object PreferencesKeys {
    val THEME_MOD = stringPreferencesKey("TemaActual")
    val PRODUCTS = stringPreferencesKey("Productos")
    val USERNAME = stringPreferencesKey("NombreUsuario")

    // Claves de sesión
    val IS_LOGGED_IN = booleanPreferencesKey("IsLoggedIn")
    val IS_GUEST = booleanPreferencesKey("IsGuest")
    val USER_EMAIL = stringPreferencesKey("UserEmail")
    val USER_ROLE = stringPreferencesKey("UserRole")

    // Claves de acceso
    val ACCESS_TOKEN = stringPreferencesKey("AccessToken")
    val CUSTOMER_ID = stringPreferencesKey("CustomerId")
}

class BuenOrigenDataRepository(
    private val config: DataStore<Preferences>,
    private val value: SharedPreferences,
    private val context: Context
) {
    private val gson = Gson()
    private val userDao = BuenOrigenDatabase.getInstance(context).userDAO

    suspend fun cacheConfirmedOrders(orders: List<ConfirmedOrder>) {
        val owner = config.data.first()[PreferencesKeys.USER_EMAIL]?.trim()?.lowercase()
            ?.ifBlank { null }
            ?: customerId()?.toString()
            ?: "guest"
        value.edit().putString("confirmed_orders_$owner", gson.toJson(orders)).apply()
    }

    suspend fun cachedConfirmedOrders(): List<ConfirmedOrder> {
        val owner = config.data.first()[PreferencesKeys.USER_EMAIL]?.trim()?.lowercase()
            ?.ifBlank { null }
            ?: customerId()?.toString()
            ?: "guest"
        val json = value.getString("confirmed_orders_$owner", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ConfirmedOrder>>() {}.type
            val orders: List<ConfirmedOrder>? = gson.fromJson(json, type)
            orders ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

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

    suspend fun cacheUserData(category: String, json: String) {
        val owner = config.data.first()[PreferencesKeys.USER_EMAIL]?.trim()?.lowercase()
            ?.ifBlank { null }
            ?: customerId()?.toString()
            ?: "guest"
        value.edit().putString("customer_cache_${owner}_${category}", json).apply()
    }

    suspend fun cachedUserData(category: String): String? {
        val owner = config.data.first()[PreferencesKeys.USER_EMAIL]?.trim()?.lowercase()
            ?.ifBlank { null }
            ?: customerId()?.toString()
            ?: "guest"
        return value.getString("customer_cache_${owner}_${category}", null)
    }

    // Loggeo, usuario y contraseña
    val isLoggedIn: Flow<Boolean> = config.data
        .map { preferences -> preferences[PreferencesKeys.IS_LOGGED_IN] ?: false }

    val isGuest: Flow<Boolean> = config.data
        .map { preferences -> preferences[PreferencesKeys.IS_GUEST] ?: false }

    val userEmail: Flow<String?> = config.data
        .map { preferences -> preferences[PreferencesKeys.USER_EMAIL] }

    val userRole: Flow<String?> = config.data
        .map { preferences -> preferences[PreferencesKeys.USER_ROLE] }

    val customerIdFlow: Flow<Long?> = config.data
        .map { preferences -> preferences[PreferencesKeys.CUSTOMER_ID]?.toLongOrNull() }

    // Guardamos el estado de la sesión al iniciar sesión o continuar como invitado
    suspend fun saveSession(
        isLoggedIn: Boolean,
        isGuest: Boolean,
        email: String?,
        name: String,
        accessToken: String? = null,
        customerId: Long? = null,
        role: String? = null,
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
            } else {
                preferences.remove(PreferencesKeys.ACCESS_TOKEN)
            }
            if (customerId != null) {
                preferences[PreferencesKeys.CUSTOMER_ID] = customerId.toString()
            } else {
                preferences.remove(PreferencesKeys.CUSTOMER_ID)
            }
            if (role != null) {
                preferences[PreferencesKeys.USER_ROLE] = role
            } else {
                preferences.remove(PreferencesKeys.USER_ROLE)
            }
        }
    }

    // Limpia el estado de la sesión al cerrar sesión
    suspend fun clearSession() {
        config.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = false
            preferences[PreferencesKeys.IS_GUEST] = false
            preferences.remove(PreferencesKeys.USER_EMAIL)
            preferences.remove(PreferencesKeys.USER_ROLE)
            preferences[PreferencesKeys.USERNAME] = "Invitado"
            preferences.remove(PreferencesKeys.ACCESS_TOKEN)
            preferences.remove(PreferencesKeys.CUSTOMER_ID)
        }
    }
}
