package cl.uchile.dcc.mobile.ecotienda.data.repository

import android.util.Log
import cl.uchile.dcc.mobile.ecotienda.data.network.CustomerApiService
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.AddressDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.OrderDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.ProductListDto
import kotlin.coroutines.cancellation.CancellationException

// Repositorio de comprador
class CustomerRepository(
    private val api: CustomerApiService,
    private val session: BuenOrigenDataRepository,
) {
    suspend fun getOrders(): List<OrderDto> {
        val (customerId, header) = sessionHeader() ?: return emptyList()
        return try {
            api.getOrders(customerId, header).content
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al pedir ordenes", error)
            emptyList()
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
        val (customerId, header) = sessionHeader() ?: return emptyList()
        return try {
            api.getAddresses(customerId, header)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al pedir direcciones", error)
            emptyList()
        }
    }

    suspend fun getFavorites(): List<ProductListDto> {
        val (customerId, header) = sessionHeader() ?: return emptyList()
        return try {
            api.getFavorites(customerId, header)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaCustomer", "Fallo al pedir favoritos", error)
            emptyList()
        }
    }

    private suspend fun sessionHeader(): Pair<Long, String>? {
        val customerId = session.customerId() ?: return null
        val token = session.accessToken() ?: return null
        return customerId to "Bearer $token"
    }
}