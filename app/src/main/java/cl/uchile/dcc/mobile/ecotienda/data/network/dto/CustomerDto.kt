package cl.uchile.dcc.mobile.ecotienda.data.network.dto

import com.google.gson.annotations.SerializedName

// Dto customer o comprador
// Dirección de entrega
data class AddressDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("customerId") val customerId: Long = 0,
    @SerializedName("label") val label: String? = null,
    @SerializedName("recipientName") val recipientName: String = "",
    @SerializedName("recipientPhone") val recipientPhone: String = "",
    @SerializedName("street") val street: String = "",
    @SerializedName("streetNumber") val streetNumber: String = "",
    @SerializedName("apartment") val apartment: String? = null,
    @SerializedName("commune") val commune: String = "",
    @SerializedName("region") val region: String = "",
    @SerializedName("reference") val reference: String? = null,
    @SerializedName("isDefault") val isDefault: Boolean = false,
    @SerializedName("isActive") val isActive: Boolean = true,
)

// Dirección de la orden de compra
data class OrderAddressDto(
    @SerializedName("addressId") val addressId: Long = 0,
    @SerializedName("recipientName") val recipientName: String = "",
    @SerializedName("recipientPhone") val recipientPhone: String = "",
    @SerializedName("street") val street: String = "",
    @SerializedName("streetNumber") val streetNumber: String = "",
    @SerializedName("apartment") val apartment: String? = null,
    @SerializedName("commune") val commune: String = "",
    @SerializedName("region") val region: String = "",
    @SerializedName("reference") val reference: String? = null,
)

// Productos de la orden de compra
data class OrderItemDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("productId") val productId: Long = 0,
    @SerializedName("productName") val productName: String = "",
    @SerializedName("quantity") val quantity: Int = 0,
    @SerializedName("unitPrice") val unitPrice: Int = 0,
    @SerializedName("subtotal") val subtotal: Int = 0,
    @SerializedName("total") val total: Int = 0,
)

// Orden de compra
data class OrderDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("customerId") val customerId: Long = 0,
    @SerializedName("status") val status: String = "",
    @SerializedName("paymentMethod") val paymentMethod: String = "",
    @SerializedName("paymentStatus") val paymentStatus: String = "",
    @SerializedName("shippingAddress") val shippingAddress: OrderAddressDto? = null,
    @SerializedName("items") val items: List<OrderItemDto> = emptyList(),
    @SerializedName("totalProducts") val totalProducts: Int = 0,
    @SerializedName("totalItems") val totalItems: Int = 0,
    @SerializedName("subtotal") val subtotal: Int = 0,
    @SerializedName("shippingCost") val shippingCost: Int = 0,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("createdAt") val createdAt: String? = null,
)

data class CreateOrderItemRequest(
    @SerializedName("productId") val productId: Long,
    @SerializedName("quantity") val quantity: Int,
)

data class CreateOrderRequest(
    @SerializedName("paymentMethod") val paymentMethod: String,
    @SerializedName("paymentStatus") val paymentStatus: String = "PAID",
    @SerializedName("status") val status: String = "PENDING",
    @SerializedName("shippingAddress") val shippingAddress: OrderAddressDto,
    @SerializedName("items") val items: List<CreateOrderItemRequest>,
    @SerializedName("subtotal") val subtotal: Int = 0,
    @SerializedName("shippingCost") val shippingCost: Int = 0,
    @SerializedName("total") val total: Int = 0,
)
