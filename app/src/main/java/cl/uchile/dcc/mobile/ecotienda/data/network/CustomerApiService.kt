package cl.uchile.dcc.mobile.ecotienda.data.network

import cl.uchile.dcc.mobile.ecotienda.data.network.dto.AddressDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.CreateOrderRequest
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.OrderDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.PageDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.ProductListDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CustomerApiService {

    @GET("customers/{customerId}/orders")
    suspend fun getOrders(
        @Path("customerId") customerId: Long,
        @Header("Authorization") authorization: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageDto<OrderDto>

    @GET("customers/{customerId}/orders/{orderId}")
    suspend fun getOrder(
        @Path("customerId") customerId: Long,
        @Path("orderId") orderId: Long,
        @Header("Authorization") authorization: String,
    ): OrderDto

    @GET("customers/{customerId}/addresses")
    suspend fun getAddresses(
        @Path("customerId") customerId: Long,
        @Header("Authorization") authorization: String,
    ): List<AddressDto>

    @GET("customers/{customerId}/favorites")
    suspend fun getFavorites(
        @Path("customerId") customerId: Long,
        @Header("Authorization") authorization: String,
    ): List<ProductListDto>

    @POST("customers/{customerId}/favorites/{productId}")
    suspend fun addFavorite(
        @Path("customerId") customerId: Long,
        @Path("productId") productId: String,
        @Header("Authorization") authorization: String,
    ): Response<Void>

    @DELETE("customers/{customerId}/favorites/{productId}")
    suspend fun removeFavorite(
        @Path("customerId") customerId: Long,
        @Path("productId") productId: String,
        @Header("Authorization") authorization: String,
    ): Response<Void>

    @POST("customers/{customerId}/addresses")
    suspend fun createAddress(
        @Path("customerId") customerId: Long,
        @Header("Authorization") authorization: String,
        @Body address: AddressDto,
    ): AddressDto

    @POST("customers/{customerId}/orders")
    suspend fun createOrder(
        @Path("customerId") customerId: Long,
        @Header("Authorization") authorization: String,
        @Body order: CreateOrderRequest,
    ): OrderDto
}