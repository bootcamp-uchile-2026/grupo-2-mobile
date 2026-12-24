package cl.uchile.dcc.mobile.ecotienda.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import cl.uchile.dcc.mobile.ecotienda.data.address.AddressLookupResult
import cl.uchile.dcc.mobile.ecotienda.data.address.ChileCommunes
import cl.uchile.dcc.mobile.ecotienda.data.address.NominatimAddressLookup
import cl.uchile.dcc.mobile.ecotienda.data.database.BuenOrigenDatabase
import cl.uchile.dcc.mobile.ecotienda.data.database.Cart
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.database.toCartItem
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.toConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.data.repository.CartRepository
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.AddressCheckStatus
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.CartCheckoutState
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.CheckoutStep
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.PAYMENT_PAYPAL
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.PAYMENT_PAYPAL_DETAIL
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.PAYMENT_WEBPAY
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.PAYMENT_WEBPAY_DETAIL
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ShippingFormState
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.shippingOptionById
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class CartAddResult {
    ADDED,
    LIMITED,
    NO_STOCK,
    AT_MAX,
}

class CartViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val app = application as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp
    private val database = BuenOrigenDatabase.getInstance(application)
    private val cartRepository = app?.container?.cartRepository ?: CartRepository(
        database.cartItemDAO
    )
    private val productDao = database.productDAO

    private val addressLookup = NominatimAddressLookup()
    private var hasCustomAddress = false
    private val localOrderNumbers = mutableSetOf<String>()

    private val _cart = MutableStateFlow(Cart())
    val cart = _cart.asStateFlow()

    private val savedStepName: String? = savedStateHandle["checkout_step"]
    private val restoredStep: CheckoutStep = savedStepName?.let {
        runCatching { CheckoutStep.valueOf(it) }.getOrNull()
    } ?: CheckoutStep.CART

    private val _checkoutState = MutableStateFlow(CartCheckoutState(currentStep = restoredStep))
    val checkoutState = _checkoutState.asStateFlow()

    init {
        loadCart()
        loadUserDefaultAddress()
        loadCachedOrders()
    }

    private fun loadCachedOrders() {
        viewModelScope.launch {
            val appContext = getApplication<Application>().applicationContext
            val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)?.container
            if (container != null) {
                val cached = container.buenOrigenRepository.cachedConfirmedOrders()
                if (cached.isNotEmpty()) {
                    _checkoutState.update { it.copy(completedOrders = cached) }
                }
            }
        }
    }


    private fun loadUserDefaultAddress() {
        viewModelScope.launch {
            val appContext = getApplication<Application>().applicationContext
            val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)?.container
            if (container != null) {
                val addresses = container.customerRepository.getAddresses()
                if (addresses.isNotEmpty()) {
                    val defaultAddr = addresses.firstOrNull { it.isDefault } ?: addresses.first()
                    _checkoutState.update { st ->
                        st.copy(
                            shippingForm = st.shippingForm.copy(
                                commune = defaultAddr.commune,
                                street = defaultAddr.street,
                                number = defaultAddr.streetNumber,
                                apartment = defaultAddr.apartment.orEmpty()
                            )
                        )
                    }
                }
            }
        }
    }

    private fun loadCart() {
        viewModelScope.launch {
            val items = cartRepository.getCartItems()
            for (item in items) {
                val product = productDao.getProductById(item.productId)
                val cap = unitCap(product)
                when {
                    product != null && cap <= 0 -> cartRepository.removeCartItem(item.productId)
                    cap in 1 until item.quantity -> cartRepository.updateQuantity(item.productId, cap)
                }
            }
            _cart.update { Cart(items = cartRepository.getCartItems()) }
        }
    }

    fun addToCart(product: Product, quantity: Int): CartAddResult {
        if (!product.available || product.stock <= 0) return CartAddResult.NO_STOCK
        val cap = unitCap(product)
        val current = _cart.value.quantityOf(product.id)
        if (current >= cap) return CartAddResult.AT_MAX
        val requested = quantity.coerceAtLeast(1)
        val result = if (current + requested > cap) CartAddResult.LIMITED else CartAddResult.ADDED
        viewModelScope.launch {
            cartRepository.addCartItem(product.toCartItem(requested), cap)
            _cart.update { Cart(items = cartRepository.getCartItems()) }
        }
        return result
    }

    fun incrementQuantity(productId: String) {
        viewModelScope.launch {
            val currentItem = _cart.value.items.find { it.productId == productId } ?: return@launch
            val cap = unitCap(productDao.getProductById(productId))
            val newQty = (currentItem.quantity + 1).coerceAtMost(cap)
            if (newQty <= currentItem.quantity) return@launch
            cartRepository.updateQuantity(productId, newQty)
            _cart.update { Cart(items = cartRepository.getCartItems()) }
        }
    }

    private fun unitCap(product: Product?): Int {
        if (product == null) return CartRepository.MAX_UNITS_PER_PRODUCT
        if (!product.available || product.stock <= 0) return 0
        return minOf(CartRepository.MAX_UNITS_PER_PRODUCT, product.stock)
    }

    fun decrementQuantity(productId: String) {
        viewModelScope.launch {
            val currentItem = _cart.value.items.find { it.productId == productId }
            if (currentItem != null) {
                val newQty = currentItem.quantity - 1
                cartRepository.updateQuantity(productId, newQty)
                _cart.update { Cart(items = cartRepository.getCartItems()) }
            }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            cartRepository.removeCartItem(productId)
            _cart.update { Cart(items = cartRepository.getCartItems()) }
        }
    }

    fun nextStep() {
        _checkoutState.update {
            val nextStep = when (it.currentStep) {
                CheckoutStep.CART -> CheckoutStep.SHIPPING
                CheckoutStep.SHIPPING -> CheckoutStep.PAYMENT
                CheckoutStep.PAYMENT -> CheckoutStep.PAYMENT
            }
            savedStateHandle["checkout_step"] = nextStep.name
            it.copy(currentStep = nextStep)
        }
    }

    fun previousStep() {
        _checkoutState.update {
            val prevStep = when (it.currentStep) {
                CheckoutStep.CART -> CheckoutStep.CART
                CheckoutStep.SHIPPING -> CheckoutStep.CART
                CheckoutStep.PAYMENT -> CheckoutStep.SHIPPING
            }
            savedStateHandle["checkout_step"] = prevStep.name
            it.copy(currentStep = prevStep)
        }
    }

    // Guarda el formulario de envio
    fun updateShippingForm(update: (ShippingFormState) -> ShippingFormState) {
        hasCustomAddress = true
        _checkoutState.update {
            val nextForm = update(it.shippingForm)
            if (nextForm == it.shippingForm) {
                it
            } else {
                it.copy(
                    shippingForm = nextForm,
                    addressCheck = AddressCheckStatus.IDLE,
                    addressCheckMessage = "",
                )
            }
        }
    }

    /**
     * Precarga la dirección por defecto traída desde la API del usuario,
     * sin pisar cambios hechos manualmente durante la sesión actual.
     */
    fun applyDefaultAddress(address: ShippingFormState) {
        if (hasCustomAddress) return
        _checkoutState.update { it.copy(shippingForm = address) }
    }

    /**
     * Fusiona las órdenes recibidas desde GET customers/{customerId}/orders
     * con las confirmadas localmente en esta sesión.
     */
    fun setRemoteOrders(remoteOrders: List<ConfirmedOrder>) {
        _checkoutState.update { state ->
            val localOnly = state.completedOrders.filter { it.orderNumber in localOrderNumbers }
            val merged = (localOnly + remoteOrders).distinctBy { it.orderNumber }
            state.copy(completedOrders = merged)
        }
    }

    /**
     * Limpia los datos de sesión de usuario al cerrar sesión o cambiar de cuenta.
     */
    fun resetUserSessionData() {
        hasCustomAddress = false
        localOrderNumbers.clear()
        savedStateHandle["checkout_step"] = CheckoutStep.CART.name
        _checkoutState.value = CartCheckoutState()
    }

    fun selectShippingOption(optionId: String) {
        _checkoutState.update { it.copy(selectedShippingId = optionId) }
    }

    fun submitShipping() {
        val state = _checkoutState.value
        val form = state.shippingForm
        if (!form.isComplete()) return

        when (state.addressCheck) {
            AddressCheckStatus.CHECKING -> return
            AddressCheckStatus.FOUND,
            AddressCheckStatus.NOT_FOUND,
            AddressCheckStatus.UNAVAILABLE -> nextStep()
            AddressCheckStatus.IDLE -> {
                val commune = ChileCommunes.canonical(form.commune) ?: return
                startAddressLookup(form.copy(commune = commune))
            }
        }
    }

    private fun startAddressLookup(form: ShippingFormState) {
        _checkoutState.update {
            it.copy(
                shippingForm = form,
                addressCheck = AddressCheckStatus.CHECKING,
                addressCheckMessage = "",
            )
        }
        viewModelScope.launch {
            val result = addressLookup.lookup(
                street = form.street,
                number = form.number,
                noNumber = form.isNoNumber,
                commune = form.commune,
            )
            _checkoutState.update { current ->
                if (current.shippingForm != form || current.addressCheck != AddressCheckStatus.CHECKING) {
                    current
                } else {
                    when (result) {
                        is AddressLookupResult.Found -> {
                            savedStateHandle["checkout_step"] = CheckoutStep.PAYMENT.name
                            current.copy(
                                addressCheck = AddressCheckStatus.FOUND,
                                addressCheckMessage = result.label,
                                currentStep = CheckoutStep.PAYMENT,
                            )
                        }
                        AddressLookupResult.NotFound -> current.copy(
                            addressCheck = AddressCheckStatus.NOT_FOUND,
                            addressCheckMessage = "No encontramos esa calle en ${form.commune}. Puedes continuar de todos modos.",
                        )
                        AddressLookupResult.Unavailable -> current.copy(
                            addressCheck = AddressCheckStatus.UNAVAILABLE,
                            addressCheckMessage = "No pudimos revisar la dirección. Puedes continuar de todos modos.",
                        )
                    }
                }
            }
        }
    }

    fun selectPaymentMethod(method: String) {
        _checkoutState.update { it.copy(paymentMethod = method) }
    }

    fun applyGreenPoints(points: Int, maxAllowed: Int) {
        val clamped = points.coerceIn(0, maxAllowed.coerceAtLeast(0))
        _checkoutState.update { it.copy(appliedGreenPoints = clamped) }
    }

    fun removeGreenPoints() {
        _checkoutState.update { it.copy(appliedGreenPoints = 0) }
    }

    fun setQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            val cap = unitCap(productDao.getProductById(productId))
            val allowed = if (cap <= 0) 0 else quantity.coerceIn(1, cap)
            cartRepository.updateQuantity(productId, allowed)
            _cart.update { Cart(items = cartRepository.getCartItems()) }
        }
    }

    fun updateCouponCode(code: String) {
        _checkoutState.update {
            it.copy(couponCode = code, discountAmount = 0, couponFeedback = "")
        }
    }

    fun applyCoupon(subtotal: Int) {
        val code = _checkoutState.value.couponCode.trim()
        when (code.uppercase()) {
            "VERDE10" -> {
                val discount = (subtotal * 10) / 100
                _checkoutState.update {
                    it.copy(
                        discountAmount = discount,
                        couponFeedback = "Cupón aplicado: 10% de descuento",
                    )
                }
            }
            "ECO5000" -> {
                val discount = minOf(5_000, subtotal)
                _checkoutState.update {
                    it.copy(
                        discountAmount = discount,
                        couponFeedback = "Cupón aplicado: $5.000 de descuento",
                    )
                }
            }
            "" -> _checkoutState.update {
                it.copy(discountAmount = 0, couponFeedback = "Ingresa un código de cupón")
            }
            else -> _checkoutState.update {
                it.copy(discountAmount = 0, couponFeedback = "Cupón no válido")
            }
        }
    }

    fun confirmPurchase(
        productTotal: Int,
        storeDiscount: Int,
        greenPointsEarned: Int,
    ) {
        val currentCart = _cart.value
        val state = _checkoutState.value
        val shippingOption = shippingOptionById(state.selectedShippingId)
        val shippingCost = if (currentCart.total > 0) shippingOption.cost else 0
        val couponDiscount = state.discountAmount
        val subtotalAfterDiscounts = (currentCart.total - couponDiscount).coerceAtLeast(0)
        val pointsUsed = state.appliedGreenPoints.coerceIn(
            0,
            minOf(state.availableGreenPoints, state.maxRedeemablePoints, subtotalAfterDiscounts),
        )
        val finalTotal = (subtotalAfterDiscounts + shippingCost - pointsUsed).coerceAtLeast(0)

        val paymentDetail = when (state.paymentMethod) {
            PAYMENT_PAYPAL -> PAYMENT_PAYPAL_DETAIL
            PAYMENT_WEBPAY -> PAYMENT_WEBPAY_DETAIL
            else -> state.paymentMethod.ifBlank { PAYMENT_WEBPAY_DETAIL }
        }
        val orderNumber = "BO-${Random.nextInt(100000, 999999)}"
        localOrderNumbers += orderNumber
        val dateText = SimpleDateFormat("dd 'de' MMMM, yyyy", Locale.forLanguageTag("es-CL"))
            .format(Date())

        val order = ConfirmedOrder(
            orderNumber = orderNumber,
            items = currentCart.items,
            productTotal = productTotal,
            storeDiscount = storeDiscount,
            couponDiscount = couponDiscount,
            greenPointsUsed = pointsUsed,
            greenPointsEarned = greenPointsEarned,
            shippingCost = shippingCost,
            total = finalTotal,
            paymentMethod = state.paymentMethod.ifBlank { PAYMENT_WEBPAY },
            paymentDetail = paymentDetail,
            deliveryAddress = state.shippingForm.summaryLine(),
            shippingLabel = "${shippingOption.title} (${shippingOption.dateLabel})",
            createdAt = dateText,
        )

        _checkoutState.update {
            it.copy(
                orderPlaced = true,
                lastOrder = order,
                completedOrders = listOf(order) + it.completedOrders,
                availableGreenPoints = (it.availableGreenPoints - pointsUsed).coerceAtLeast(0),
                appliedGreenPoints = 0,
            )
        }
        viewModelScope.launch {
            val appContext = getApplication<Application>().applicationContext
            val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)?.container
            container?.buenOrigenRepository?.cacheConfirmedOrders(_checkoutState.value.completedOrders)
            if (container != null) {
                val addressDto = cl.uchile.dcc.mobile.ecotienda.data.network.dto.AddressDto(
                    street = state.shippingForm.street,
                    streetNumber = state.shippingForm.number,
                    apartment = state.shippingForm.apartment.ifBlank { null },
                    commune = state.shippingForm.commune,
                    region = "Región Metropolitana",
                    isDefault = true
                )
                container.customerRepository.createAddress(addressDto)

                val orderRequest = cl.uchile.dcc.mobile.ecotienda.data.network.dto.CreateOrderRequest(
                    paymentMethod = state.paymentMethod.ifBlank { PAYMENT_WEBPAY },
                    shippingAddress = cl.uchile.dcc.mobile.ecotienda.data.network.dto.OrderAddressDto(
                        street = state.shippingForm.street,
                        streetNumber = state.shippingForm.number,
                        apartment = state.shippingForm.apartment.ifBlank { null },
                        commune = state.shippingForm.commune,
                        region = "Región Metropolitana"
                    ),
                    items = currentCart.items.map { item ->
                        cl.uchile.dcc.mobile.ecotienda.data.network.dto.CreateOrderItemRequest(
                            productId = item.productId.toLongOrNull() ?: 0L,
                            quantity = item.quantity
                        )
                    },
                    subtotal = productTotal,
                    shippingCost = shippingCost,
                    total = finalTotal
                )
                val remoteOrder = container.customerRepository.createOrder(orderRequest)
                if (remoteOrder != null) {
                    val confirmed = remoteOrder.toConfirmedOrder()
                    _checkoutState.update { st ->
                        st.copy(
                            lastOrder = confirmed,
                            completedOrders = st.completedOrders.map { if (it.orderNumber == orderNumber) confirmed else it }
                        )
                    }
                    container.buenOrigenRepository.cacheConfirmedOrders(_checkoutState.value.completedOrders)
                }
            }
            cartRepository.clearCart()
            _cart.value = Cart()
        }
    }

    fun dismissConfirmedOrder() {
        savedStateHandle["checkout_step"] = CheckoutStep.CART.name
        _checkoutState.update {
            it.copy(
                currentStep = CheckoutStep.CART,
                orderPlaced = false,
                lastOrder = null,
                couponCode = "",
                discountAmount = 0,
                couponFeedback = "",
                appliedGreenPoints = 0,
            )
        }
    }

    fun clearCart() {
        savedStateHandle["checkout_step"] = CheckoutStep.CART.name
        viewModelScope.launch {
            cartRepository.clearCart()
            _cart.value = Cart()
            _checkoutState.update {
                it.copy(
                    currentStep = CheckoutStep.CART,
                    orderPlaced = false,
                    lastOrder = null,
                    couponCode = "",
                    discountAmount = 0,
                    couponFeedback = "",
                    appliedGreenPoints = 0,
                )
            }
        }
    }

    fun setBackendOrders(orders: List<ConfirmedOrder>) {
        _checkoutState.update { it.copy(completedOrders = orders) }
        viewModelScope.launch {
            val appContext = getApplication<Application>().applicationContext
            val container = (appContext as? cl.uchile.dcc.mobile.ecotienda.data.repository.EcoTiendaApp)?.container
            container?.buenOrigenRepository?.cacheConfirmedOrders(orders)
        }
    }

    fun clearCartState() {
        savedStateHandle["checkout_step"] = CheckoutStep.CART.name
        viewModelScope.launch {
            cartRepository.clearCart()
            _cart.value = Cart()
            _checkoutState.update {
                CartCheckoutState(
                    completedOrders = emptyList(),
                    availableGreenPoints = 2_500
                )
            }
        }
    }
}
