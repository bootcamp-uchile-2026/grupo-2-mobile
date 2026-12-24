package cl.uchile.dcc.mobile.ecotienda.ui.screenstates

import cl.uchile.dcc.mobile.ecotienda.data.address.ChileCommunes
import cl.uchile.dcc.mobile.ecotienda.data.database.CartItem

// ScreenState del carrito
// Revisión del estado del Checkout
enum class CheckoutStep {
    CART, SHIPPING, PAYMENT
}

// Revisión de estado del chequeo de la dirección
enum class AddressCheckStatus {
    IDLE, CHECKING, FOUND, NOT_FOUND, UNAVAILABLE
}

// Opción de método de envío
data class ShippingOption(
    val id: String,
    val title: String,
    val dateLabel: String,
    val cost: Int,
)

// Orden confirmada localmente para mostrar en confirmación y en Mis compras
data class ConfirmedOrder(
    val orderNumber: String,
    val items: List<CartItem>,
    val productTotal: Int,
    val storeDiscount: Int,
    val couponDiscount: Int,
    val greenPointsUsed: Int,
    val greenPointsEarned: Int,
    val shippingCost: Int,
    val total: Int,
    val paymentMethod: String,
    val paymentDetail: String,
    val deliveryAddress: String,
    val shippingLabel: String,
    val createdAt: String,
    val status: String = "En preparación",
)

// Formulario de envio
data class ShippingFormState(
    val commune: String = "Las Condes",
    val street: String = "Av. Padre Hurtado",
    val number: String = "1307",
    val isNoNumber: Boolean = false,
    val apartment: String = "",
    val zipCode: String = "",
    val deliveryInstructions: String = "",
    val deliveryType: String = DELIVERY,
) {
    fun isComplete(): Boolean {
        val hasNumber = isNoNumber || number.isNotBlank()
        return ChileCommunes.canonical(commune) != null && street.isNotBlank() && hasNumber
    }

    fun summaryLine(): String {
        if (deliveryType == PICKUP) return "Retiro en tienda"
        val streetTrimmed = street.trim()
        val numberPart = when {
            isNoNumber -> "s/n"
            else -> number.trim()
        }
        val streetLine = listOf(numberPart, streetTrimmed)
            .filter { it.isNotEmpty() }
            .joinToString(" ")
        val parts = listOf(streetLine, apartment.trim(), commune.trim())
            .filter { it.isNotEmpty() }
        return if (parts.isEmpty()) DEFAULT_DELIVERY_ADDRESS else parts.joinToString(", ")
    }

    companion object {
        const val DELIVERY = "delivery"
        const val PICKUP = "pickup"
    }
}

data class CartCheckoutState(
    val currentStep: CheckoutStep = CheckoutStep.CART,
    val shippingForm: ShippingFormState = ShippingFormState(),
    val selectedShippingId: String = DEFAULT_SHIPPING_OPTION_ID,
    val paymentMethod: String = PAYMENT_WEBPAY,
    val couponCode: String = "",
    val discountAmount: Int = 0,
    val couponFeedback: String = "",
    val availableGreenPoints: Int = DEFAULT_GREEN_POINTS,
    val appliedGreenPoints: Int = 0,
    val maxRedeemablePoints: Int = MAX_REDEEMABLE_GREEN_POINTS,
    val orderPlaced: Boolean = false,
    val lastOrder: ConfirmedOrder? = null,
    val completedOrders: List<ConfirmedOrder> = emptyList(),
    val addressCheck: AddressCheckStatus = AddressCheckStatus.IDLE,
    val addressCheckMessage: String = "",
)

const val PAYMENT_WEBPAY = "webpay"
const val PAYMENT_PAYPAL = "paypal"
const val PAYMENT_WEBPAY_DETAIL = "Débito *****1307"
const val PAYMENT_PAYPAL_DETAIL = "PayPal"

const val DEFAULT_GREEN_POINTS = 2_500
const val MAX_REDEEMABLE_GREEN_POINTS = 1_000
const val DEFAULT_DELIVERY_ADDRESS = "1307 Av. Padre Hurtado, Las Condes"

// El ejemplo de la vista previa de checkout de la API usa 2990.
const val HOME_DELIVERY_COST = 3_990

const val DEFAULT_SHIPPING_OPTION_ID = "standard"

val defaultShippingOptions = listOf(
    ShippingOption(
        id = "express",
        title = "Llega el jueves",
        dateLabel = "25 de diciembre",
        cost = 5_990,
    ),
    ShippingOption(
        id = "standard",
        title = "Llega el viernes",
        dateLabel = "26 de diciembre",
        cost = 3_990,
    ),
)

fun shippingOptionById(id: String): ShippingOption {
    return defaultShippingOptions.firstOrNull { it.id == id }
        ?: defaultShippingOptions.last()
}

fun shippingCostFor(subtotal: Int, optionId: String = DEFAULT_SHIPPING_OPTION_ID): Int {
    if (subtotal <= 0) return 0
    return shippingOptionById(optionId).cost
}
