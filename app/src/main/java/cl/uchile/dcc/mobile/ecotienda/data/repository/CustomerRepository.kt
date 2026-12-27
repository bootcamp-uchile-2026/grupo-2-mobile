package cl.uchile.dcc.mobile.ecotienda.data.repository

import android.util.Log
import cl.uchile.dcc.mobile.ecotienda.data.network.CustomerApiService
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.AddressDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.OrderDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.ProductListDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.coroutines.cancellation.CancellationException

// Repositorio de comprador
class CustomerRepository(
    private val api: CustomerApiService,
    private val session: BuenOrigenDataRepository,
) {
    private val gson = Gson()

    suspend fun getOrders(): List<OrderDto> {
        val sessionHeader = sessionHeader()
        if (sessionHeader == null) return readCachedOrders()
        val (customerId, header) = sessionHeader
        return try {
            val remote = api.getOrders(customerId, header).content
            if (remote.isNotEmpty()) {
                session.cacheUserData("orders", gson.toJson(remote))
            } else {
                val cached = readCachedOrders()
                if (cached.isNotEmpty()) return cached
            }
            remote
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al pedir ordenes", error)
            readCachedOrders()
        }
    }

    suspend fun getOrder(orderId: Long): OrderDto? {
        val (customerId, header) = sessionHeader() ?: return null
        return try {
            api.getOrder(customerId, orderId, header)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al pedir la orden $orderId", error)
            null
        }
    }

    suspend fun getAddresses(): List<AddressDto> {
        val sessionHeader = sessionHeader()
        if (sessionHeader == null) return readCachedAddresses()
        val (customerId, header) = sessionHeader
        return try {
            val remote = api.getAddresses(customerId, header)
            if (remote.isNotEmpty()) {
                session.cacheUserData("addresses", gson.toJson(remote))
            } else {
                val cached = readCachedAddresses()
                if (cached.isNotEmpty()) return cached
            }
            remote
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al pedir direcciones", error)
            readCachedAddresses()
        }
    }

    suspend fun getFavorites(): List<ProductListDto>? {
        val (customerId, header) = sessionHeader() ?: return null
        return try {
            api.getFavorites(customerId, header)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al pedir favoritos", error)
            null
        }
    }

    suspend fun cachedFavoriteIds(): Set<String>? {
        val json = session.cachedUserData("favorites") ?: return null
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            val ids: List<String>? = gson.fromJson(json, type)
            ids.orEmpty().toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    suspend fun saveFavoriteIds(ids: Set<String>) {
        session.cacheUserData("favorites", gson.toJson(ids.toList()))
    }

    suspend fun addFavorite(productId: String): Boolean {
        val (customerId, header) = sessionHeader() ?: return false
        return try {
            val response = api.addFavorite(customerId, productId, header)
            response.isSuccessful
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al agregar favorito $productId", error)
            false
        }
    }

    suspend fun removeFavorite(productId: String): Boolean {
        val (customerId, header) = sessionHeader() ?: return false
        return try {
            val response = api.removeFavorite(customerId, productId, header)
            response.isSuccessful
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al quitar favorito $productId", error)
            false
        }
    }

    suspend fun createAddress(address: AddressDto): AddressDto? {
        val sessionHeader = sessionHeader()
        if (sessionHeader == null) {
            val cached = readCachedAddresses().toMutableList()
            val stored = address.copy(id = if (cached.isEmpty()) 1 else (cached.maxOf { it.id } + 1), isActive = true)
            cached.removeAll {
                it.street.equals(address.street, ignoreCase = true) &&
                    it.streetNumber == address.streetNumber &&
                    it.commune.equals(address.commune, ignoreCase = true)
            }
            cached.add(0, stored.copy(isDefault = true))
            session.cacheUserData("addresses", gson.toJson(cached))
            return stored
        }
        val (customerId, header) = sessionHeader
        return try {
            val result = api.createAddress(customerId, header, address)
            val cached = readCachedAddresses().toMutableList()
            cached.removeAll { it.street == result.street && it.streetNumber == result.streetNumber }
            cached.add(0, result)
            session.cacheUserData("addresses", gson.toJson(cached))
            Log.d("EcoTiendaCustomer", "Dirección creada con éxito: id=${result.id}")
            result
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al crear dirección: ${error.message}", error)
            val cached = readCachedAddresses().toMutableList()
            val stored = address.copy(id = if (cached.isEmpty()) 1 else (cached.maxOf { it.id } + 1), isActive = true)
            cached.removeAll { it.street == address.street && it.streetNumber == address.streetNumber }
            cached.add(0, stored)
            session.cacheUserData("addresses", gson.toJson(cached))
            stored
        }
    }

    suspend fun createOrder(request: cl.uchile.dcc.mobile.ecotienda.data.network.dto.CreateOrderRequest): OrderDto? {
        val sessionHeader = sessionHeader()
        if (sessionHeader == null) return cacheLocalOrder(request)
        val (customerId, header) = sessionHeader
        return try {
            val result = api.createOrder(customerId, header, request)
            val cached = readCachedOrders().toMutableList()
            cached.removeAll { it.id == result.id }
            cached.add(0, result)
            session.cacheUserData("orders", gson.toJson(cached))
            Log.d("EcoTiendaCustomer", "Orden creada con éxito: id=${result.id}")
            result
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al crear orden: ${error.message}", error)
            cacheLocalOrder(request)
        }
    }

    private suspend fun readCachedAddresses(): List<AddressDto> {
        val json = session.cachedUserData("addresses") ?: return emptyList()
        return try {
            val type = object : TypeToken<List<AddressDto>>() {}.type
            val addresses: List<AddressDto>? = gson.fromJson(json, type)
            addresses ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun readCachedOrders(): List<OrderDto> {
        val json = session.cachedUserData("orders") ?: return emptyList()
        return try {
            val type = object : TypeToken<List<OrderDto>>() {}.type
            val orders: List<OrderDto>? = gson.fromJson(json, type)
            orders ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun cacheLocalOrder(request: cl.uchile.dcc.mobile.ecotienda.data.network.dto.CreateOrderRequest): OrderDto {
        val order = OrderDto(
            id = System.currentTimeMillis(),
            status = request.status,
            paymentMethod = request.paymentMethod,
            paymentStatus = request.paymentStatus,
            shippingAddress = request.shippingAddress,
            items = request.items.map { item ->
                cl.uchile.dcc.mobile.ecotienda.data.network.dto.OrderItemDto(
                    productId = item.productId,
                    quantity = item.quantity,
                    subtotal = 0,
                    total = 0,
                )
            },
            subtotal = request.subtotal,
            shippingCost = request.shippingCost,
            total = request.total,
            createdAt = java.text.SimpleDateFormat(
                "dd 'de' MMMM, yyyy",
                java.util.Locale.forLanguageTag("es-CL"),
            ).format(java.util.Date()),
        )
        val cached = readCachedOrders().toMutableList()
        cached.add(0, order)
        session.cacheUserData("orders", gson.toJson(cached))
        return order
    }

    private suspend fun sessionHeader(): Pair<Long, String>? {
        val customerId = session.customerId()
        val token = session.accessToken()
        if (customerId == null || token.isNullOrBlank()) {
            Log.w(
                "EcoTiendaCustomer",
                "Sesión sin datos de comprador (customerId=$customerId, hasToken=${!token.isNullOrBlank()})",
            )
            return null
        }
        val authorization = if (token.startsWith("Bearer ", ignoreCase = true)) token else "Bearer ".plus(token)
        return customerId to authorization
        val bearerToken = if (token.startsWith("Bearer ", ignoreCase = true)) token else "Bearer $token"
        if (bearerToken.isNotBlank()) {
            return customerId to bearerToken
        }
        return customerId to "Bearer $token"
    }
}
